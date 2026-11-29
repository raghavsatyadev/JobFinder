package io.github.raghavsatyadev.jobfinder.ui.insights

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.jobfinder.shared.model.InsightsState
import io.github.raghavsatyadev.jobfinder.shared.model.InsightsStatus
import io.github.raghavsatyadev.jobfinder.ui.fake.SampleData
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost

@Preview(name = "Light", widthDp = 480, showBackground = true)
@Composable
private fun InsightsSectionLightPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    Box(Modifier.padding(16.dp)) {
      InsightsSection(
        status = InsightsStatus(InsightsState.READY, SampleData.insights),
        loadFailed = false,
        onRetry = {},
      )
    }
  }
}

@Preview(
  name = "Dark",
  widthDp = 480,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun InsightsSectionDarkPreview() {
  PreviewHost(darkTheme = true, fillMaxSize = false) {
    Box(Modifier.padding(16.dp)) {
      InsightsSection(
        status = InsightsStatus(InsightsState.READY, SampleData.insights),
        loadFailed = false,
        onRetry = {},
      )
    }
  }
}
