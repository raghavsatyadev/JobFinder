package io.github.raghavsatyadev.jobfinder.ui.pairing

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.jobfinder.shared.model.BackupManifest
import io.github.raghavsatyadev.jobfinder.ui.fake.SampleData
import io.github.raghavsatyadev.jobfinder.ui.platform.FoundComputer
import io.github.raghavsatyadev.jobfinder.ui.platform.PairingError
import io.github.raghavsatyadev.jobfinder.ui.platform.SavedComputer
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost

private val PREVIEW_FOUND =
  listOf(
    FoundComputer("id-1", "DESK-PC", "192.168.1.20:47821", savedKey = null),
    FoundComputer("id-2", "LAPTOP", "192.168.1.41:47821", savedKey = "id-2"),
  )

private val PREVIEW_SAVED =
  listOf(SavedComputer("id-2", "LAPTOP", "192.168.1.41:47821", active = false))

@Preview(name = "Light", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun PairingLightPreview() {
  PreviewHost(darkTheme = false) {
    PairingContent(
      state = PairingUiState(found = PREVIEW_FOUND, saved = PREVIEW_SAVED),
      onEvent = {},
      onStartSample = {},
    )
  }
}

@Preview(
  name = "Dark",
  widthDp = 412,
  heightDp = 915,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun PairingDarkPreview() {
  PreviewHost(darkTheme = true) {
    PairingContent(
      state = PairingUiState(found = PREVIEW_FOUND, saved = PREVIEW_SAVED),
      onEvent = {},
      onStartSample = {},
    )
  }
}

@Preview(name = "Approval Code", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun PairingApprovalPreview() {
  PreviewHost(darkTheme = false) {
    PairingContent(
      state = PairingUiState(busy = true, approval = PendingApproval("DESK-PC", "042917")),
      onEvent = {},
    )
  }
}

@Preview(name = "Busy", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun PairingBusyPreview() {
  PreviewHost(darkTheme = false) {
    PairingContent(
      state = PairingUiState(code = "http://192.168.1.20:47821", busy = true, canClose = true),
      onEvent = {},
    )
  }
}

@Preview(name = "Error", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun PairingErrorPreview() {
  PreviewHost(darkTheme = false) {
    PairingContent(
      state = PairingUiState(found = PREVIEW_FOUND, error = PairingError.DESKTOP_DID_NOT_ANSWER),
      onEvent = {},
    )
  }
}

@Preview(name = "Desktop Pairing Dialog", widthDp = 412, heightDp = 480, showBackground = true)
@Composable
private fun PairingApprovalDialogPreview() {
  PreviewHost(darkTheme = false) {
    PairingApprovalDialog(deviceName = "Pixel 9 Pro", code = "042917", onAllow = {}, onDeny = {})
  }
}

@Preview(name = "Desktop Restore Dialog", widthDp = 412, heightDp = 480, showBackground = true)
@Composable
private fun RestoreApprovalDialogPreview() {
  PreviewHost(darkTheme = false) {
    RestoreApprovalDialog(
      manifest = BackupManifest(exportedAt = SampleData.NOW, searches = 4, jobs = 128, notes = 9),
      onAllow = {},
      onDeny = {},
    )
  }
}
