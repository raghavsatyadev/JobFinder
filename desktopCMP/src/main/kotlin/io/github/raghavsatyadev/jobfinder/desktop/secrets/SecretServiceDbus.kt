package io.github.raghavsatyadev.jobfinder.desktop.secrets

import java.math.BigInteger
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.Mac
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec
import org.freedesktop.dbus.DBusPath
import org.freedesktop.dbus.Struct
import org.freedesktop.dbus.Tuple
import org.freedesktop.dbus.annotations.DBusInterfaceName
import org.freedesktop.dbus.annotations.DBusMemberName
import org.freedesktop.dbus.annotations.Position
import org.freedesktop.dbus.interfaces.DBusInterface
import org.freedesktop.dbus.messages.DBusSignal
import org.freedesktop.dbus.types.Variant

internal const val SECRET_SERVICE_BUS = "org.freedesktop.secrets"
internal const val SECRET_SERVICE_PATH = "/org/freedesktop/secrets"
internal const val NO_PATH = "/"
/** GNOME Keyring's in-memory session collection: discarded on logout, so never used for keys. */
internal const val SESSION_COLLECTION_PATH = "/org/freedesktop/secrets/collection/session"
internal const val COLLECTION_INTERFACE = "org.freedesktop.Secret.Collection"
internal const val ITEM_INTERFACE = "org.freedesktop.Secret.Item"
internal const val PROP_LOCKED = "Locked"
internal const val PROP_ITEM_LABEL = "org.freedesktop.Secret.Item.Label"
internal const val PROP_ITEM_ATTRIBUTES = "org.freedesktop.Secret.Item.Attributes"
internal const val CONTENT_TYPE_PLAIN = "text/plain"

/** D-Bus `Secret` struct `(oayays)` from the FreeDesktop Secret Service specification. */
internal class SecretStruct(
  @field:Position(0) @JvmField val session: DBusPath,
  @field:Position(1) @JvmField val parameters: ByteArray,
  @field:Position(2) @JvmField val value: ByteArray,
  @field:Position(3) @JvmField val contentType: String,
) : Struct()

/** Return tuple `(vo)` for `org.freedesktop.Secret.Service.OpenSession`. */
internal class OpenSessionResult(
  @field:Position(0) @JvmField val output: Variant<*>,
  @field:Position(1) @JvmField val result: DBusPath,
) : Tuple()

/** Return tuple `(aoo)` for `org.freedesktop.Secret.Service.Unlock`. */
internal class UnlockResult(
  @field:Position(0) @JvmField val unlocked: List<@JvmSuppressWildcards DBusPath>,
  @field:Position(1) @JvmField val prompt: DBusPath,
) : Tuple()

/** Return tuple `(aoao)` for `org.freedesktop.Secret.Service.SearchItems`. */
internal class SearchItemsResult(
  @field:Position(0) @JvmField val unlocked: List<@JvmSuppressWildcards DBusPath>,
  @field:Position(1) @JvmField val locked: List<@JvmSuppressWildcards DBusPath>,
) : Tuple()

/** Return tuple `(oo)` for `org.freedesktop.Secret.Collection.CreateItem`. */
internal class CreateItemResult(
  @field:Position(0) @JvmField val item: DBusPath,
  @field:Position(1) @JvmField val prompt: DBusPath,
) : Tuple()

@JvmSuppressWildcards
@DBusInterfaceName("org.freedesktop.Secret.Service")
internal interface SecretServiceInterface : DBusInterface {
  @DBusMemberName("OpenSession")
  fun openSession(algorithm: String, input: Variant<*>): OpenSessionResult

  @DBusMemberName("SearchItems") fun searchItems(attributes: Map<String, String>): SearchItemsResult

  @DBusMemberName("ReadAlias") fun readAlias(name: String): DBusPath

  @DBusMemberName("Unlock") fun unlock(objects: List<DBusPath>): UnlockResult
}

@JvmSuppressWildcards
@DBusInterfaceName("org.freedesktop.Secret.Collection")
internal interface SecretCollectionInterface : DBusInterface {
  @DBusMemberName("SearchItems") fun searchItems(attributes: Map<String, String>): List<DBusPath>

  @DBusMemberName("CreateItem")
  fun createItem(
    properties: Map<String, Variant<*>>,
    secret: SecretStruct,
    replace: Boolean,
  ): CreateItemResult
}

@DBusInterfaceName("org.freedesktop.Secret.Item")
internal interface SecretItemInterface : DBusInterface {
  @DBusMemberName("GetSecret") fun getSecret(session: DBusPath): SecretStruct

  @DBusMemberName("Delete") fun deleteItem(): DBusPath
}

@DBusInterfaceName("org.freedesktop.Secret.Session")
internal interface SecretSessionInterface : DBusInterface {
  @DBusMemberName("Close") fun closeSession()
}

