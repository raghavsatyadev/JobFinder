package io.github.raghavsatyadev.jobfinder.ui.platform

import kotlinx.coroutines.flow.StateFlow

/** Where the self-updater is; only [Idle] shows nothing. */
sealed interface AppUpdateState {
  data object Idle : AppUpdateState

  /** A check the user asked for is running; checks on start run quietly. */
  data object Checking : AppUpdateState

  /** The user's check found nothing newer than [version], the installed one. */
  data class UpToDate(val version: String) : AppUpdateState

  /** A newer release, [version] without the leading "v", and its notes from GitHub. */
  data class Available(val version: String, val notes: String) : AppUpdateState

  /** The release's APK is downloading; [progress] is 0 to 1, or `null` when the size is unknown. */
  data class Downloading(val version: String, val progress: Float?) : AppUpdateState

  /**
   * The APK is downloaded, but Android needs the user to allow installs from this app first. The
   * system screen is open; [AppUpdates.install] again installs it once allowed.
   */
  data class NeedsPermission(val version: String) : AppUpdateState

  /** The check or the download failed (offline, GitHub down, no APK in the release). */
  data object Failed : AppUpdateState
}

/**
 * The self-updater of the APK published on GitHub Releases. Bound only in builds that update
 * themselves (Android `SELF_UPDATE_ENABLED`); the Play Store build, desktop and iOS leave it out,
 * so resolve it with `getOrNull()`: `null` means no update UI and no update check.
 */
interface AppUpdates {
  val state: StateFlow<AppUpdateState>

  /** The installed version, as shown in Settings. */
  val currentVersion: String

  /**
   * Looks for a newer release. [manual] `false` is the check on start: at most once a day, and it
   * shows something only when there is an update.
   */
  fun check(manual: Boolean)

  /** Downloads the newer release's APK, if not yet, and opens the system installer on it. */
  fun install()

  /** Closes the dialog; the update is offered again on a later check. */
  fun dismiss()
}
