package io.github.raghavsatyadev.jobfinder.desktop.models

import com.sun.jna.Platform
import io.github.raghavsatyadev.jobfinder.server.ai.AiService
import io.github.raghavsatyadev.jobfinder.shared.model.AiProvider
import io.github.raghavsatyadev.jobfinder.shared.model.AiSettings
import io.github.raghavsatyadev.jobfinder.ui.platform.FastGpuEngine
import io.github.raghavsatyadev.jobfinder.ui.platform.FastGpuMode
import io.github.raghavsatyadev.jobfinder.ui.platform.FastGpuProgress
import io.github.raghavsatyadev.jobfinder.ui.platform.FastGpuStatus
import io.github.raghavsatyadev.jobfinder.ui.platform.PcProfile
import java.io.File
import java.util.zip.ZipInputStream
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.ProducerScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import org.slf4j.LoggerFactory

/**
 * Desktop [FastGpuEngine]: detects NVIDIA 12 GB+ GPUs, downloads `llama-server` and ISTA GSQ-RCO
 * GGUF files on demand (or reuses existing files / Ollama `qwen4` blob), and keeps `AiSettings`
 * pointed at the managed local endpoint.
 */
class DesktopFastGpuEngine(
  private val dataDir: File,
  private val ai: AiService,
  private val profiler: suspend () -> PcProfile,
) : FastGpuEngine {
  private val log = LoggerFactory.getLogger("jobfinder.fastgpu")
  private val server = LlamaServerProcess(dataDir.resolve("fast-gpu"))
  private val modeFile = dataDir.resolve("fast-gpu-mode.txt")

  override suspend fun status(): FastGpuStatus =
    withContext(Dispatchers.IO) {
      val profile = runCatching { profiler() }.getOrNull()
      val isNvidia = profile?.gpuName?.contains("nvidia", ignoreCase = true) == true
      val vram = profile?.vramGb ?: 0.0
      val supported =
        Platform.isWindows() && ((isNvidia && vram >= MIN_VRAM_GB) || findServerExe() != null)
      val saved = readSavedMode()
      val ollamaBlob = resolveOllamaQwen4Blob()
      val ready = buildSet {
        add(FastGpuMode.STANDARD)
        if (findModelFiles(FastGpuMode.BALANCED) != null) add(FastGpuMode.BALANCED)
        if (ollamaBlob != null) add(FastGpuMode.BOOST_CURRENT)
        if (findModelFiles(FastGpuMode.MAX_ACCURACY) != null) add(FastGpuMode.MAX_ACCURACY)
      }
      val gpuText =
        profile?.gpuName?.let { name ->
          val gb = profile.vramGb?.let { "${it.toInt()} GB" }
          if (gb != null) "$name ($gb)" else name
        }
      FastGpuStatus(
        supported = supported,
        activeMode = saved,
        running = server.isRunning(),
        endpoint = server.endpoint,
        readyModes = ready,
        hasOllamaQwen4 = ollamaBlob != null,
        freeDiskGb = profile?.freeDiskGb,
        gpuSummary = gpuText,
      )
    }

  override fun activate(mode: FastGpuMode): Flow<FastGpuProgress> = channelFlow {
    try {
      if (mode == FastGpuMode.STANDARD) {
        server.stop()
        saveMode(FastGpuMode.STANDARD)
        val current = ai.settings()
        if (current.provider == AiProvider.OLLAMA && current.baseUrl == server.endpoint) {
          ai.save(AiSettings(AiProvider.OLLAMA, current.model, null), key = null)
        }
        send(FastGpuProgress.Ready(FastGpuMode.STANDARD, AiProvider.OLLAMA.defaultBaseUrl))
        return@channelFlow
      }

      val exe = ensureServerExe()
      val modelFile =
        when (mode) {
          FastGpuMode.BOOST_CURRENT ->
            resolveOllamaQwen4Blob()
              ?: throw IllegalStateException(
                "No Ollama qwen4 model was found. Download it in Standard mode first, or pick Balanced."
              )
          FastGpuMode.BALANCED,
          FastGpuMode.MAX_ACCURACY -> ensureModelFiles(mode)
          FastGpuMode.STANDARD -> error("unreachable")
        }

      send(FastGpuProgress.Starting)
      server.start(
        serverExe = exe,
        modelFile = modelFile,
        useMoeCacheFit = mode != FastGpuMode.BALANCED,
      )
      saveMode(mode)
      ai.save(AiSettings(AiProvider.OLLAMA, LlamaServerProcess.MODEL_ALIAS, server.endpoint), null)
      send(FastGpuProgress.Ready(mode, server.endpoint))
    } catch (e: Exception) {
      if (e is CancellationException) throw e
      log.warn("Fast GPU activation failed for {}", mode, e)
      send(FastGpuProgress.Failed(e.message ?: "Could not start the fast GPU engine."))
    }
  }
    .flowOn(Dispatchers.IO)

  override suspend fun stop() = server.stop()

  override suspend fun ensureStartedIfEnabled() {
    val mode = withContext(Dispatchers.IO) { readSavedMode() }
    if (mode == FastGpuMode.STANDARD || server.isRunning()) return
    withContext(Dispatchers.IO) {
      val exe = findServerExe() ?: return@withContext
      val modelFile =
        when (mode) {
          FastGpuMode.BOOST_CURRENT -> resolveOllamaQwen4Blob()
          FastGpuMode.BALANCED,
          FastGpuMode.MAX_ACCURACY -> findModelFiles(mode)
          FastGpuMode.STANDARD -> null
        } ?: return@withContext
      runCatching {
        server.start(exe, modelFile, useMoeCacheFit = mode != FastGpuMode.BALANCED)
      }
        .onFailure { log.warn("Auto-start of fast GPU engine failed", it) }
    }
  }

  override fun close() = server.close()

  private fun readSavedMode(): FastGpuMode =
    runCatching { modeFile.takeIf(File::exists)?.readText()?.let(FastGpuMode::fromId) }.getOrNull()
      ?: FastGpuMode.STANDARD

  private fun saveMode(mode: FastGpuMode) {
    modeFile.parentFile?.mkdirs()
    modeFile.writeText(mode.id)
  }

  private fun serverDirs(): List<File> = buildList {
    System.getenv("LOCALAPPDATA")?.takeIf(String::isNotBlank)?.let {
      add(File(it, "llama-cpp"))
    }
    add(dataDir.resolve("llama-cpp"))
  }

  private fun findServerExe(): File? =
    serverDirs().map { it.resolve("llama-server.exe") }.firstOrNull(File::isFile)

  private suspend fun ProducerScope<FastGpuProgress>.ensureServerExe(): File {
    findServerExe()?.let {
      return it
    }
    send(FastGpuProgress.DownloadingEngine)
    val installDir = serverDirs().first()
    installDir.mkdirs()
    val z1 = installDir.resolve("llama-$LLAMA_TAG-cuda.zip")
    val z2 = installDir.resolve("cudart-$LLAMA_TAG-cuda.zip")
    val base = "https://github.com/ggml-org/llama.cpp/releases/download/$LLAMA_TAG"
    try {
      curlDownload("$base/llama-$LLAMA_TAG-bin-win-cuda-$CUDA_VER-x64.zip", z1, null)
      curlDownload("$base/cudart-llama-bin-win-cuda-$CUDA_VER-x64.zip", z2, null)
      unzip(z1, installDir)
      unzip(z2, installDir)
    } finally {
      z1.delete()
      z2.delete()
    }
    return installDir.resolve("llama-server.exe").takeIf(File::isFile)
      ?: throw IllegalStateException(
        "Engine download finished, but llama-server.exe was not found."
      )
  }

  private fun modelSearchDirs(sub: String): List<File> = buildList {
    System.getenv("OLLAMA_MODELS")?.takeIf(String::isNotBlank)?.let {
      add(File(it, "gguf").resolve(sub))
    }
    add(dataDir.resolve("models").resolve(sub))
  }

  private fun specFor(mode: FastGpuMode): ModelSpec =
    when (mode) {
      FastGpuMode.BALANCED ->
        ModelSpec(
          dirName = "ista-qwen4-iq3-xxs",
          part1Name = "Qwen4-35B-A3B-GSQ-RCO-IQ3_XXS-00001-of-00002.gguf",
          part2Name = "Qwen4-35B-A3B-GSQ-RCO-IQ3_XXS-00002-of-00002.gguf",
          part1Url = "$ISTA_BASE/Qwen4-35B-A3B-GSQ-RCO-IQ3_XXS-00001-of-00002.gguf",
          part2Url = "$ISTA_BASE/ngram/Qwen4-35B-A3B-ngram-Q8_0.gguf",
          totalBytes = 37_300_000_000L,
        )
      FastGpuMode.MAX_ACCURACY ->
        ModelSpec(
          dirName = "ista-qwen4-q3-k-xl",
          part1Name = "Qwen4-35B-A3B-GSQ-RCO-Q3_K_XL-00001-of-00002.gguf",
          part2Name = "Qwen4-35B-A3B-GSQ-RCO-Q3_K_XL-00002-of-00002.gguf",
          part1Url = "$ISTA_BASE/Qwen4-35B-A3B-GSQ-RCO-Q3_K_XL-00001-of-00002.gguf",
          part2Url = "$ISTA_BASE/ngram/Qwen4-35B-A3B-ngram-Q8_0.gguf",
          totalBytes = 40_530_000_000L,
        )
      else -> error("No download spec for $mode")
    }

  private fun findModelFiles(mode: FastGpuMode): File? {
    val spec = specFor(mode)
    for (dir in modelSearchDirs(spec.dirName)) {
      val f1 = dir.resolve(spec.part1Name)
      val f2 = dir.resolve(spec.part2Name)
      if (
        f1.isFile && f2.isFile && f1.length() > MIN_MODEL_BYTES && f2.length() > MIN_MODEL_BYTES
      ) {
        return f1
      }
    }
    return null
  }

  private suspend fun ProducerScope<FastGpuProgress>.ensureModelFiles(mode: FastGpuMode): File {
    findModelFiles(mode)?.let {
      return it
    }
    val spec = specFor(mode)
    val dir = dataDir.resolve("models").resolve(spec.dirName).apply { mkdirs() }
    val f1 = dir.resolve(spec.part1Name)
    val f2 = dir.resolve(spec.part2Name)
    curlDownload(spec.part1Url, f1) { done ->
      trySend(FastGpuProgress.DownloadingModel(done + f2.length(), spec.totalBytes))
    }
    curlDownload(spec.part2Url, f2) { done ->
      trySend(FastGpuProgress.DownloadingModel(f1.length() + done, spec.totalBytes))
    }
    return f1
  }

  private suspend fun curlDownload(
    url: String,
    dest: File,
    onBytes: ((Long) -> Unit)?,
  ) {
    val proc =
      ProcessBuilder(
          "curl.exe",
          "-4",
          "-L",
          "-C",
          "-",
          "--fail",
          "--retry",
          "3",
          "-sS",
          "-o",
          dest.absolutePath,
          url,
        )
        .redirectErrorStream(true)
        .start()
    try {
      while (proc.isAlive) {
        onBytes?.invoke(if (dest.exists()) dest.length() else 0L)
        delay(500)
      }
      val code = proc.exitValue()
      if (code != 0) {
        val err = runCatching {
          proc.inputStream.bufferedReader().readText().trim()
        }
          .getOrDefault("")
        throw IllegalStateException("Download failed (exit $code). $err".trim())
      }
      onBytes?.invoke(dest.length())
    } catch (e: CancellationException) {
      proc.destroyForcibly()
      throw e
    }
  }

  private fun unzip(zipFile: File, targetDir: File) {
    val canonicalTarget = targetDir.canonicalPath + File.separator
    ZipInputStream(zipFile.inputStream().buffered()).use { zis ->
      var entry = zis.nextEntry
      while (entry != null) {
        val out = File(targetDir, entry.name)
        if (!out.canonicalPath.startsWith(canonicalTarget)) {
          throw IllegalStateException("Unsafe zip entry: ${entry.name}")
        }
        if (entry.isDirectory) {
          out.mkdirs()
        } else {
          out.parentFile?.mkdirs()
          out.outputStream().use { zis.copyTo(it) }
        }
        zis.closeEntry()
        entry = zis.nextEntry
      }
    }
  }

  private fun resolveOllamaQwen4Blob(): File? = runCatching {
    val proc =
      ProcessBuilder("ollama", "show", "qwen4:latest", "--modelfile")
        .redirectErrorStream(true)
        .start()
    val lines = proc.inputStream.bufferedReader().readLines()
    if (proc.waitFor() != 0) return@runCatching null
    lines
      .asSequence()
      .map(String::trim)
      .filter { it.startsWith("FROM ") }
      .map { File(it.removePrefix("FROM ").trim()) }
      .firstOrNull { it.isFile && it.length() > MIN_MODEL_BYTES }
  }
    .getOrNull()

  private data class ModelSpec(
    val dirName: String,
    val part1Name: String,
    val part2Name: String,
    val part1Url: String,
    val part2Url: String,
    val totalBytes: Long,
  )

  private companion object {
    const val MIN_VRAM_GB = 11.5
    const val MIN_MODEL_BYTES = 1_000_000_000L
    const val LLAMA_TAG = "b13839"
    const val CUDA_VER = "13.5"
    const val ISTA_BASE =
      "https://huggingface.co/ISTA-DASLab/Qwen4-35B-A3B-GSQ-RCO-GGUF/resolve/main"
  }
}
