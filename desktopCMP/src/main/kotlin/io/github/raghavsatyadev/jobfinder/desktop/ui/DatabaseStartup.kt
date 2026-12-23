package io.github.raghavsatyadev.jobfinder.desktop.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.raghavsatyadev.appkit.database.DatabaseKeyStoreException
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.database_key_missing
import io.github.raghavsatyadev.jobfinder.resources.database_keyring_locked
import io.github.raghavsatyadev.jobfinder.resources.database_keyring_timeout
import io.github.raghavsatyadev.jobfinder.resources.database_keyring_unavailable
import io.github.raghavsatyadev.jobfinder.resources.database_open_failed
import io.github.raghavsatyadev.jobfinder.server.db.ServerDatabase
import io.github.raghavsatyadev.jobfinder.server.db.ServerDatabaseFactory
import java.nio.file.Path
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.slf4j.LoggerFactory

/** Where opening the database is at startup. */
internal sealed interface DatabaseState {
  data object Opening : DatabaseState

  data object Ready : DatabaseState

  /** It did not open. [reason] is null when the system keyring is not the cause. */
  data class Failed(val reason: DatabaseKeyStoreException.Reason?) : DatabaseState
}

/**
 * Opens the database at [path] before anything that needs it, so a locked or missing Linux keyring
 * shows [DatabaseUnlockScreen] instead of stopping the app. [database] resolves the app's one.
 */
internal class DatabaseStartup(private val path: Path, private val database: () -> ServerDatabase) {
  private val running = Mutex()

  var state: DatabaseState by mutableStateOf(DatabaseState.Opening)
    private set

  /**
   * Opens the database, and runs [onReady] before [state] says so. A second call while one runs
   * does nothing. [startEmpty] gives up on data whose key is missing: only after the user agreed.
   */
  suspend fun open(startEmpty: Boolean = false, onReady: () -> Unit) {
    if (state == DatabaseState.Ready || !running.tryLock()) return
    try {
      state = DatabaseState.Opening
      val failure = tryOpen(startEmpty)
      if (failure == null) onReady()
      state = failure ?: DatabaseState.Ready
    } finally {
      running.unlock()
    }
  }

  private suspend fun tryOpen(startEmpty: Boolean): DatabaseState.Failed? =
    try {
      // Interruptible: waiting for an unlock prompt must not keep a closed app running.
      runInterruptible(Dispatchers.IO) {
        if (startEmpty) ServerDatabaseFactory.startEmpty(path)
        else ServerDatabaseFactory.prepare(path)
      }
      withContext(Dispatchers.IO) { database().settingsDao().get() }
      null
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      log.error("The database did not open", e)
      DatabaseState.Failed(e.keyStoreReason())
    }

  private companion object {
    val log = LoggerFactory.getLogger(DatabaseStartup::class.java)
  }
}

/** For the `serve` and `scan` commands: says why the database cannot open and returns false. */
internal fun prepareDatabaseForCommand(path: Path): Boolean =
  try {
    ServerDatabaseFactory.prepare(path)
    true
  } catch (e: DatabaseKeyStoreException) {
    println(runBlocking { getString(databaseMessage(e.reason)) })
    false
  }

internal fun databaseMessage(reason: DatabaseKeyStoreException.Reason?): StringResource =
  when (reason) {
    DatabaseKeyStoreException.Reason.LOCKED -> Res.string.database_keyring_locked
    DatabaseKeyStoreException.Reason.TIMEOUT -> Res.string.database_keyring_timeout
    DatabaseKeyStoreException.Reason.UNAVAILABLE -> Res.string.database_keyring_unavailable
    DatabaseKeyStoreException.Reason.KEY_MISSING -> Res.string.database_key_missing
    null -> Res.string.database_open_failed
  }

private fun Throwable.keyStoreReason(): DatabaseKeyStoreException.Reason? =
  generateSequence(this) { it.cause }
    .filterIsInstance<DatabaseKeyStoreException>()
    .firstOrNull()
    ?.reason
