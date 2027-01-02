package io.github.raghavsatyadev.jobfinder.desktop.secrets

import io.github.raghavsatyadev.jobfinder.server.ai.SecretStore
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ExecutionException
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException
import java.util.concurrent.atomic.AtomicReference
import org.freedesktop.dbus.DBusPath
import org.freedesktop.dbus.connections.impl.DBusConnection
import org.freedesktop.dbus.connections.impl.DBusConnectionBuilder
import org.freedesktop.dbus.errors.NotSupported
import org.freedesktop.dbus.exceptions.DBusExecutionException
import org.freedesktop.dbus.interfaces.Properties
import org.freedesktop.dbus.types.Variant
import org.slf4j.LoggerFactory

/**
 * Secrets stored in the Linux Secret Service default collection over D-Bus
 * (`org.freedesktop.secrets`, e.g. GNOME Keyring, KWallet, KeePassXC).
 *
 * Uses `dh-ietf1024-sha256-aes128-cbc-pkcs7` session encryption on the bus and bounded timeouts on
 * every D-Bus call and prompt. Never falls back to plaintext files on disk.
 */
class SecretServiceSecretStore(private val service: String = SERVICE) : SecretStore {
  private val log = LoggerFactory.getLogger(SecretServiceSecretStore::class.java)

  override val available: Boolean by lazy { probeAvailable() }

  override fun get(name: String): String? {
    val key = validName(name)
    if (!available) return null
    val attrs = attributesFor(key)
    return try {
      withKeyringConnection { conn ->
        val secretService = serviceProxy(conn)
        val found = secretService.searchItems(attrs)
        val candidates =
          if (found.unlocked.isNotEmpty() || found.locked.isNotEmpty()) {
            found.unlocked + found.locked
          } else {
            val colPath = requireDefaultCollection(secretService)
            ensureUnlocked(conn, secretService, colPath, COLLECTION_INTERFACE)
            val afterUnlock = secretService.searchItems(attrs)
            afterUnlock.unlocked + afterUnlock.locked
          }
        for (itemPath in candidates) {
          ensureUnlocked(conn, secretService, itemPath, ITEM_INTERFACE)
          val text =
            withSession(conn, secretService) { cipher ->
              val item =
                conn.getRemoteObject(
                  SECRET_SERVICE_BUS,
                  itemPath.path,
                  SecretItemInterface::class.java,
                )
              val secret = item.getSecret(cipher.sessionPath)
              val bytes = cipher.decrypt(secret)
              secret.value.fill(0)
              try {
                String(bytes, Charsets.UTF_8)
              } finally {
                bytes.fill(0)
              }
            }
          if (text.isNotEmpty()) return@withKeyringConnection text
        }
        null
      }
    } catch (e: Exception) {
      log.warn("Could not read secret '{}' from Linux Secret Service", key, e)
      null
    }
  }

  override fun put(name: String, value: String) {
    val key = validName(name)
    check(available) { "Linux Secret Service keyring is unavailable" }
    val attrs = attributesFor(key)
    val raw = value.toByteArray(Charsets.UTF_8)
    try {
      withKeyringConnection { conn ->
        val secretService = serviceProxy(conn)
        val colPath = requireDefaultCollection(secretService)
        ensureUnlocked(conn, secretService, colPath, COLLECTION_INTERFACE)
        val collection =
          conn.getRemoteObject(
            SECRET_SERVICE_BUS,
            colPath.path,
            SecretCollectionInterface::class.java,
          )
        withSession(conn, secretService) { cipher ->
          val secret = cipher.encrypt(raw)
          val props: Map<String, Variant<*>> =
            mapOf(
              PROP_ITEM_LABEL to Variant("$LABEL ($key)"),
              PROP_ITEM_ATTRIBUTES to Variant(attrs, "a{ss}"),
            )
          val created =
            try {
              collection.createItem(props, secret, true)
            } finally {
              secret.value.fill(0)
            }
          if (created.prompt.path != NO_PATH) {
            awaitPrompt(conn, created.prompt.path)
          }
          val itemPath =
            created.item.takeIf { it.path != NO_PATH }
              ?: collection.searchItems(attrs).firstOrNull()
          check(itemPath != null) { "Linux Secret Service did not save secret '$key'" }
        }
      }
    } finally {
      raw.fill(0)
    }
  }

