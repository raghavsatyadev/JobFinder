package io.github.raghavsatyadev.jobfinder.ui.ats

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.jobfinder.shared.model.AtsState
import io.github.raghavsatyadev.jobfinder.shared.model.AtsStatus
import io.github.raghavsatyadev.jobfinder.shared.model.ImprovementState
import io.github.raghavsatyadev.jobfinder.shared.model.ImprovementStatus
import io.github.raghavsatyadev.jobfinder.shared.model.ResumeEdit
import io.github.raghavsatyadev.jobfinder.shared.model.ResumeImprovement
import io.github.raghavsatyadev.jobfinder.shared.model.ResumeSection
import io.github.raghavsatyadev.jobfinder.ui.fake.SampleData
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost

private val PREVIEW_IMPROVEMENT =
  ResumeImprovement(
    jobId = 1L,
    keywords = SampleData.review.keywords,
    edits =
      listOf(
        ResumeEdit(
          id = 1,
          section = ResumeSection.SUMMARY,
          before = "Android engineer with 7 years in Kotlin, KMP and Jetpack Compose.",
          after =
            "Senior Android engineer with 7 years in Kotlin, Kotlin Multiplatform (KMP) and " +
              "Jetpack Compose.",
          reason = "Writes the job's term out in full and leads with its title.",
          gains = listOf("Kotlin Multiplatform"),
        ),
        ResumeEdit(
          id = 2,
          section = ResumeSection.SKILLS,
          before = "REST, Retrofit, Ktor, Room",
          after = "REST, GraphQL (Apollo), Retrofit, Ktor, Room",
          reason = "GraphQL is in the job; add it only if you used it.",
          gains = listOf("GraphQL"),
          newSkills = listOf("GraphQL"),
        ),
      ),
    createdAt = SampleData.NOW,
  )

@Preview(name = "ATS Light", widthDp = 480, showBackground = true)
@Composable
private fun AtsSectionLightPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    Box(Modifier.padding(16.dp)) {
      AtsSection(
        status = AtsStatus(AtsState.READY, SampleData.review),
        loadFailed = false,
        onRetry = {},
        onImprove = {},
      )
    }
  }
}

@Preview(
  name = "ATS Dark",
  widthDp = 480,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun AtsSectionDarkPreview() {
  PreviewHost(darkTheme = true, fillMaxSize = false) {
    Box(Modifier.padding(16.dp)) {
      AtsSection(
        status = AtsStatus(AtsState.READY, SampleData.review),
        loadFailed = false,
        onRetry = {},
        onImprove = {},
      )
    }
  }
}

@Preview(name = "Improve Light", widthDp = 480, heightDp = 760, showBackground = true)
@Composable
private fun ResumeImproveLightPreview() {
  PreviewHost(darkTheme = false) {
    ResumeImproveContent(
      state =
        ResumeImproveUiState(
          status = ImprovementStatus(ImprovementState.READY, PREVIEW_IMPROVEMENT),
          taken = setOf(1),
        ),
      onEvent = {},
      onCopy = {},
      onSave = {},
      onDismiss = {},
      onSavePdf = {},
    )
  }
}

@Preview(
  name = "Improve Dark",
  widthDp = 480,
  heightDp = 760,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun ResumeImproveDarkPreview() {
  PreviewHost(darkTheme = true) {
    ResumeImproveContent(
      state =
        ResumeImproveUiState(
          status = ImprovementStatus(ImprovementState.READY, PREVIEW_IMPROVEMENT),
          taken = setOf(1),
        ),
      onEvent = {},
      onCopy = {},
      onSave = {},
      onDismiss = {},
      onSavePdf = {},
    )
  }
}

@Preview(name = "Improve Queued", widthDp = 412, heightDp = 480, showBackground = true)
@Composable
private fun ResumeImproveQueuedPreview() {
  PreviewHost(darkTheme = false) {
    ResumeImproveContent(
      state = ResumeImproveUiState(status = ImprovementStatus(ImprovementState.QUEUED)),
      onEvent = {},
      onCopy = {},
      onSave = {},
      onDismiss = {},
    )
  }
}

@Preview(name = "Improve Empty", widthDp = 412, heightDp = 480, showBackground = true)
@Composable
private fun ResumeImproveEmptyPreview() {
  PreviewHost(darkTheme = false) {
    ResumeImproveContent(
      state =
        ResumeImproveUiState(
          status =
            ImprovementStatus(
              ImprovementState.READY,
              PREVIEW_IMPROVEMENT.copy(edits = emptyList()),
            )
        ),
      onEvent = {},
      onCopy = {},
      onSave = {},
      onDismiss = {},
    )
  }
}
