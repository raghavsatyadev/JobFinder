package io.github.raghavsatyadev.jobfinder.ui.settings

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.settings_frequency_4_hours
import io.github.raghavsatyadev.jobfinder.shared.model.ScannerSettings
import io.github.raghavsatyadev.jobfinder.shared.model.ServerSettings
import io.github.raghavsatyadev.jobfinder.ui.platform.PairingInfo
import io.github.raghavsatyadev.jobfinder.ui.platform.SavedComputer
import io.github.raghavsatyadev.jobfinder.ui.platform.SignInCheck
import io.github.raghavsatyadev.jobfinder.ui.platform.SignInCopy
import io.github.raghavsatyadev.jobfinder.ui.platform.SignInPage
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost

private val PREVIEW_PAIRING =
  PairingInfo(
    baseUrl = "http://192.168.1.20:47821",
    pairingCode =
      "{\"url\":\"http://192.168.1.20:47821\",\"token\":\"q8Zt3nV1xY0aB7cD9eF2gH4jK6mN8pR1\",\"version\":1}",
  )

private val PREVIEW_COMPUTERS =
  listOf(
    SavedComputer("id-1", "DESK-PC", "192.168.1.20:47821", active = true),
    SavedComputer("id-2", "LAPTOP", "192.168.1.41:47821", active = false),
  )

private val PREVIEW_SETTINGS =
  SettingsUiState(
    loading = false,
    scanner = ScannerSettings(),
    desktop = true,
    pairing = PREVIEW_PAIRING,
    portInput = ServerSettings.DEFAULT_PORT.toString(),
    savedPort = ServerSettings.DEFAULT_PORT,
  )

@Composable
private fun PreviewSettingsScreen(
  state: SettingsUiState,
  section: SettingsSection? = null,
  darkTheme: Boolean = false,
  offline: Boolean = false,
  onOpenHelp: (() -> Unit)? = {},
) {
  PreviewHost(darkTheme = darkTheme, offline = offline) {
    SettingsContent(
      state = state,
      onEvent = {},
      snackbar = remember { SnackbarHostState() },
      resume = {},
      backup = {},
      layout = {},
      ai = {},
      keys = {},
      answers = {},
      agents = {},
      onOpenSetup = {},
      section = section,
      onBack = if (section != null) ({}) else null,
      onOpenHelp = onOpenHelp,
    )
  }
}

@Preview(name = "Menu Light", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun SettingsMenuLightPreview() {
  PreviewSettingsScreen(state = PREVIEW_SETTINGS, darkTheme = false)
}

@Preview(
  name = "Menu Dark",
  widthDp = 412,
  heightDp = 915,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun SettingsMenuDarkPreview() {
  PreviewSettingsScreen(state = PREVIEW_SETTINGS, darkTheme = true)
}

@Preview(name = "Menu Wide", widthDp = 840, heightDp = 900, showBackground = true)
@Composable
private fun SettingsMenuWideLightPreview() {
  PreviewSettingsScreen(state = PREVIEW_SETTINGS, darkTheme = false)
}

@Preview(name = "Loading", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun SettingsLoadingPreview() {
  PreviewSettingsScreen(state = SettingsUiState(loading = true))
}

@Preview(name = "Error", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun SettingsErrorPreview() {
  PreviewSettingsScreen(state = SettingsUiState(loading = false, loadFailed = true))
}

@Preview(name = "Scanning Light", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun ScanningSettingsLightPreview() {
  PreviewSettingsScreen(
    state =
      PREVIEW_SETTINGS.copy(
        scanner = ScannerSettings(cronRule = "0 */4 * * *"),
        confirmFrequency = ScanFrequency("0 */4 * * *", Res.string.settings_frequency_4_hours),
      ),
    section = SettingsSection.SCANNING,
    darkTheme = false,
  )
}

@Preview(
  name = "Scanning Dark",
  widthDp = 412,
  heightDp = 915,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun ScanningSettingsDarkPreview() {
  PreviewSettingsScreen(
    state = PREVIEW_SETTINGS,
    section = SettingsSection.SCANNING,
    darkTheme = true,
  )
}

@Preview(name = "Scanning Offline", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun ScanningSettingsOfflinePreview() {
  PreviewSettingsScreen(
    state = PREVIEW_SETTINGS.copy(desktop = false, phone = true, computers = PREVIEW_COMPUTERS),
    section = SettingsSection.SCANNING,
    offline = true,
  )
}

@Preview(name = "Computers", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun ComputersSettingsLightPreview() {
  PreviewSettingsScreen(
    state =
      PREVIEW_SETTINGS.copy(
        desktop = false,
        phone = true,
        computers = PREVIEW_COMPUTERS,
        phoneConnected = true,
      ),
    section = SettingsSection.COMPUTERS,
  )
}

@Preview(name = "Pairing Light", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun PairingSettingsLightPreview() {
  PreviewSettingsScreen(
    state = PREVIEW_SETTINGS,
    section = SettingsSection.PAIRING,
    darkTheme = false,
  )
}

@Preview(
  name = "Pairing Dark",
  widthDp = 412,
  heightDp = 915,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun PairingSettingsDarkPreview() {
  PreviewSettingsScreen(
    state = PREVIEW_SETTINGS,
    section = SettingsSection.PAIRING,
    darkTheme = true,
  )
}

@Preview(name = "Login", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun LoginSettingsLightPreview() {
  PreviewSettingsScreen(
    state =
      PREVIEW_SETTINGS.copy(
        signInCheck =
          SignInCheck.Checked(
            ready = listOf(SignInPage("linkedin.com", "https://www.linkedin.com/jobs")),
            needed = emptyList(),
          ),
        signInCopy = SignInCopy.NoExtension,
      ),
    section = SettingsSection.LOGIN,
  )
}