  override fun remove(name: String) {
    val key = validName(name)
    if (!available) return
    val attrs = attributesFor(key)
    try {
      withKeyringConnection { conn ->
        val secretService = serviceProxy(conn)
        val found = secretService.searchItems(attrs)
        for (itemPath in found.unlocked + found.locked) {
          ensureUnlocked(conn, secretService, itemPath, ITEM_INTERFACE)
          val item =
            conn.getRemoteObject(SECRET_SERVICE_BUS, itemPath.path, SecretItemInterface::class.java)
          val prompt = item.deleteItem()
          if (prompt.path != NO_PATH) {
            awaitPrompt(conn, prompt.path)
          }
        }
      }
    } catch (e: Exception) {
      log.warn("Could not delete secret '{}' from Linux Secret Service", key, e)
    }
  }

  private fun validName(name: String): String {
    require(name.matches(SAFE_NAME)) { "Bad secret name" }
    return name
  }

  private fun attributesFor(name: String): Map<String, String> =
    mapOf("app_id" to service, "secret_name" to name)

  private fun probeAvailable(): Boolean {
    val connRef = AtomicReference<DBusConnection?>()
    val executor = Executors.newSingleThreadExecutor { r ->
      Thread(r, "jobfinder-secret-service-probe").apply { isDaemon = true }
    }
    return try {
      val future =
        executor.submit<Boolean> {
          val conn = openConnection(PROBE_TIMEOUT_MS)
          connRef.set(conn)
          try {
            isUsableCollection(serviceProxy(conn).readAlias(DEFAULT_ALIAS))
          } finally {
            connRef.set(null)
            runCatching { conn.close() }
          }
        }
      future.get(PROBE_TIMEOUT_MS, TimeUnit.MILLISECONDS)
    } catch (_: TimeoutException) {
      runCatching { connRef.getAndSet(null)?.close() }
      false
    } catch (_: InterruptedException) {
      Thread.currentThread().interrupt()
      false
    } catch (_: Exception) {
      false
    } finally {
      executor.shutdownNow()
    }
  }

  private fun <T> withKeyringConnection(block: (DBusConnection) -> T): T {
    val connRef = AtomicReference<DBusConnection?>()
    val executor = Executors.newSingleThreadExecutor { r ->
      Thread(r, "jobfinder-secret-service").apply { isDaemon = true }
    }
    try {
      val future =
        executor.submit<T> {
          val conn = openConnection(CALL_TIMEOUT_MS)
          connRef.set(conn)
          try {
            block(conn)
          } finally {
            connRef.set(null)
            runCatching { conn.close() }
          }
        }
      return try {
        future.get(OUTER_TIMEOUT_MS, TimeUnit.MILLISECONDS)
      } catch (e: TimeoutException) {
        future.cancel(true)
        runCatching { connRef.getAndSet(null)?.close() }
        throw IllegalStateException("Timed out communicating with Linux Secret Service", e)
      } catch (e: InterruptedException) {
        Thread.currentThread().interrupt()
        future.cancel(true)
        runCatching { connRef.getAndSet(null)?.close() }
        throw IllegalStateException("Interrupted communicating with Linux Secret Service", e)
      } catch (e: ExecutionException) {
        throw (e.cause ?: e)
      }
    } finally {
      executor.shutdownNow()
    }
  }

  private fun serviceProxy(conn: DBusConnection): SecretServiceInterface =
    conn.getRemoteObject(
      SECRET_SERVICE_BUS,
      SECRET_SERVICE_PATH,
      SecretServiceInterface::class.java,
    )

  private fun requireDefaultCollection(secretService: SecretServiceInterface): DBusPath {
    val path = secretService.readAlias(DEFAULT_ALIAS)
    check(isUsableCollection(path)) { "No default Secret Service collection is available" }
    return path
  }

  private fun ensureUnlocked(
    conn: DBusConnection,
    secretService: SecretServiceInterface,
    objectPath: DBusPath,
    iface: String,
  ) {
    if (!isLocked(conn, objectPath, iface)) return
    val result = secretService.unlock(listOf(objectPath))
    if (result.prompt.path != NO_PATH) {
      awaitPrompt(conn, result.prompt.path)
    }
    check(!isLocked(conn, objectPath, iface)) { "System keyring is locked" }
  }

