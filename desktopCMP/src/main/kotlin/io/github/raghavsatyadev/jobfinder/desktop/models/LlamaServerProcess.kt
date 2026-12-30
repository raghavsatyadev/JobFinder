package io.github.raghavsatyadev.jobfinder.desktop.models

import io.github.raghavsatyadev.jobfinder.server.ai.LlmClient
import io.github.raghavsatyadev.jobfinder.ui.platform.FastGpuStatus
import java.io.File
import java.net.HttpURLConnection
import java.net.URI
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.slf4j.LoggerFactory

/**
 * Owns the child `llama-server` process: starts it on a dedicated local port, waits for `/health`,
 * and stops it cleanly on switch or app exit.
 */
internal class LlamaServerProcess(
  private val logDir: File,
  private val port: Int = FastGpuStatus.DEFAULT_PORT,
) : AutoCloseable {
  private val log = LoggerFactory.getLogger("jobfinder.fastgpu")
  private val mutex = Mutex()
  @Volatile private var process: Process? = null

  val endpoint: String = "http://127.0.0.1:$port/v1"

  fun isRunning(): Boolean {
    val p = process
    if (p != null && p.isAlive) return true
    return isHealthy()
  }

  suspend fun start(
    serverExe: File,
    modelFile: File,
    useMoeCacheFit: Boolean,
    contextSize: Int = DEFAULT_CONTEXT,
  ) = mutex.withLock {
    stopLocked()
    withContext(Dispatchers.IO) {
      // Free all Ollama models (including idle nimble) so the fast GPU engine gets full VRAM.
      runCatching { unloadAllOllamaModels() }
      logDir.mkdirs()
      val logFile = logDir.resolve("llama-server.log")
      val cmd = buildList {
        add(serverExe.absolutePath)
        add("--host")
        add("127.0.0.1")
        add("--port")
        add(port.toString())
        add("-m")
        add(modelFile.absolutePath)
        add("-c")
        add(contextSize.toString())
        add("--jinja")
        add("--reasoning-budget")
        add("0")
        add("--alias")
        add(MODEL_ALIAS)
        if (useMoeCacheFit) {
          add("--moe-cache-fit")
        } else {
          add("-ngl")
          add("99")
        }
      }
      log.info("Starting fast GPU engine on :{} ({})", port, modelFile.name)
      val started = ProcessBuilder(cmd).redirectErrorStream(true).redirectOutput(logFile).start()
      process = started
      waitHealthy(started, logFile)
    }
  }

  suspend fun stop() = mutex.withLock { withContext(Dispatchers.IO) { stopLocked() } }

  override fun close() {
    stopLocked()
  }

  private fun stopLocked() {
    val p = process ?: return
    process = null
    if (!p.isAlive) return
    runCatching {
      p.destroy()
      if (!p.waitFor(STOP_WAIT_MS, java.util.concurrent.TimeUnit.MILLISECONDS)) {
        p.destroyForcibly()
      }
      log.info("Stopped fast GPU engine")
    }
  }

  private suspend fun waitHealthy(started: Process, logFile: File) {
    val deadline = System.currentTimeMillis() + START_TIMEOUT_MS
    while (System.currentTimeMillis() < deadline) {
      if (!started.isAlive) {
        val tail = runCatching { logFile.readLines().takeLast(6).joinToString(" | ") }.getOrNull()
        throw IllegalStateException(
          "The fast GPU engine exited early (code ${started.exitValue()})." +
            (tail?.takeIf { it.isNotBlank() }?.let { " $it" } ?: "")
        )
      }
      if (isHealthy()) return
      try {
        delay(POLL_MS)
      } catch (e: CancellationException) {
        stopLocked()
        throw e
      }
    }
    stopLocked()
    throw IllegalStateException("The fast GPU engine did not become ready in time.")
  }

  private suspend fun unloadAllOllamaModels() {
    LlmClient.defaultHttpClient().use { http ->
      val ollama = HttpOllamaModels(http)
      for (model in ollama.loaded().orEmpty()) {
        runCatching { ollama.unload(model) }
      }
    }
  }

  private fun isHealthy(): Boolean = runCatching {
    val conn = URI("http://127.0.0.1:$port/health").toURL().openConnection() as HttpURLConnection
    conn.connectTimeout = 1_500
    conn.readTimeout = 1_500
    try {
      conn.responseCode == 200
    } finally {
      conn.disconnect()
    }
  }
    .getOrDefault(false)

  companion object {
    const val MODEL_ALIAS = "jobfinder-qwen:latest"
    private const val DEFAULT_CONTEXT = 16384
    private const val START_TIMEOUT_MS = 120_000L
    private const val STOP_WAIT_MS = 5_000L
    private const val POLL_MS = 400L
  }
}
