package io.github.raghavsatyadev.jobfinder.desktop.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.raghavsatyadev.appkit.desktop.tray.TrayIcon
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.pairing_request_notify_text
import io.github.raghavsatyadev.jobfinder.resources.pairing_request_notify_title
import io.github.raghavsatyadev.jobfinder.resources.restore_request_notify_text
import io.github.raghavsatyadev.jobfinder.resources.restore_request_notify_title
import io.github.raghavsatyadev.jobfinder.server.http.PairingRequests
import io.github.raghavsatyadev.jobfinder.server.http.RestoreRequests
import io.github.raghavsatyadev.jobfinder.ui.pairing.PairingApprovalDialog
import io.github.raghavsatyadev.jobfinder.ui.pairing.RestoreApprovalDialog
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.getString

/** How often an unanswered pairing request is checked for expiry. */
private const val PAIRING_EXPIRY_CHECK_MS = 5_000L

/**
 * Shows a phone's pairing request over the main window: brings the window forward, tells the user
 * through the tray, and expires the request once nobody answers in time.
 */
@Composable
internal fun PairingApproval(
  pairing: PairingRequests,
  windows: MainWindowRequests,
  tray: TrayIcon,
) {
  val request by pairing.pending.collectAsStateWithLifecycle()
  val current = request ?: return
  LaunchedEffect(current.id) {
    windows.show()
    tray.notify(
      getString(Res.string.pairing_request_notify_title),
      getString(Res.string.pairing_request_notify_text, current.deviceName),
      sound = true,
    )
    while (true) {
      delay(PAIRING_EXPIRY_CHECK_MS)
      pairing.expireOld()
    }
  }
  PairingApprovalDialog(
    current.deviceName,
    current.code,
    onAllow = { pairing.approve(current.id) },
    onDeny = { pairing.deny(current.id) },
  )
}

/** Shows a phone's request to replace everything here with its backup, like a pairing request. */
@Composable
internal fun RestoreApproval(
  restores: RestoreRequests,
  windows: MainWindowRequests,
  tray: TrayIcon,
) {
  val request by restores.pending.collectAsStateWithLifecycle()
  val current = request ?: return
  LaunchedEffect(current.id) {
    windows.show()
    tray.notify(
      getString(Res.string.restore_request_notify_title),
      getString(Res.string.restore_request_notify_text),
      sound = true,
    )
  }
  RestoreApprovalDialog(
    current.manifest,
    onAllow = { restores.approve(current.id) },
    onDeny = { restores.deny(current.id) },
  )
}
