package io.github.raghavsatyadev.jobfinder.ui.pairing

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.jobfinder.ui.platform.DoctorCheck
import io.github.raghavsatyadev.jobfinder.ui.platform.DoctorCheckKind
import io.github.raghavsatyadev.jobfinder.ui.platform.DoctorCheckState
import io.github.raghavsatyadev.jobfinder.ui.platform.DoctorProblem
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost

private val FIREWALL_STATE =
  DoctorUiState(
    computer = "DESK-PC",
    checks =
      listOf(
        DoctorCheck(DoctorCheckKind.WIFI, DoctorCheckState.PASSED),
        DoctorCheck(DoctorCheckKind.SAME_NETWORK, DoctorCheckState.PASSED),
        DoctorCheck(DoctorCheckKind.FOUND, DoctorCheckState.PASSED),
        DoctorCheck(
          DoctorCheckKind.PORT,
          DoctorCheckState.FAILED,
          DoctorProblem.PORT_TIMEOUT,
        ),
        DoctorCheck(DoctorCheckKind.APP, DoctorCheckState.SKIPPED),
        DoctorCheck(DoctorCheckKind.TOKEN, DoctorCheckState.SKIPPED),
      ),
  )

@Preview(name = "Light", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun ConnectionDoctorLightPreview() {
  PreviewHost(darkTheme = false) { ConnectionDoctorContent(state = FIREWALL_STATE, onEvent = {}) }
}

@Preview(
  name = "Dark",
  widthDp = 412,
  heightDp = 915,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun ConnectionDoctorDarkPreview() {
  PreviewHost(darkTheme = true) { ConnectionDoctorContent(state = FIREWALL_STATE, onEvent = {}) }
}

@Preview(name = "All Good", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun ConnectionDoctorAllGoodPreview() {
  PreviewHost(darkTheme = false) {
    ConnectionDoctorContent(
      state =
        DoctorUiState(
          computer = "DESK-PC",
          checks = DoctorCheckKind.entries.map { DoctorCheck(it, DoctorCheckState.PASSED) },
        ),
      onEvent = {},
    )
  }
}

@Preview(name = "Banner Light", widthDp = 412, showBackground = true)
@Composable
private fun ConnectionBannerLightPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    ConnectionBanner(computer = "DESK-PC", onFix = {})
  }
}

@Preview(
  name = "Banner Dark",
  widthDp = 412,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun ConnectionBannerDarkPreview() {
  PreviewHost(darkTheme = true, fillMaxSize = false) {
    ConnectionBanner(computer = "DESK-PC", onFix = {})
  }
}
