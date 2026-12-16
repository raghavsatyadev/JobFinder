@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.jobfinder.ui.filters

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.common_cancel
import io.github.raghavsatyadev.jobfinder.resources.common_retry
import io.github.raghavsatyadev.jobfinder.resources.ic_warning_amber_filled
import io.github.raghavsatyadev.jobfinder.resources.offline_later
import io.github.raghavsatyadev.jobfinder.resources.offline_saved_later
import io.github.raghavsatyadev.jobfinder.resources.prompt_warn_again_text
import io.github.raghavsatyadev.jobfinder.resources.prompt_warn_again_title
import io.github.raghavsatyadev.jobfinder.resources.prompt_warn_continue
import io.github.raghavsatyadev.jobfinder.resources.prompt_warn_save
import io.github.raghavsatyadev.jobfinder.resources.prompt_warn_strong_title
import io.github.raghavsatyadev.jobfinder.resources.prompt_warn_title
import io.github.raghavsatyadev.jobfinder.resources.prompts_intro
import io.github.raghavsatyadev.jobfinder.resources.prompts_load_failed
import io.github.raghavsatyadev.jobfinder.shared.model.PromptId
import io.github.raghavsatyadev.jobfinder.shared.model.PromptWarning
import io.github.raghavsatyadev.jobfinder.ui.components.LocalComputerOffline
import io.github.raghavsatyadev.jobfinder.ui.components.OfflineNote
import io.github.raghavsatyadev.jobfinder.ui.components.WavyProgress
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.viewmodel.koinViewModel

/** The AI instructions part of the AI filters tab, from its ViewModel. */
@Composable
fun AiPromptsSection() {
  val viewModel = koinViewModel<AiPromptsViewModel>()
  val state by viewModel.state.collectAsStateWithLifecycle()
  AiPromptsContent(state, viewModel::onEvent)
}

@Composable
fun AiPromptsContent(state: AiPromptsUiState, onEvent: (AiPromptsEvent) -> Unit) {
  val offline = LocalComputerOffline.current
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    if (offline) OfflineNote(text = stringResource(Res.string.offline_saved_later))
    Text(
      stringResource(Res.string.prompts_intro),
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(vertical = 4.dp),
    )
    val prompts = state.prompts
    when {
      prompts == null && state.loadFailed ->
        Row(
          Modifier.padding(vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            stringResource(
              if (offline) Res.string.offline_later else Res.string.prompts_load_failed
            ),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
          )
          if (!offline) {
            TextButton(
              onClick = { onEvent(AiPromptsEvent.Retry) },
              shapes = ButtonDefaults.shapes(),
            ) {
              Text(stringResource(Res.string.common_retry))
            }
          }
        }
      prompts == null -> WavyProgress(modifier = Modifier.padding(vertical = 8.dp))
      else ->
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
          prompts.forEachIndexed { index, prompt ->
            PromptItem(prompt, index, prompts.size, state, onEvent)
          }
        }
    }
  }
  state.confirm?.let { ConfirmPromptDialog(it, onEvent) }
}

@Preview(name = "Prompts Light", widthDp = 480, showBackground = true)
@Composable
private fun AiPromptsLightPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    Box(Modifier.verticalScroll(rememberScrollState())) {
      AiPromptsContent(AiFiltersPreviewData.promptsState(), onEvent = {})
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
      AiPromptsContent(AiFiltersPreviewData.promptsState(), onEvent = {})
    }
  }
}

/** First what may break; for a strong warning, a second "Are you sure?". */
@Composable
internal fun ConfirmPromptDialog(confirm: PromptConfirm, onEvent: (AiPromptsEvent) -> Unit) {
  val error = MaterialTheme.colorScheme.error
  AlertDialog(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).widthIn(max = 520.dp),
    properties = DialogProperties(usePlatformDefaultWidth = false),
    onDismissRequest = { onEvent(AiPromptsEvent.CancelSave) },
    icon = {
      Icon(vectorResource(Res.drawable.ic_warning_amber_filled), contentDescription = null)
    },
    title = {
      Text(
        stringResource(
          when {
            confirm.again -> Res.string.prompt_warn_again_title
            confirm.strong -> Res.string.prompt_warn_strong_title
            else -> Res.string.prompt_warn_title
          }
        )
      )
    },
    text = {
      if (confirm.again) {
        Text(stringResource(Res.string.prompt_warn_again_text))
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          confirm.warnings.forEach { Text("• " + warningText(it)) }
        }
      }
    },
    confirmButton = {
      TextButton(
        onClick = { onEvent(AiPromptsEvent.ConfirmSave) },
        shapes = ButtonDefaults.shapes(),
        colors =
          if (confirm.strong) ButtonDefaults.textButtonColors(contentColor = error)
          else ButtonDefaults.textButtonColors(),
      ) {
        Text(
          stringResource(
            if (confirm.strong && !confirm.again) Res.string.prompt_warn_continue
            else Res.string.prompt_warn_save
          )
        )
      }
    },
    dismissButton = {
      TextButton(
        onClick = { onEvent(AiPromptsEvent.CancelSave) },
        shapes = ButtonDefaults.shapes(),
      ) {
        Text(stringResource(Res.string.common_cancel))
      }
    },
  )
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
