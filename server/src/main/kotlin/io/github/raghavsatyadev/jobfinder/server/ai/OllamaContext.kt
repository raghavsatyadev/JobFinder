package io.github.raghavsatyadev.jobfinder.server.ai

import io.ktor.client.HttpClient
import io.ktor.client.plugins.timeout
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import org.slf4j.LoggerFactory

/**
 * Reads an Ollama model's active context window from `/api/ps` (when loaded) or `/api/show`
 * (`parameters` -> `num_ctx`, falling back to `model_info["*.context_length"]`), cached briefly so
 * callers can size prompts to fit the model without hardcoding a single cap.
 */
object OllamaContext {
  private val log = LoggerFactory.getLogger(OllamaContext::class.java)
  private val json = Json { ignoreUnknownKeys = true }
  private val cache = ConcurrentHashMap<String, CachedEntry>()

  private val NUM_CTX_LINE = Regex("""(?im)^\s*num_ctx\s+(\d+)\s*$""")
  private const val CACHE_TTL_MS = 5 * 60_000L
  private const val TIMEOUT_MS = 3_000L
  private const val MIN_INPUT_TOKENS = 1_024
  private const val MIN_CHARS = 4_000
  private const val MAX_DYNAMIC_CHARS = 160_000
  private const val OUTPUT_RESERVE_SHARE = 0.25

  private data class CachedEntry(val contextTokens: Int?, val atMs: Long)

  /**
   * Maximum character count for variable page content so prompt + reserved output fit inside the
   * model's available context length. Returns `null` when the model's context length is unknown.
   */
  suspend fun charBudget(
    http: HttpClient,
    config: LlmConfig,
    maxTokens: Int,
    overheadTokens: Int,
    charsPerToken: Double,
    nowMs: Long = System.currentTimeMillis(),
  ): Int? {
    val contextTokens = contextLength(http, config, nowMs) ?: return null
    val outputReserve = minOf(maxTokens, (contextTokens * OUTPUT_RESERVE_SHARE).toInt())
    val inputTokens =
      (contextTokens - outputReserve - overheadTokens).coerceAtLeast(MIN_INPUT_TOKENS)
    return (inputTokens * charsPerToken).toInt().coerceIn(MIN_CHARS, MAX_DYNAMIC_CHARS)
  }

  /** Available context tokens for [config], cached for [CACHE_TTL_MS]. */
  suspend fun contextLength(
    http: HttpClient,
    config: LlmConfig,
    nowMs: Long = System.currentTimeMillis(),
  ): Int? {
    val root = ollamaRoot(config.baseUrl)
    val key = "$root|${config.model.trim()}"
    cache[key]
      ?.takeIf { nowMs - it.atMs < CACHE_TTL_MS }
      ?.let {
        return it.contextTokens
      }
    val resolved = fromPs(http, root, config.model) ?: fromShow(http, root, config.model)
    cache[key] = CachedEntry(resolved, nowMs)
    if (resolved != null) {
      log.debug("Ollama context length for {}: {} tokens", config.model, resolved)
    }
    return resolved
  }

  /** Drops the trailing `/v1` from an OpenAI-compatible Ollama base URL. */
  internal fun ollamaRoot(baseUrl: String): String {
    val trimmed = baseUrl.trim().trimEnd('/')
    return if (trimmed.endsWith("/v1")) trimmed.removeSuffix("/v1") else trimmed
  }

  private suspend fun fromPs(http: HttpClient, root: String, model: String): Int? =
    try {
      val response = http.get("$root/api/ps") { timeout { requestTimeoutMillis = TIMEOUT_MS } }
      if (!response.status.isSuccess()) return null
      val models =
        json.parseToJsonElement(response.bodyAsText()).jsonObject["models"]?.jsonArray
          ?: return null
      val entry =
        models
          .mapNotNull { it as? JsonObject }
          .firstOrNull { matchesModel(it["name"]?.jsonPrimitive?.contentOrNull, model) }
          ?: return null
      entry["context_length"]?.jsonPrimitive?.intOrNull?.takeIf { it > 0 }
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {
      null
    }

  private suspend fun fromShow(http: HttpClient, root: String, model: String): Int? =
    try {
      val response =
        http.post("$root/api/show") {
          contentType(ContentType.Application.Json)
          setBody(buildJsonObject { put("model", model.trim()) }.toString())
          timeout { requestTimeoutMillis = TIMEOUT_MS }
        }
      if (!response.status.isSuccess()) return null
      val body = json.parseToJsonElement(response.bodyAsText()).jsonObject
      val parameters = body["parameters"]?.jsonPrimitive?.contentOrNull.orEmpty()
      NUM_CTX_LINE.find(parameters)?.groupValues?.getOrNull(1)?.toIntOrNull()?.takeIf { it > 0 }
        ?: body["model_info"]
          ?.jsonObject
          ?.entries
          ?.firstOrNull { (k, _) -> k.endsWith(".context_length") }
          ?.value
          ?.jsonPrimitive
          ?.intOrNull
          ?.takeIf { it > 0 }
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {
      null
    }

  private fun matchesModel(candidate: String?, requested: String): Boolean {
    if (candidate.isNullOrBlank()) return false
    val req = requested.trim()
    return candidate == req ||
      candidate == "$req:latest" ||
      candidate.removeSuffix(":latest") == req
  }
}
