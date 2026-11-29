package io.github.raghavsatyadev.jobfinder.ui.help

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.help_guide_add_computer
import io.github.raghavsatyadev.jobfinder.resources.help_guide_check_connection
import io.github.raghavsatyadev.jobfinder.resources.help_setup_open
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost

@Preview(name = "Phone Light", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun HelpPhoneLightPreview() {
  PreviewHost(darkTheme = false) {
    HelpContent(
      device = GuideDevice.PHONE,
      actions =
        GuideActions(
          addComputer = GuideAction(Res.string.help_guide_add_computer) {},
          checkConnection = GuideAction(Res.string.help_guide_check_connection) {},
        ),
      firstOpen = GuideId.PHONE,
      onBack = {},
    )
  }
}

@Preview(
  name = "Phone Dark",
  widthDp = 412,
  heightDp = 915,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun HelpPhoneDarkPreview() {
  PreviewHost(darkTheme = true) {
    HelpContent(
      device = GuideDevice.PHONE,
      actions =
        GuideActions(
          addComputer = GuideAction(Res.string.help_guide_add_computer) {},
          checkConnection = GuideAction(Res.string.help_guide_check_connection) {},
        ),
      firstOpen = GuideId.PHONE,
      onBack = {},
    )
  }
}

@Preview(name = "Computer", widthDp = 840, heightDp = 960, showBackground = true)
@Composable
private fun HelpComputerLightPreview() {
  PreviewHost(darkTheme = false) {
    HelpContent(
      device = GuideDevice.COMPUTER,
      actions = GuideActions(openSetup = GuideAction(Res.string.help_setup_open) {}),
      firstOpen = GuideId.COMPUTER,
    )
  }
}

@Preview(name = "Search Match", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun HelpSearchPreview() {
  PreviewHost(darkTheme = false) {
    HelpContent(
      device = GuideDevice.PHONE,
      actions = GuideActions(),
      onBack = {},
      initialQuery = "wifi",
    )
  }
}

@Preview(name = "Search Empty", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun HelpSearchEmptyPreview() {
  PreviewHost(darkTheme = false) {
    HelpContent(
      device = GuideDevice.PHONE,
      actions = GuideActions(),
      onBack = {},
      initialQuery = "zebra",
    )
  }
}
