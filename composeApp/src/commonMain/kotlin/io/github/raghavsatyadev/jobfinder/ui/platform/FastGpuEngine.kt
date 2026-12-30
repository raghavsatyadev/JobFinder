package io.github.raghavsatyadev.jobfinder.ui.platform

import kotlinx.coroutines.flow.Flow

/**
 * Plain-language local AI speed modes on desktop computers with a strong graphics card. [STANDARD]
 * uses Ollama as usual; the other modes run the app's managed fast GPU engine locally.
 */
enum class FastGpuMode(val id: String, val approxDownloadGb: Int) {
  /** Default Ollama setup. */
  STANDARD("standard", 0),
  /** Compact 16 GB-friendly download: ~2.7x faster and ~20 GB less RAM. */
  BALANCED("balanced", 35),
  /** Reuses the model already downloaded in Ollama: ~2.2x faster, no big download. */
  BOOST_CURRENT("boost_current", 0),
  /** Higher-precision download for complex job pages, cached on the graphics card. */
  MAX_ACCURACY("max_accuracy", 39);

  companion object {
    fun fromId(id: String?): FastGpuMode =
      entries.firstOrNull { it.id.equals(id?.trim(), ignoreCase = true) } ?: STANDARD
  }
}

/** What the fast GPU engine can do on this computer right now. */
data class FastGpuStatus(
  /** `true` on Windows PCs with an NVIDIA graphics card with enough VRAM (12 GB+). */
  val supported: Boolean = false,
  val activeMode: FastGpuMode = FastGpuMode.STANDARD,
  val running: Boolean = false,
  val endpoint: String = DEFAULT_ENDPOINT,
  /** Modes whose files are already on this computer (no large download needed). */
  val readyModes: Set<FastGpuMode> = setOf(FastGpuMode.STANDARD),
  val hasOllamaQwen4: Boolean = false,
  val freeDiskGb: Double? = null,
  val gpuSummary: String? = null,
) {
  companion object {
    const val DEFAULT_PORT = 18088
    const val DEFAULT_ENDPOINT = "http://127.0.0.1:$DEFAULT_PORT/v1"
  }
}

/** Progress while setting up or starting a [FastGpuMode]. */
sealed interface FastGpuProgress {
  data object DownloadingEngine : FastGpuProgress

  data class DownloadingModel(val doneBytes: Long, val totalBytes: Long?) : FastGpuProgress

  data object Starting : FastGpuProgress

  data class Ready(val mode: FastGpuMode, val endpoint: String) : FastGpuProgress

  data class Failed(val reason: String) : FastGpuProgress
}

/**
 * Manages the optional fast local GPU engine (`llama-server`) on desktop. Desktop-only via Koin;
 * other platforms leave it unbound.
 */
interface FastGpuEngine : AutoCloseable {
  suspend fun status(): FastGpuStatus

  /**
   * Downloads any missing files for [mode], starts or stops the engine, and updates AI settings.
   */
  fun activate(mode: FastGpuMode): Flow<FastGpuProgress>

  /** Stops the running engine without changing the saved mode. */
  suspend fun stop()

  /** Starts the engine in the background on app launch when a fast GPU mode is saved. */
  suspend fun ensureStartedIfEnabled()

  override fun close()
}
