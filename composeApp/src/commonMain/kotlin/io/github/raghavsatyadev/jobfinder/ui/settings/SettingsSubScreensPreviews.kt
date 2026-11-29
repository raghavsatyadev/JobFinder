package io.github.raghavsatyadev.jobfinder.ui.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.jobfinder.shared.model.DetailLayout
import io.github.raghavsatyadev.jobfinder.shared.model.DetailSection
import io.github.raghavsatyadev.jobfinder.shared.model.FormAnswer
import io.github.raghavsatyadev.jobfinder.shared.model.ScannerSettings
import io.github.raghavsatyadev.jobfinder.ui.fake.SampleData
import io.github.raghavsatyadev.jobfinder.ui.platform.AgentClient
import io.github.raghavsatyadev.jobfinder.ui.platform.AgentEndpoint
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost

private val PREVIEW_LAYOUT =
  DetailLayout(
    order =
      listOf(
        DetailSection.DESCRIPTION,
        DetailSection.ATS,
        DetailSection.LABELS,
        DetailSection.COMPANY,
        DetailSection.GHOST,
        DetailSection.TIPS,
        DetailSection.NOTES,
      ),
    hidden = setOf(DetailSection.GHOST, DetailSection.TIPS),
  )

private val PREVIEW_ANSWERS =
  listOf(
    FormAnswer(
      id = 1,
      jobId = 7L,
      site = "boards.greenhouse.io",
      url = "https://boards.greenhouse.io/acme/jobs/123",
      label = "First Name",
      inputType = "text",
      questionKey = "first_name",
      value = "Raghav",
      createdAt = SampleData.NOW,
      updatedAt = SampleData.NOW,
      jobTitle = "Senior Android Engineer",
      companyName = "Acme Robotics",
    ),
    FormAnswer(
      id = 2,
      jobId = null,
      site = "naukri.com",
      url = "https://naukri.com/job/456",
      label = "Notice period (days)",
      inputType = "text",
      questionKey = "notice_period",
      value = "60 days, negotiable",
      createdAt = SampleData.NOW,
      updatedAt = SampleData.NOW,
    ),
  )

@Composable
private fun PreviewSectionPage(
  section: SettingsSection,
  darkTheme: Boolean,
  content: @Composable () -> Unit,
) {
  PreviewHost(darkTheme = darkTheme) {
    SettingsContent(
      state = SettingsUiState(loading = false, scanner = ScannerSettings(), desktop = true),
      onEvent = {},
      snackbar = remember { SnackbarHostState() },
      layout = if (section == SettingsSection.LAYOUT) content else null,
      backup = if (section == SettingsSection.BACKUP) content else null,
      answers = if (section == SettingsSection.FORM_ANSWERS) content else null,
      agents = if (section == SettingsSection.AGENTS) content else null,
      section = section,
      onBack = {},
    )
  }
}

@Preview(name = "Detail Layout Light", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun DetailLayoutLightPreview() {
  PreviewSectionPage(SettingsSection.LAYOUT, darkTheme = false) {
    DetailLayoutContent(DetailLayoutUiState(layout = PREVIEW_LAYOUT), onEvent = {})
  }
}

@Preview(
  name = "Detail Layout Dark",
  widthDp = 412,
  heightDp = 915,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun DetailLayoutDarkPreview() {
  PreviewSectionPage(SettingsSection.LAYOUT, darkTheme = true) {
    DetailLayoutContent(DetailLayoutUiState(layout = PREVIEW_LAYOUT), onEvent = {})
  }
}

@Preview(name = "Backup Light", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun BackupLightPreview() {
  PreviewSectionPage(SettingsSection.BACKUP, darkTheme = false) {
    BackupContent(
      BackupUiState(desktop = true, result = BackupResult.Saved, keysNote = KeysNote.Saved(3)),
      onEvent = {},
    )
  }
}

@Preview(
  name = "Backup Dark",
  widthDp = 412,
  heightDp = 915,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun BackupDarkPreview() {
  PreviewSectionPage(SettingsSection.BACKUP, darkTheme = true) {
    BackupContent(
      BackupUiState(desktop = true, result = BackupResult.Saved, keysNote = KeysNote.Saved(3)),
      onEvent = {},
    )
  }
}

@Preview(name = "Backup Password", widthDp = 412, heightDp = 640, showBackground = true)
@Composable
private fun BackupExportPasswordPreview() {
  PreviewHost(darkTheme = false) {
    BackupContent(
      BackupUiState(
        desktop = true,
        exportLock = ExportLock(PendingExport.Everything, "Summer jobs 2026", "Summer jobs"),
      ),
      onEvent = {},
    )
  }
}

@Preview(name = "Form Answers Light", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun FormAnswersLightPreview() {
  PreviewSectionPage(SettingsSection.FORM_ANSWERS, darkTheme = false) {
    FormAnswersContent(FormAnswersUiState(answers = PREVIEW_ANSWERS), onEvent = {})
  }
}

@Preview(
  name = "Form Answers Dark",
  widthDp = 412,
  heightDp = 915,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun FormAnswersDarkPreview() {
  PreviewSectionPage(SettingsSection.FORM_ANSWERS, darkTheme = true) {
    FormAnswersContent(FormAnswersUiState(answers = PREVIEW_ANSWERS), onEvent = {})
  }
}

@Preview(name = "Form Answers Empty", widthDp = 412, heightDp = 640, showBackground = true)
@Composable
private fun FormAnswersEmptyPreview() {
  PreviewSectionPage(SettingsSection.FORM_ANSWERS, darkTheme = false) {
    FormAnswersContent(FormAnswersUiState(answers = emptyList()), onEvent = {})
  }
}

@Preview(name = "Form Answers Edit", widthDp = 412, heightDp = 640, showBackground = true)
@Composable
private fun FormAnswersEditDialogPreview() {
  PreviewHost(darkTheme = false) {
    FormAnswersContent(
      FormAnswersUiState(
        answers = PREVIEW_ANSWERS,
        editing = PREVIEW_ANSWERS[1],
        draft = "60 days, can be bought out",
      ),
      onEvent = {},
    )
  }
}

@Preview(name = "Agent Access Light", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun AgentAccessLightPreview() {
  PreviewSectionPage(SettingsSection.AGENTS, darkTheme = false) {
    AgentAccessContent(
      endpoint = AgentEndpoint("http://127.0.0.1:47822/mcp"),
      notice = AgentNotice.COPIED to AgentClient.CLAUDE_CODE,
      onCopy = {},
      onRotate = {},
    )
  }
}

@Preview(
  name = "Agent Access Dark",
  widthDp = 412,
  heightDp = 915,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun AgentAccessDarkPreview() {
  PreviewSectionPage(SettingsSection.AGENTS, darkTheme = true) {
    AgentAccessContent(
      endpoint = AgentEndpoint("http://127.0.0.1:47822/mcp"),
      notice = AgentNotice.COPIED to AgentClient.CLAUDE_CODE,
      onCopy = {},
      onRotate = {},
    )
  }
}

@Preview(name = "Agent Port In Use", widthDp = 480, showBackground = true)
@Composable
private fun AgentAccessPortInUsePreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    Box(Modifier.padding(16.dp)) {
      AgentAccessContent(
        endpoint = AgentEndpoint(null, portInUse = true),
        notice = null,
        onCopy = {},
        onRotate = {},
      )
    }
  }
}
