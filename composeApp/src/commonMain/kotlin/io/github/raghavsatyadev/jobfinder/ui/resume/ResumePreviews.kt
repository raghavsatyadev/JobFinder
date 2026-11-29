package io.github.raghavsatyadev.jobfinder.ui.resume

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.jobfinder.shared.model.LinkedInSummary
import io.github.raghavsatyadev.jobfinder.shared.model.ResumePdfStatus
import io.github.raghavsatyadev.jobfinder.shared.model.ScannerSettings
import io.github.raghavsatyadev.jobfinder.ui.fake.SampleData
import io.github.raghavsatyadev.jobfinder.ui.settings.ResumeContent
import io.github.raghavsatyadev.jobfinder.ui.settings.ResumeUiState
import io.github.raghavsatyadev.jobfinder.ui.settings.SettingsContent
import io.github.raghavsatyadev.jobfinder.ui.settings.SettingsSection
import io.github.raghavsatyadev.jobfinder.ui.settings.SettingsUiState
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost

private val PREVIEW_PDF_STATUS =
  ResumePdfStatus(
    linkedIn =
      LinkedInSummary(
        importedAt = SampleData.NOW - 7_200_000L,
        name = "Sam Sample",
        positions = 4,
        skills = 18,
        projects = 3,
        education = 1,
      ),
    hasResume = true,
  )

@Composable
private fun ResumeSectionPreview(
  resumeState: ResumeUiState,
  pdfState: ResumePdfUiState,
  darkTheme: Boolean = false,
  offline: Boolean = false,
) {
  PreviewHost(darkTheme = darkTheme, offline = offline) {
    SettingsContent(
      state = SettingsUiState(loading = false, scanner = ScannerSettings(), desktop = true),
      onEvent = {},
      snackbar = remember { SnackbarHostState() },
      resume = {
        Column {
          ResumeContent(resumeState, SampleData.NOW, onEvent = {})
          ResumePdfContent(pdfState, SampleData.NOW, onEvent = {})
        }
      },
      section = SettingsSection.RESUME,
      onBack = {},
    )
  }
}

@Preview(name = "Light", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun ResumeAndPdfLightPreview() {
  ResumeSectionPreview(
    resumeState = ResumeUiState(resume = SampleData.resume, loading = false),
    pdfState = ResumePdfUiState(status = PREVIEW_PDF_STATUS, busy = null),
    darkTheme = false,
  )
}

@Preview(
  name = "Dark",
  widthDp = 412,
  heightDp = 915,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun ResumeAndPdfDarkPreview() {
  ResumeSectionPreview(
    resumeState = ResumeUiState(resume = SampleData.resume, loading = false),
    pdfState = ResumePdfUiState(status = PREVIEW_PDF_STATUS, busy = null),
    darkTheme = true,
  )
}

@Preview(name = "Empty", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun ResumeEmptyLightPreview() {
  ResumeSectionPreview(
    resumeState = ResumeUiState(loading = false, error = "Upload a PDF, DOCX or text file."),
    pdfState = ResumePdfUiState(status = ResumePdfStatus(), busy = null, showSteps = true),
  )
}

@Preview(name = "Offline", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun ResumeOfflinePreview() {
  ResumeSectionPreview(
    resumeState = ResumeUiState(resume = SampleData.resume, loading = false),
    pdfState = ResumePdfUiState(status = PREVIEW_PDF_STATUS, busy = null),
    offline = true,
  )
}

@Preview(name = "Making PDF", widthDp = 480, showBackground = true)
@Composable
private fun ResumePdfMakingPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    ResumePdfContent(
      state = ResumePdfUiState(status = PREVIEW_PDF_STATUS, busy = PdfBusy.MAKING),
      now = SampleData.NOW,
      onEvent = {},
    )
  }
}
