package io.github.raghavsatyadev.jobfinder.server.mcp

import io.github.raghavsatyadev.jobfinder.server.ai.SecretStore
import io.github.raghavsatyadev.jobfinder.server.http.PairingAuthProvider
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.engine.EmbeddedServer
import io.ktor.server.engine.connector
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.netty.NettyApplicationEngine
import io.ktor.server.request.receiveText
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.RoutingCall
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.routing
import java.security.SecureRandom
import java.util.Base64
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.slf4j.LoggerFactory

/** Where agents reach the MCP server, or why they can't. */
data class McpEndpoint(val url: String?, val portInUse: Boolean = false)

/**
 * Serves [McpServer] at `http://127.0.0.1:<port>/mcp` for AI agents on this computer: never on the
 * network, and every `/mcp` request needs the agent token (`Authorization: Bearer`), which is kept
 * in the protected store and differs from the phones' pairing token. Requests from a web page (an
 * `Origin` other than localhost) are refused, so a site can't reach it through the browser.
 *
 * `/health` needs no token: it only says that JobFinder is running, for the browser extension.
 */
class McpServerHost(
  private val server: McpServer,
  private val secrets: SecretStore,
  private val port: Int = DEFAULT_PORT,
) {
  private val log = LoggerFactory.getLogger(McpServerHost::class.java)
  /** Guards [running] and [startCount], which [start] and [stop] change from different threads. */
  private val lock = Any()
  private var startCount = 0
  private var running:
    EmbeddedServer<NettyApplicationEngine, NettyApplicationEngine.Configuration>? =
    null
  private val _endpoint = MutableStateFlow(McpEndpoint(null))
  val endpoint: StateFlow<McpEndpoint> = _endpoint.asStateFlow()
  private val _healthPort = MutableStateFlow<Int?>(null)

  /** The port that answers `/health`, or `null` while the server is off. */
  val healthPort: StateFlow<Int?> = _healthPort.asStateFlow()

  /** The agent token, made on first use. */
  fun token(): String = secrets.get(TOKEN_NAME) ?: newToken()

  /** Replaces the token; agents set up with the old one stop working. */
  fun rotateToken(): String = newToken()

  private fun newToken(): String {
    val bytes = ByteArray(TOKEN_BYTES).also(SecureRandom()::nextBytes)
    val token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    secrets.put(TOKEN_NAME, token)
    return token
  }

  suspend fun start() {
    val attempt = synchronized(lock) { if (running != null) return else ++startCount }
    if (!secrets.available) {
      log.warn("No protected store for the agent token; the MCP server stays off")
      return
    }
    token()
    try {
      withContext(Dispatchers.IO) {
        val engine =
          embeddedServer(
              Netty,
              configure = {
                connector {
                  host = HOST
                  port = this@McpServerHost.port
                }
              },
              module = { mcpModule() },
            )
            .start(wait = false)
        // Kept here, so a cancelled or stopped start never leaves a server nobody can stop.
        val kept =
          synchronized(lock) {
            (attempt == startCount).also {
              if (it) {
                running = engine
                _endpoint.value = McpEndpoint("http://$HOST:$port$PATH")
                _healthPort.value = port
              }
            }
          }
        if (kept) log.info("MCP server for AI agents on http://{}:{}{}", HOST, port, PATH)
        else engine.stop(GRACE_MILLIS, TIMEOUT_MILLIS)
      }
    } catch (e: Exception) {
      if (e is CancellationException) throw e
      log.error("Could not start the MCP server on {}:{}", HOST, port, e)
      synchronized(lock) {
        if (attempt == startCount) _endpoint.value = McpEndpoint(null, portInUse = true)
      }
    }
  }

  fun stop() {
    val engine =
      synchronized(lock) {
        startCount++ // A start still in progress stops its server itself.
        _endpoint.value = McpEndpoint(null)
        _healthPort.value = null
        running.also { running = null }
      }
    engine?.stop(GRACE_MILLIS, TIMEOUT_MILLIS)
  }

  private fun Application.mcpModule() {
    routing {
      get(HEALTH_PATH) {
        val host = call.request.headers[HttpHeaders.Host]
        val origin = call.request.headers[HttpHeaders.Origin]
        // Another Host means a web page reached this port through a name of its own.
        if (
          host == null ||
            !LOCAL_HOST.matches(host) ||
            (origin != null && !LOCAL_ORIGIN.matches(origin) && origin !in EXTENSION_ORIGINS)
        ) {
          call.respond(HttpStatusCode.Forbidden)
          return@get
        }
        call.response.header(HttpHeaders.CacheControl, "no-store")
        call.respondText(HEALTH_BODY, ContentType.Application.Json)
      }
      post(PATH) {
        if (!allowed(call)) return@post
        val answer = server.handle(call.receiveText())
        if (answer == null) call.respond(HttpStatusCode.Accepted)
        else call.respondText(answer, ContentType.Application.Json)
      }
      // No server-to-agent stream and no sessions.
      get(PATH) { call.respond(HttpStatusCode.MethodNotAllowed) }
      delete(PATH) { call.respond(HttpStatusCode.MethodNotAllowed) }
    }
  }

  private suspend fun allowed(call: RoutingCall): Boolean {
    val origin = call.request.headers[HttpHeaders.Origin]
    if (origin != null && !LOCAL_ORIGIN.matches(origin)) {
      call.respond(HttpStatusCode.Forbidden)
      return false
    }
    val presented = PairingAuthProvider.bearerToken(call.request.headers[HttpHeaders.Authorization])
    if (presented == null || !PairingAuthProvider.constantTimeEquals(presented, token())) {
      call.response.header(HttpHeaders.WWWAuthenticate, "Bearer realm=\"jobfinder-mcp\"")
      call.respond(HttpStatusCode.Unauthorized)
      return false
    }
    return true
  }

  companion object {
    const val DEFAULT_PORT = 47822
    const val HOST = "127.0.0.1"
    const val PATH = "/mcp"
    const val HEALTH_PATH = "/health"
    private const val HEALTH_BODY = """{"status":"ok","app":"jobfinder"}"""
    /** The ids of JobFinder Helper (Chrome and the app's own copy, then Edge). */
    private val EXTENSION_ORIGINS =
      setOf(
        "chrome-extension://cnleajglbkmfgfkfihheoacmojpklpop",
        "chrome-extension://bhlgbhbkomplehemejkaipddkjcjjdol",
      )
    private const val TOKEN_NAME = "mcp-agent-token"
    private const val TOKEN_BYTES = 32
    private const val GRACE_MILLIS = 300L
    private const val TIMEOUT_MILLIS = 1_000L
    private val LOCAL_HOST = Regex("""^(localhost|127\.0\.0\.1)(:\d+)?$""", RegexOption.IGNORE_CASE)
    private val LOCAL_ORIGIN = Regex("""^https?://(localhost|127\.0\.0\.1|\[::1])(:\d+)?$""")
  }
}
