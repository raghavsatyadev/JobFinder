package io.github.raghavsatyadev.jobfinder

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.contract.ActivityResultContracts
import io.github.raghavsatyadev.jobfinder.shared.backup.BackupFiles
import io.github.raghavsatyadev.jobfinder.shared.repository.AtsRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.ResumePdfRepository
import io.github.raghavsatyadev.jobfinder.ui.platform.FilePicker
import io.github.raghavsatyadev.jobfinder.ui.platform.PickedFile
import java.io.ByteArrayOutputStream
import java.io.InputStream
import kotlin.coroutines.resume
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

/**
 * The system file picker (Storage Access Framework): no storage permission needed. Registers stable
 * result keys on the current [ComponentActivity] so picking or saving a file survives rotation.
 */
class AndroidFilePicker(private val context: Context) : FilePicker {
  private var attachedActivity: ComponentActivity? = null
  private var openLauncher: ActivityResultLauncher<Array<String>>? = null
  private var createLauncher: ActivityResultLauncher<CreateRequest>? = null
  private var pendingOpen: CancellableContinuation<Uri?>? = null
  private var pendingCreate: CancellableContinuation<Uri?>? = null

  /** Registers stable activity-result launchers on [activity]; call from `onCreate`. */
  fun attach(activity: ComponentActivity) {
    if (attachedActivity === activity) return
    openLauncher?.unregister()
    createLauncher?.unregister()
    attachedActivity = activity
    openLauncher =
      activity.activityResultRegistry.register(
        OPEN_KEY,
        ActivityResultContracts.OpenDocument(),
      ) { uri ->
        val continuation = pendingOpen
        pendingOpen = null
        if (continuation != null && continuation.isActive) continuation.resume(uri)
      }
    createLauncher =
      activity.activityResultRegistry.register(CREATE_KEY, CreateDocumentContract) { uri ->
        val continuation = pendingCreate
        pendingCreate = null
        if (continuation != null && continuation.isActive) continuation.resume(uri)
      }
  }

  /** Unregisters launchers for [activity] without cancelling an in-flight pick across rotation. */
  fun detach(activity: ComponentActivity) {
    if (attachedActivity !== activity) return
    openLauncher?.unregister()
    createLauncher?.unregister()
    openLauncher = null
    createLauncher = null
    attachedActivity = null
  }

  override suspend fun pickResume(): PickedFile? =
    pick(RESUME_TYPES, "resume", AtsRepository.MAX_RESUME_BYTES + 1)

  override suspend fun pickBackup(): PickedFile? =
    pick(BACKUP_TYPES, "backup", BackupFiles.MAX_UNPACKED_BYTES.toInt())

  override suspend fun pickLinkedInExport(): PickedFile? =
    pick(ZIP_TYPES, "linkedin.zip", ResumePdfRepository.MAX_EXPORT_BYTES + 1)

  override suspend fun save(fileName: String, mimeType: String, bytes: ByteArray): Boolean {
    val launcher = createLauncher ?: return false
    val uri =
      suspendCancellableCoroutine<Uri?> { continuation ->
        pendingCreate?.let { if (it.isActive) it.resume(null) }
        pendingCreate = continuation
        continuation.invokeOnCancellation {
          if (pendingCreate === continuation) pendingCreate = null
        }
        try {
          launcher.launch(CreateRequest(fileName, mimeType))
        } catch (e: Throwable) {
          if (pendingCreate === continuation) pendingCreate = null
          throw e
        }
      } ?: return false
    return withContext(Dispatchers.IO) {
      context.contentResolver.openOutputStream(uri, "wt")?.use { it.write(bytes) } != null
    }
  }

  private suspend fun pick(types: Array<String>, fallbackName: String, maxBytes: Int): PickedFile? {
    val launcher = openLauncher ?: return null
    val uri =
      suspendCancellableCoroutine<Uri?> { continuation ->
        pendingOpen?.let { if (it.isActive) it.resume(null) }
        pendingOpen = continuation
        continuation.invokeOnCancellation {
          if (pendingOpen === continuation) pendingOpen = null
        }
        try {
          launcher.launch(types)
        } catch (e: Throwable) {
          if (pendingOpen === continuation) pendingOpen = null
          throw e
        }
      } ?: return null
    return withContext(Dispatchers.IO) {
      val resolver = context.contentResolver
      val name =
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
          if (it.moveToFirst()) it.getString(0) else null
        } ?: fallbackName
      val bytes =
        resolver.openInputStream(uri)?.use { it.readUpTo(maxBytes) } ?: return@withContext null
      PickedFile(name, bytes)
    }
  }

  /** Reads up to [maxBytes] from this stream without API 33's `InputStream.readNBytes`. */
  private fun InputStream.readUpTo(maxBytes: Int): ByteArray {
    val out = ByteArrayOutputStream(minOf(maxBytes, BUFFER_BYTES))
    val buffer = ByteArray(BUFFER_BYTES)
    var remaining = maxBytes
    while (remaining > 0) {
      val read = read(buffer, 0, minOf(buffer.size, remaining))
      if (read <= 0) break
      out.write(buffer, 0, read)
      remaining -= read
    }
    return out.toByteArray()
  }

  private data class CreateRequest(val fileName: String, val mimeType: String)

  private object CreateDocumentContract : ActivityResultContract<CreateRequest, Uri?>() {
    override fun createIntent(context: Context, input: CreateRequest): Intent =
      Intent(Intent.ACTION_CREATE_DOCUMENT)
        .addCategory(Intent.CATEGORY_OPENABLE)
        .setType(input.mimeType)
        .putExtra(Intent.EXTRA_TITLE, input.fileName)

    override fun parseResult(resultCode: Int, intent: Intent?): Uri? =
      if (resultCode == Activity.RESULT_OK) intent?.data else null
  }

  private companion object {
    const val OPEN_KEY = "jobfinder_open_document"
    const val CREATE_KEY = "jobfinder_create_document"
    const val BUFFER_BYTES = 8 * 1024

    val RESUME_TYPES =
      arrayOf(
        "application/pdf",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "text/plain",
        "text/markdown",
      )

    val ZIP_TYPES =
      arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream")

    /** Files shared through Drive or mail often come as octet-stream. */
    val BACKUP_TYPES = arrayOf("application/json", "application/zip", "application/octet-stream")
  }
}
