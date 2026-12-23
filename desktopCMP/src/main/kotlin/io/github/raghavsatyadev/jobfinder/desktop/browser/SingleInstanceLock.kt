package io.github.raghavsatyadev.jobfinder.desktop.browser

import java.io.File
import java.io.IOException
import java.io.RandomAccessFile
import java.nio.channels.FileChannel
import java.nio.channels.FileLock
import java.nio.channels.OverlappingFileLockException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * An OS file lock that lets only one app process use the CEF profile at a time. A second process
 * would hit Chromium's profile lock, so it writes a local show-window request next to the lock file
 * and exits instead. The OS drops the lock when the process dies, so a crash never leaves a stale
 * lock; acquiring the lock clears any stale request file so it cannot pop a window on next start.
 */
class SingleInstanceLock
private constructor(
  private val file: RandomAccessFile,
  lock: FileLock,
  private val showRequestFile: File,
) : AutoCloseable {
  private var lock: FileLock? = lock

  /** Watches for a second launch asking this running instance to show its window. */
  fun watchShowRequests(scope: CoroutineScope, onShow: () -> Unit): Job =
    scope.launch(Dispatchers.IO) {
      while (isActive) {
        if (showRequestFile.exists() && showRequestFile.delete()) {
          onShow()
        }
        delay(POLL_INTERVAL_MS)
      }
    }

  override fun close() {
    showRequestFile.delete()
    lock?.release()
    lock = null
    file.close()
  }

  companion object {
    /** Exit code when another instance already holds the profile. */
    const val EXIT_ALREADY_RUNNING = 3

    private const val POLL_INTERVAL_MS = 300L

    private fun showFileFor(lockFile: File): File =
      File(lockFile.parentFile, "${lockFile.name}.show")

    /**
     * Takes the lock on [lockFile], or returns `null` when another process holds it. Clears any
     * stale show-request file before returning.
     */
    fun tryAcquire(lockFile: File): SingleInstanceLock? {
      lockFile.parentFile?.mkdirs()
      val file = RandomAccessFile(lockFile, "rw")
      val channel: FileChannel = file.channel
      val lock =
        try {
          channel.tryLock()
        } catch (_: OverlappingFileLockException) {
          null
        } catch (_: IOException) {
          null
        }
      if (lock == null) {
        file.close()
        return null
      }
      val showFile = showFileFor(lockFile)
      showFile.delete()
      file.setLength(0)
      file.writeBytes(ProcessHandle.current().pid().toString())
      return SingleInstanceLock(file, lock, showFile)
    }

    /** Asks the already-running instance holding [lockFile] to bring its window forward. */
    fun requestShow(lockFile: File) {
      runCatching {
        val showFile = showFileFor(lockFile)
        showFile.parentFile?.mkdirs()
        showFile.writeText(System.currentTimeMillis().toString())
      }
    }

    /**
     * Acquires [lockFile], or exits after optionally signalling the running instance to show its
     * window.
     */
    fun acquireOrExit(
      lockFile: File,
      appName: String,
      requestShow: Boolean = true,
    ): SingleInstanceLock {
      tryAcquire(lockFile)?.let {
        return it
      }
      if (requestShow) requestShow(lockFile)
      System.err.println("$appName is already running (lock $lockFile).")
      kotlin.system.exitProcess(EXIT_ALREADY_RUNNING)
    }
  }
}
