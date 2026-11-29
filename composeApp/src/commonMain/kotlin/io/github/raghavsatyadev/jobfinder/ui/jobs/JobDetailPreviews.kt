package io.github.raghavsatyadev.jobfinder.ui.jobs

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.jobfinder.shared.model.JobReportResult
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost

@Preview(name = "Light", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun JobDetailLightPreview() {
  PreviewHost(darkTheme = false) {
    JobDetailContent(
      state = JobsPreviewData.detail(1L).copy(canReport = true),
      now = JobsPreviewData.NOW,
      canImproveResume = true,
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
private fun JobDetailDarkPreview() {
  PreviewHost(darkTheme = true) {
    JobDetailContent(
      state = JobsPreviewData.detail(1L).copy(canReport = true),
      now = JobsPreviewData.NOW,
      canImproveResume = true,
    )
  }
}

@Preview(name = "Excluded", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun JobDetailExcludedPreview() {
  PreviewHost(darkTheme = false) {
    JobDetailContent(state = JobsPreviewData.detail(6L), now = JobsPreviewData.NOW)
  }
}

@Preview(name = "Loading", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun JobDetailLoadingPreview() {
  PreviewHost(darkTheme = false) {
    JobDetailContent(state = JobDetailUiState(jobId = 1L), now = JobsPreviewData.NOW)
  }
}

@Preview(name = "Error", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun JobDetailErrorPreview() {
  PreviewHost(darkTheme = false) {
    JobDetailContent(
      state = JobDetailUiState(jobId = 1L, loading = false, failed = true),
      now = JobsPreviewData.NOW,
    )
  }
}

@Preview(name = "Not Found", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun JobDetailNotFoundPreview() {
  PreviewHost(darkTheme = false) {
    JobDetailContent(
      state = JobDetailUiState(jobId = 1L, loading = false, notFound = true),
      now = JobsPreviewData.NOW,
    )
  }
}

@Preview(name = "Report Note", widthDp = 412, heightDp = 640, showBackground = true)
@Composable
private fun JobReportDialogNotePreview() {
  PreviewHost(darkTheme = false) {
    ReportDialog(report = ReportUi(note = "I don't want fintech companies."), onEvent = {})
  }
}

@Preview(name = "Report Answer", widthDp = 412, heightDp = 640, showBackground = true)
@Composable
private fun JobReportDialogAnswerPreview() {
  PreviewHost(darkTheme = false) {
    ReportDialog(
      report =
        ReportUi(
          result =
            JobReportResult(
              userRight = false,
              reason =
                "Senior Android role, remote in India, Kotlin: it matches what you asked for.",
            )
        ),
      onEvent = {},
    )
  }
}
