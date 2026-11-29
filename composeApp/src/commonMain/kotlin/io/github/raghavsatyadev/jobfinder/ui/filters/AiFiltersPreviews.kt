package io.github.raghavsatyadev.jobfinder.ui.filters

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.jobfinder.shared.model.AiPrompt
import io.github.raghavsatyadev.jobfinder.shared.model.PromptId
import io.github.raghavsatyadev.jobfinder.shared.model.PromptTrial
import io.github.raghavsatyadev.jobfinder.shared.model.PromptWarning
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost

private val SAMPLE_PROMPTS =
  listOf(
    AiPrompt(
      PromptId.MATCHING,
      "Decide if the job should be excluded.",
      "Decide if the job should be excluded.",
    ),
    AiPrompt(
      PromptId.PARSE_LIST,
      "Read title and companyName only.",
      "Read externalUrl, title, companyName.",
    ),
    AiPrompt(
      PromptId.ATS_REVIEW,
      "Score keywords, then the fixes.",
      "Score keywords, then the fixes.",
    ),
  )

private val SAMPLE_PROMPTS_STATE =
  AiPromptsUiState(
    prompts = SAMPLE_PROMPTS,
    open = PromptId.MATCHING,
    drafts =
      mapOf(PromptId.MATCHING to "Keep only remote Android jobs.\nNever exclude for salary."),
    trials =
      mapOf(
        PromptId.MATCHING to
          PromptTrial(
            jobId = 1L,
            title = "Senior Android Engineer",
            company = "Northwind",
            excluded = false,
          )
      ),
  )

@Preview(name = "Light", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun AiFiltersLightPreview() {
  PreviewHost(darkTheme = false) {
    AiFiltersContent(
      state = AiFiltersPreviewData.loaded(),
      onEvent = {},
      prompts = { AiPromptsContent(SAMPLE_PROMPTS_STATE, onEvent = {}) },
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
private fun AiFiltersDarkPreview() {
  PreviewHost(darkTheme = true) {
    AiFiltersContent(
      state = AiFiltersPreviewData.loaded(),
      onEvent = {},
      prompts = { AiPromptsContent(SAMPLE_PROMPTS_STATE, onEvent = {}) },
    )
  }
}

@Preview(name = "Edited", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun AiFiltersEditedPreview() {
  PreviewHost(darkTheme = false) {
    AiFiltersContent(state = AiFiltersPreviewData.edited(), onEvent = {})
  }
}

@Preview(name = "Empty", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun AiFiltersEmptyPreview() {
  PreviewHost(darkTheme = false) {
    AiFiltersContent(state = AiFiltersPreviewData.empty(), onEvent = {})
  }
}

@Preview(name = "Loading", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun AiFiltersLoadingPreview() {
  PreviewHost(darkTheme = false) {
    AiFiltersContent(state = AiFiltersPreviewData.loading(), onEvent = {})
  }
}

@Preview(name = "Error", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun AiFiltersErrorPreview() {
  PreviewHost(darkTheme = false) {
    AiFiltersContent(state = AiFiltersPreviewData.error(), onEvent = {})
  }
}

@Preview(name = "Offline", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun AiFiltersOfflinePreview() {
  PreviewHost(darkTheme = false, offline = true) {
    AiFiltersContent(state = AiFiltersPreviewData.loaded(), onEvent = {})
  }
}

@Preview(name = "Prompts Light", widthDp = 480, showBackground = true)
@Composable
private fun AiPromptsLightPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    Box(Modifier.verticalScroll(rememberScrollState())) {
      AiPromptsContent(SAMPLE_PROMPTS_STATE, onEvent = {})
    }
  }
}

@Preview(
  name = "Prompts Dark",
  widthDp = 480,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun AiPromptsDarkPreview() {
  PreviewHost(darkTheme = true, fillMaxSize = false) {
    Box(Modifier.verticalScroll(rememberScrollState())) {
      AiPromptsContent(SAMPLE_PROMPTS_STATE, onEvent = {})
    }
  }
}

@Preview(name = "Prompts Warning", widthDp = 412, heightDp = 640, showBackground = true)
@Composable
private fun AiPromptsWarningDialogPreview() {
  PreviewHost(darkTheme = false) {
    ConfirmPromptDialog(
      confirm =
        PromptConfirm(
          PromptId.PARSE_LIST,
          listOf(PromptWarning.MissingTerms(listOf("externalUrl")), PromptWarning.DrivesParsing),
        ),
      onEvent = {},
    )
  }
}
