package io.github.raghavsatyadev.jobfinder.desktop.secrets

import io.github.raghavsatyadev.jobfinder.server.ai.SecretStore
import io.github.raghavsatyadev.jobfinder.shared.backup.DeviceBackupKey
import io.github.raghavsatyadev.jobfinder.shared.backup.DeviceBackupKeys
import java.nio.file.Files
import java.nio.file.Path
import java.security.SecureRandom
import kotlin.io.encoding.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.slf4j.LoggerFactory

/**
 * This computer's backup key, made on first use and kept strictly in the platform [secrets] store
 * (Windows DPAPI, macOS Keychain, or Linux Secret Service keyring). Never writes plaintext keys to
 * disk; if [legacyFile] exists from an older Linux build, it is migrated into [secrets] and wiped.
 */
class DesktopDeviceBackupKeys(private val secrets: SecretStore, private val legacyFile: Path) :
  DeviceBackupKeys {
  private val log = LoggerFactory.getLogger(DesktopDeviceBackupKeys::class.java)
  private val lock = Mutex()
  private var cached: DeviceBackupKey? = null

  override suspend fun get(): DeviceBackupKey? = lock.withLock {
    cached ?: withContext(Dispatchers.IO) { load() }?.also { cached = it }
  }

  private fun load(): DeviceBackupKey? {
    if (!secrets.available) {
      log.warn("No system key store is available; passwordless device backup key is disabled")
      return null
    }
    return try {
      val bytes =
        decodeKey(secrets.get(NAME))
          ?: migrateLegacyFile()
          ?: ByteArray(ID_BYTES + KEY_BYTES).also {
            SecureRandom().nextBytes(it)
            secrets.put(NAME, Base64.encode(it))
          }
      DeviceBackupKey(bytes.copyOfRange(0, ID_BYTES), bytes.copyOfRange(ID_BYTES, bytes.size))
    } catch (e: Exception) {
      log.warn("Could not read or save the backup key in the system key store", e)
      null
    }
  }

  private fun migrateLegacyFile(): ByteArray? {
    if (!Files.exists(legacyFile)) return null
    val legacyBytes = decodeKey(runCatching { Files.readString(legacyFile) }.getOrNull())
    if (legacyBytes != null) {
      secrets.put(NAME, Base64.encode(legacyBytes))
      val verified = decodeKey(secrets.get(NAME))
      if (verified == null || !verified.contentEquals(legacyBytes)) {
        return null
      }
      verified.fill(0)
    }
    runCatching {
      val size = Files.size(legacyFile).toInt().coerceIn(0, 4096)
      if (size > 0) Files.write(legacyFile, ByteArray(size))
      Files.deleteIfExists(legacyFile)
    }
    return legacyBytes
  }

  private fun decodeKey(text: String?): ByteArray? =
    text
      ?.let { runCatching { Base64.decode(it.trim()) }.getOrNull() }
      ?.takeIf { it.size == ID_BYTES + KEY_BYTES }

  companion object {
    const val NAME = "backup-key"
    private const val ID_BYTES = 16
    private const val KEY_BYTES = 32
  }
}
