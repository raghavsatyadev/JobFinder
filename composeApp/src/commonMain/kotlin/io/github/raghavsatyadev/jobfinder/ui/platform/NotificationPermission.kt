package io.github.raghavsatyadev.jobfinder.ui.platform

import kotlinx.coroutines.flow.StateFlow

/**
 * Runtime notification permission for the phone client. Bound on Android and iOS; absent on
 * desktop.
 */
interface NotificationPermission {
  /** `true` once allowed (or on OS versions where no runtime prompt is needed). */
  val granted: StateFlow<Boolean>

  /** `true` after refusal when the OS will not show the prompt again; user can open settings. */
  val permanentlyDenied: StateFlow<Boolean>

  /** Re-reads the system permission state (e.g. after returning from system settings). */
  fun refresh()

  /** Requests notification permission from the OS, or opens settings if permanently denied. */
  fun request()

  /** Opens the app's system notification settings. */
  fun openSettings()
}
