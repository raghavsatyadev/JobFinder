package io.github.raghavsatyadev.jobfinder.ui.ghost

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.jobfinder.shared.model.CareersCheck
import io.github.raghavsatyadev.jobfinder.shared.model.CareersHost
import io.github.raghavsatyadev.jobfinder.shared.model.CareersResult
import io.github.raghavsatyadev.jobfinder.shared.model.GhostCheck
import io.github.raghavsatyadev.jobfinder.shared.model.GhostSignal
import io.github.raghavsatyadev.jobfinder.shared.model.GhostStatus
import io.github.raghavsatyadev.jobfinder.shared.model.InsightsState
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost

private const val NOW = 1_760_000_000_000L
private const val DAY = 86_400_000L

@Composable
private fun SampleGhostSections() {
  Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
    GhostSection(
      status =
        GhostStatus(
          InsightsState.READY,
          GhostCheck(
            listOf(
              GhostSignal.Reposted(3, NOW - 52 * DAY),
              GhostSignal.OldPosting(52),
              GhostSignal.NoSalary,
              GhostSignal.NotOnCareersSite,
            ),
            CareersCheck(
              CareersResult.NOT_FOUND,
              CareersHost.GREENHOUSE,
              "https://job-boards.greenhouse.io/acme",
              openJobs = 42,
              checkedAt = NOW,
            ),
          ),
        ),
      loadFailed = false,
      now = NOW,
      onRetry = {},
    )
    GhostSection(
      status =
        GhostStatus(
          InsightsState.READY,
          GhostCheck(
            emptyList(),
            CareersCheck(
              CareersResult.FOUND,
              CareersHost.LEVER,
              "https://jobs.lever.co/northwind",
              "https://jobs.lever.co/northwind/1",
              matchedTitle = "Senior Android Engineer (Kotlin)",
              openJobs = 12,
              checkedAt = NOW,
            ),
          ),
        ),
      loadFailed = false,
      now = NOW,
      onRetry = {},
    )
  }
}

@Preview(name = "Light", widthDp = 480, showBackground = true)
@Composable
private fun GhostSectionLightPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) { SampleGhostSections() }
}

@Preview(
  name = "Dark",
  widthDp = 480,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun GhostSectionDarkPreview() {
  PreviewHost(darkTheme = true, fillMaxSize = false) { SampleGhostSections() }
}
