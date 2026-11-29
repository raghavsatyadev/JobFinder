package io.github.raghavsatyadev.jobfinder.ui.sample

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost

@Preview(name = "Banner Light", widthDp = 412, showBackground = true)
@Composable
private fun SampleModeBannerLightPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) { SampleModeBanner(onExit = {}) }
}

@Preview(
  name = "Banner Dark",
  widthDp = 412,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun SampleModeBannerDarkPreview() {
  PreviewHost(darkTheme = true, fillMaxSize = false) { SampleModeBanner(onExit = {}) }
}

@Preview(name = "Entry Light", widthDp = 412, showBackground = true)
@Composable
private fun SampleModeEntryLightPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    Box(Modifier.padding(16.dp)) { SampleModeEntry(onStart = {}) }
  }
}
