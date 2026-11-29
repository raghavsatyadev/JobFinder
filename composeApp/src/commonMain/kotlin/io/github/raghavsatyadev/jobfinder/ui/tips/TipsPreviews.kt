package io.github.raghavsatyadev.jobfinder.ui.tips

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.jobfinder.shared.model.Leverage
import io.github.raghavsatyadev.jobfinder.shared.model.NegotiationTips
import io.github.raghavsatyadev.jobfinder.shared.model.TipsState
import io.github.raghavsatyadev.jobfinder.shared.model.TipsStatus
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost

private val SAMPLE_TIPS =
  TipsStatus(
    TipsState.READY,
    NegotiationTips(
      Leverage.MEDIUM,
      "A strong Kotlin and Compose match, but the role is in London and you are not.",
      listOf(
        "Research London pay for senior Android roles before the first call.",
        "Settle the location question first: remote from India or a relocation package.",
        "Stress your Kotlin and Jetpack Compose depth: they are the role's core skills.",
      ),
      createdAt = 0,
    ),
  )

@Preview(name = "Light", widthDp = 480, showBackground = true)
@Composable
private fun TipsSectionLightPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
      TipsSection(status = SAMPLE_TIPS, loadFailed = false, onWrite = {})
      TipsSection(status = TipsStatus(TipsState.NONE), loadFailed = false, onWrite = {})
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
private fun TipsSectionDarkPreview() {
  PreviewHost(darkTheme = true, fillMaxSize = false) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
      TipsSection(status = SAMPLE_TIPS, loadFailed = false, onWrite = {})
      TipsSection(status = TipsStatus(TipsState.NONE), loadFailed = false, onWrite = {})
    }
  }
}