@DBusInterfaceName("org.freedesktop.Secret.Prompt")
internal interface SecretPromptInterface : DBusInterface {
  @DBusMemberName("Prompt") fun prompt(windowId: String)

  @DBusMemberName("Dismiss") fun dismiss()

  class Completed(
    path: String,
    @JvmField val dismissed: Boolean,
    @JvmField val result: Variant<*>,
  ) : DBusSignal(path, dismissed, result)
}

/**
 * Transport encryption for a Secret Service session (`dh-ietf1024-sha256-aes128-cbc-pkcs7`, with
 * `plain` fallback only if the daemon rejects DH with `NotSupported`).
 */
internal class SecretSessionCipher(
  val sessionPath: DBusPath,
  private val aesKey: ByteArray?,
) : AutoCloseable {
  fun encrypt(plaintext: ByteArray): SecretStruct {
    val key =
      aesKey
        ?: return SecretStruct(sessionPath, ByteArray(0), plaintext.copyOf(), CONTENT_TYPE_PLAIN)
    val iv = ByteArray(AES_BLOCK_BYTES).also(SecureRandom()::nextBytes)
    val cipher = Cipher.getInstance(AES_TRANSFORMATION)
    cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(key, "AES"), IvParameterSpec(iv))
    val ciphertext = cipher.doFinal(plaintext)
    return SecretStruct(sessionPath, iv, ciphertext, CONTENT_TYPE_PLAIN)
  }

  fun decrypt(secret: SecretStruct): ByteArray {
    val key = aesKey ?: return secret.value.copyOf()
    require(secret.parameters.size == AES_BLOCK_BYTES) { "Invalid AES IV length from keyring" }
    val cipher = Cipher.getInstance(AES_TRANSFORMATION)
    cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(key, "AES"), IvParameterSpec(secret.parameters))
    return cipher.doFinal(secret.value)
  }

  override fun close() {
    aesKey?.fill(0)
  }

  companion object {
    const val ALGO_DH = "dh-ietf1024-sha256-aes128-cbc-pkcs7"
    const val ALGO_PLAIN = "plain"
    private const val AES_TRANSFORMATION = "AES/CBC/PKCS5Padding"
    private const val AES_KEY_BYTES = 16
    private const val AES_BLOCK_BYTES = 16
    private const val DH_KEY_BYTES = 128

    private val DH_PRIME =
      BigInteger(
        "FFFFFFFFFFFFFFFFC90FDAA22168C234C4C6628B80DC1CD1" +
          "29024E088A67CC74020BBEA63B139B22514A08798E3404DD" +
          "EF9519B3CD3A431B302B0A6DF25F14374FE1356D6D51C245" +
          "E485B576625E7EC6F44C42E9A637ED6B0BFF5CB6F406B7ED" +
          "EE386BFB5A899FA5AE9F24117C4B1FE649286651ECE65381" +
          "FFFFFFFFFFFFFFFF",
        16,
      )
    private val DH_GENERATOR = BigInteger.valueOf(2)

    fun generateClientKeyPair(): Pair<BigInteger, ByteArray> {
      val privateKey = BigInteger(1023, SecureRandom()).max(BigInteger.TWO)
      val publicKey = DH_GENERATOR.modPow(privateKey, DH_PRIME)
      return privateKey to toUnsignedBytes(publicKey)
    }

    fun deriveAesKey(clientPrivateKey: BigInteger, serverPublicKeyBytes: ByteArray): ByteArray {
      val serverPub = BigInteger(1, serverPublicKeyBytes)
      val shared = serverPub.modPow(clientPrivateKey, DH_PRIME)
      val rawShared = toUnsignedBytes(shared)
      val paddedShared = ByteArray(DH_KEY_BYTES)
      val copyLen = minOf(rawShared.size, DH_KEY_BYTES)
      System.arraycopy(
        rawShared,
        rawShared.size - copyLen,
        paddedShared,
        DH_KEY_BYTES - copyLen,
        copyLen,
      )
      rawShared.fill(0)
      val prk = hmacSha256(ByteArray(32), paddedShared)
      paddedShared.fill(0)
      val okm = hmacSha256(prk, byteArrayOf(1))
      prk.fill(0)
      return okm.copyOf(AES_KEY_BYTES).also { okm.fill(0) }
    }

    private fun hmacSha256(key: ByteArray, data: ByteArray): ByteArray {
      val mac = Mac.getInstance("HmacSHA256")
      mac.init(SecretKeySpec(key, "HmacSHA256"))
      return mac.doFinal(data)
    }

    private fun toUnsignedBytes(value: BigInteger): ByteArray {
      val signed = value.toByteArray()
      var offset = 0
      while (offset < signed.size - 1 && signed[offset] == 0.toByte()) offset++
      return if (offset == 0) signed else signed.copyOfRange(offset, signed.size)
    }
  }
}
