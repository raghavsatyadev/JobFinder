package io.github.raghavsatyadev.jobfinder.desktop.dev

import io.github.raghavsatyadev.jobfinder.server.db.ServerDatabaseFactory
import io.github.raghavsatyadev.jobfinder.server.http.LanAddress
import io.github.raghavsatyadev.jobfinder.server.http.ServerEndpoint
import io.github.raghavsatyadev.jobfinder.shared.model.ServerSettings
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.absolute
import kotlin.io.path.exists
import kotlin.system.exitProcess
import kotlinx.coroutines.runBlocking

/**
 * Dev tool, not part of the app: prints the pairing code of the desktop app whose database is named
 * by the first argument (`.../jobfinder.db`, encrypted or not), for `androidCMP/maestro/run.sh`.
 * Reads a copy, so the running app is left alone.
 */
fun main(args: Array<String>) {
  val source = Path.of(args.first()).absolute()
  check(source.parent.exists()) { "No such folder: ${source.parent}" }
  val scratch = Files.createTempDirectory("jobfinder-pairing")
  val code =
    try {
      val db = ServerDatabaseFactory.create(ServerDatabaseFactory.copyTo(source, scratch))
      val settings = runBlocking { db.settingsDao().get() }
      db.close()
      val token =
        checkNotNull(settings?.pairingToken?.ifBlank { null }) {
          "The app has no pairing token yet"
        }
      val host = checkNotNull(LanAddress.pick(null)) { "No local network address" }.hostAddress
      ServerEndpoint(host, settings.serverPort.takeIf { it > 0 } ?: ServerSettings.DEFAULT_PORT)
        .pairingCode(token)
    } finally {
      scratch.toFile().deleteRecursively()
    }
  println(code)
  exitProcess(0)
}
