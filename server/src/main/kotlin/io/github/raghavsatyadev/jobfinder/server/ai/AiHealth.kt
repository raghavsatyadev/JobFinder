package io.github.raghavsatyadev.jobfinder.server.ai

import io.github.raghavsatyadev.jobfinder.shared.model.AiProblem
import io.github.raghavsatyadev.jobfinder.shared.model.AiProblemKind
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.slf4j.LoggerFactory

/**
 * Which model sources keep failing, for Settings and the desktop's warning. A refused key, or
 * [FAILING_AFTER] other errors in a row, pauses an online source for every kind of work for
 * [PAUSE_MS]: the work goes to the other models meanwhile. Local Ollama, rate limits and quota
 * never pause a source. One answer or an edited key clears it at once; when the pause ends it is
 * tried again from a clean count. Pauses are kept in [pauseFile] across restarts.
 */
class AiHealth(
  private val pauseFile: Path? = null,
  private val clock: () -> Long = System::currentTimeMillis,
) {
  private val log = LoggerFactory.getLogger(AiHealth::class.java)
  private val streaks = ConcurrentHashMap<String, AiProblem>(read())
  private val expired = ConcurrentHashMap<String, AiProblem>()
  private val _problems = MutableStateFlow<List<AiProblem>>(emptyList())

  init {
    publish()
  }

  /** The sources with a problem now, the oldest first. */
  val problems: StateFlow<List<AiProblem>> = _problems.asStateFlow()

  /** Whether no work should try [routeId] now; a pause that has ended is cleared here. */
  fun paused(routeId: String): Boolean {
    val problem = streaks[routeId] ?: return false
    if (problem.pausedUntil == 0L) return false
    if (problem.pausedUntil > clock()) return true
    if (streaks.remove(routeId, problem)) changed()
    return false
  }

  fun succeeded(routeId: String) {
    if (streaks.remove(routeId) != null) changed()
  }

  fun failed(routeId: String, name: String, error: Throwable) {
    // Local Ollama is never paused for a day; a bad page or temporary error shouldn't stop it.
    if (routeId == AiProblem.LOCAL_ID) return
    val refused = error is AuthRefusedException
    val detail = reason(routeId, error)
    val before = streaks[routeId]
    val failures = (before?.failures ?: 0) + 1
    val pause = refused || failures >= FAILING_AFTER
    val now =
      AiProblem(
        routeId = routeId,
        name = name,
        kind = if (refused) AiProblemKind.KEY_REFUSED else AiProblemKind.FAILING,
        detail = detail,
        since = before?.since ?: clock(),
        failures = failures,
        pausedUntil =
          before?.pausedUntil?.takeIf { it > 0 } ?: if (pause) clock() + PAUSE_MS else 0,
      )
    streaks[routeId] = now
    if (pause && (before == null || before.pausedUntil == 0L)) {
      log.warn("{} paused for a day after {} failures: {}", name, failures, detail)
    }
    changed()
  }

  /** [routeId]'s key expired ([at]); `null` [at] clears it once the date is moved. */
  fun expiry(routeId: String, name: String, at: Long?) {
    val changed =
      if (at == null) expired.remove(routeId) != null
      else
        expired.putIfAbsent(routeId, AiProblem(routeId, name, AiProblemKind.KEY_EXPIRED, "", at)) ==
          null
    if (changed) publish()
  }

  /** The key was edited or removed, or the source restarted: try it again at once. */
  fun forget(routeId: String) {
    val a = streaks.remove(routeId)
    val b = expired.remove(routeId)
    if (a != null || b != null) changed()
  }

  private fun shown(p: AiProblem) = p.pausedUntil > 0

  private fun changed() {
    publish()
    write()
  }

  private fun publish() {
    _problems.value =
      (expired.values + streaks.values.filter(::shown))
        .distinctBy { it.routeId }
        .sortedBy { it.since }
  }

  private fun read(): Map<String, AiProblem> =
    try {
      val file = pauseFile
      if (file == null || !Files.exists(file)) emptyMap()
      else
        json
          .decodeFromString(LIST, Files.readString(file))
          .filter { it.pausedUntil > clock() && it.routeId != AiProblem.LOCAL_ID }
          .associate { it.routeId to it.copy(carriedOver = true) }
    } catch (e: Exception) {
      log.warn("Could not read the AI pauses: {}", e.message)
      emptyMap()
    }

  private fun write() {
    val file = pauseFile ?: return
    try {
      Files.createDirectories(file.parent)
      Files.writeString(file, json.encodeToString(LIST, streaks.values.filter(::shown)))
    } catch (e: Exception) {
      log.warn("Could not keep the AI pauses: {}", e.message)
    }
  }

  private companion object {
    const val FAILING_AFTER = 3
    const val PAUSE_MS = 24 * 60 * 60 * 1000L
    const val DETAIL_CHARS = 200
    val LIST = ListSerializer(AiProblem.serializer())
    val json = Json { ignoreUnknownKeys = true }

    /** What went wrong, in words a person reads: the cause, not the wrapped message. */
    fun reason(routeId: String, error: Throwable): String {
      val messages = generateSequence(error) { it.cause }.mapNotNull { it.message }.toList()
      val all = messages.joinToString(" ").lowercase()
      return when {
        error is AuthRefusedException -> "the site refused the key"
        "failed to connect" in all || "connection refused" in all ->
          if (routeId == AiProblem.LOCAL_ID && ":11434" in all) "Ollama is not running"
          else "the site could not be reached"
        "timeout" in all || "timed out" in all -> "no answer in time"
        else -> (messages.lastOrNull() ?: "unknown error").take(DETAIL_CHARS)
      }
    }
  }
}
