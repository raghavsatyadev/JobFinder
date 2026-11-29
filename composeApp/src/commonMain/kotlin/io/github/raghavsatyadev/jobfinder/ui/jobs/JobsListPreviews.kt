package io.github.raghavsatyadev.jobfinder.ui.jobs

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.jobfinder.shared.model.JobFilter
import io.github.raghavsatyadev.jobfinder.shared.model.ScanState
import io.github.raghavsatyadev.jobfinder.shared.model.WorkMode
import io.github.raghavsatyadev.jobfinder.ui.fake.SampleData
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost

@Preview(name = "Light", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun JobsListLightPreview() {
  PreviewHost(darkTheme = false) {
    JobsListContent(
      state = JobsPreviewData.list(),
      selectedJobId = null,
      now = JobsPreviewData.NOW,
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
private fun JobsListDarkPreview() {
  PreviewHost(darkTheme = true) {
    JobsListContent(
      state = JobsPreviewData.list(),
      selectedJobId = null,
      now = JobsPreviewData.NOW,
    )
  }
}

@Preview(name = "Two-Pane Wide", widthDp = 1120, heightDp = 760, showBackground = true)
@Composable
private fun JobsListWideLightPreview() {
  PreviewHost(darkTheme = false) {
    Row(Modifier.fillMaxSize()) {
      Box(Modifier.weight(0.45f).fillMaxHeight()) {
        JobsListContent(
          state = JobsPreviewData.list(),
          selectedJobId = 1L,
          now = JobsPreviewData.NOW,
          canPull = false,
        )
      }
      VerticalDivider()
      Box(Modifier.weight(0.55f).fillMaxHeight()) {
        JobDetailContent(state = JobsPreviewData.detail(1L), now = JobsPreviewData.NOW)
      }
    }
  }
}

@Preview(name = "Scanning", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun JobsListScanningPreview() {
  val scan = ScanState(scanning = true, startedAt = SampleData.NOW, linksTotal = 3, linksDone = 1)
  PreviewHost(darkTheme = false) {
    JobsListContent(
      state = JobsPreviewData.list(scan = scan),
      selectedJobId = null,
      now = JobsPreviewData.NOW,
    )
  }
}

@Preview(name = "Empty", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun JobsListEmptyPreview() {
  PreviewHost(darkTheme = false) {
    JobsListContent(
      state = JobsPreviewData.empty(),
      selectedJobId = null,
      now = JobsPreviewData.NOW,
    )
  }
}

@Preview(name = "Empty Filtered", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun JobsListEmptyFilteredPreview() {
  PreviewHost(darkTheme = false) {
    JobsListContent(
      state = JobsPreviewData.empty().copy(filter = JobFilter(workModes = listOf(WorkMode.REMOTE))),
      selectedJobId = null,
      now = JobsPreviewData.NOW,
    )
  }
}

@Preview(name = "Loading", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun JobsListLoadingPreview() {
  PreviewHost(darkTheme = false) {
    JobsListContent(
      state = JobsPreviewData.loading(),
      selectedJobId = null,
      now = JobsPreviewData.NOW,
    )
  }
}

@Preview(name = "Error", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun JobsListErrorPreview() {
  PreviewHost(darkTheme = false) {
    JobsListContent(
      state = JobsPreviewData.error(),
      selectedJobId = null,
      now = JobsPreviewData.NOW,
    )
  }
}

@Preview(name = "Placeholder Light", widthDp = 480, heightDp = 640, showBackground = true)
@Composable
private fun JobDetailPlaceholderLightPreview() {
  PreviewHost(darkTheme = false) { JobDetailPlaceholder() }
}

@Preview(
  name = "Placeholder Dark",
  widthDp = 480,
  heightDp = 640,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun JobDetailPlaceholderDarkPreview() {
  PreviewHost(darkTheme = true) { JobDetailPlaceholder() }
}

@Preview(name = "Filter Sheet Light", widthDp = 412, showBackground = true)
@Composable
private fun JobFilterSheetLightPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    JobFilterSheetContent(
      filter = JobFilter(siteIds = listOf(1), workModes = listOf(WorkMode.REMOTE, WorkMode.HYBRID)),
      sites = SampleData.sites,
      links = SampleData.links,
      onApply = {},
      modifier = Modifier.padding(top = 24.dp),
    )
  }
}

@Preview(
  name = "Filter Sheet Dark",
  widthDp = 412,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun JobFilterSheetDarkPreview() {
  PreviewHost(darkTheme = true, fillMaxSize = false) {
    JobFilterSheetContent(
      filter = JobFilter(siteIds = listOf(1), workModes = listOf(WorkMode.REMOTE, WorkMode.HYBRID)),
      sites = SampleData.sites,
      links = SampleData.links,
      onApply = {},
      modifier = Modifier.padding(top = 24.dp),
    )
  }
}