  private fun isLocked(conn: DBusConnection, objectPath: DBusPath, iface: String): Boolean {
    val props = conn.getRemoteObject(SECRET_SERVICE_BUS, objectPath.path, Properties::class.java)
    return props.Get<Boolean>(iface, PROP_LOCKED)
  }

  private fun awaitPrompt(conn: DBusConnection, promptPath: String): Variant<*> {
    val completed = CompletableFuture<SecretPromptInterface.Completed>()
    val handle =
      conn.addSigHandler(SecretPromptInterface.Completed::class.java) { signal ->
        if (signal.path == promptPath) completed.complete(signal)
      }
    val prompt =
      conn.getRemoteObject(SECRET_SERVICE_BUS, promptPath, SecretPromptInterface::class.java)
    return try {
      prompt.prompt("")
      val signal = completed.get(PROMPT_TIMEOUT_MS, TimeUnit.MILLISECONDS)
      check(!signal.dismissed) { "System keyring unlock prompt was dismissed" }
      signal.result
    } catch (e: TimeoutException) {
      runCatching { prompt.dismiss() }
      throw e
    } finally {
      runCatching { handle.close() }
    }
  }

  private fun <T> withSession(
    conn: DBusConnection,
    secretService: SecretServiceInterface,
    block: (SecretSessionCipher) -> T,
  ): T {
    val cipher = openSession(secretService)
    return try {
      block(cipher)
    } finally {
      cipher.close()
      runCatching {
        conn
          .getRemoteObject(
            SECRET_SERVICE_BUS,
            cipher.sessionPath.path,
            SecretSessionInterface::class.java,
          )
          .closeSession()
      }
    }
  }

  private fun openSession(secretService: SecretServiceInterface): SecretSessionCipher {
    val (clientPriv, clientPub) = SecretSessionCipher.generateClientKeyPair()
    return try {
      val result = secretService.openSession(SecretSessionCipher.ALGO_DH, Variant(clientPub))
      val serverPub =
        variantBytes(result.output) ?: error("Unexpected DH public key from Secret Service")
      SecretSessionCipher(result.result, SecretSessionCipher.deriveAesKey(clientPriv, serverPub))
    } catch (_: NotSupported) {
      val plain = secretService.openSession(SecretSessionCipher.ALGO_PLAIN, Variant(""))
      SecretSessionCipher(plain.result, null)
    } catch (e: DBusExecutionException) {
      if (e.type?.contains("NotSupported", ignoreCase = true) == true) {
        val plain = secretService.openSession(SecretSessionCipher.ALGO_PLAIN, Variant(""))
        SecretSessionCipher(plain.result, null)
      } else {
        throw e
      }
    }
  }

  private fun variantBytes(variant: Variant<*>): ByteArray? =
    when (val value = variant.value) {
      is ByteArray -> value
      is List<*> -> value.filterIsInstance<Byte>().toByteArray().takeIf { it.size == value.size }
      is Array<*> -> value.filterIsInstance<Byte>().toByteArray().takeIf { it.size == value.size }
      is Variant<*> -> variantBytes(value)
      else -> null
    }?.takeIf { it.isNotEmpty() }

  private companion object {
    const val SERVICE = "io.github.raghavsatyadev.jobfinder"
    const val LABEL = "JobFinder"
    const val DEFAULT_ALIAS = "default"
    const val PROBE_TIMEOUT_MS = 2_500L
    const val CALL_TIMEOUT_MS = 10_000L
    const val PROMPT_TIMEOUT_MS = 60_000L
    const val OUTER_TIMEOUT_MS = 2 * (CALL_TIMEOUT_MS + PROMPT_TIMEOUT_MS)
    val SAFE_NAME = Regex("[a-z0-9-]+")

    fun isUsableCollection(path: DBusPath): Boolean =
      path.path.isNotBlank() && path.path != NO_PATH && path.path != SESSION_COLLECTION_PATH

    fun openConnection(timeoutMs: Long): DBusConnection =
      DBusConnectionBuilder.forSessionBus()
        .withShared(false)
        .transportConfig()
        .withTimeout(timeoutMs.toInt().coerceAtLeast(500))
        .back()
        .build()
  }
}
