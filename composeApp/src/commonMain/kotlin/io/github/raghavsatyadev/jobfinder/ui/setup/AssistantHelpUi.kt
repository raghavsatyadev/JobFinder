package io.github.raghavsatyadev.jobfinder.ui.setup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.raghavsatyadev.appkit.energy.EnergyButton
import io.github.raghavsatyadev.appkit.energy.EnergyGhostButton
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.appkit.energy.EnergySecondaryButton
import io.github.raghavsatyadev.appkit.energy.EnergyTextField
import io.github.raghavsatyadev.appkit.energy.GlassPanel
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ic_content_copy_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_open_in_new_filled
import io.github.raghavsatyadev.jobfinder.resources.setup_helper_apply
import io.github.raghavsatyadev.jobfinder.resources.setup_helper_applying
import io.github.raghavsatyadev.jobfinder.resources.setup_helper_boards_answer
import io.github.raghavsatyadev.jobfinder.resources.setup_helper_boards_text
import io.github.raghavsatyadev.jobfinder.resources.setup_helper_boards_title
import io.github.raghavsatyadev.jobfinder.resources.setup_helper_copied
import io.github.raghavsatyadev.jobfinder.resources.setup_helper_copy
import io.github.raghavsatyadev.jobfinder.resources.setup_helper_failed
import io.github.raghavsatyadev.jobfinder.resources.setup_helper_filters_answer
import io.github.raghavsatyadev.jobfinder.resources.setup_helper_filters_saved
import io.github.raghavsatyadev.jobfinder.resources.setup_helper_filters_text
import io.github.raghavsatyadev.jobfinder.resources.setup_helper_filters_title
import io.github.raghavsatyadev.jobfinder.resources.setup_helper_nothing
import io.github.raghavsatyadev.jobfinder.resources.setup_helper_open
import io.github.raghavsatyadev.jobfinder.resources.setup_helper_resume_text
import io.github.raghavsatyadev.jobfinder.resources.setup_helper_resume_title
import io.github.raghavsatyadev.jobfinder.resources.setup_helper_searches_added
import io.github.raghavsatyadev.jobfinder.resources.setup_helper_searches_failed
import io.github.raghavsatyadev.jobfinder.ui.platform.SetupPage
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.viewmodel.koinViewModel

/** The AI-assistant cards for a setup page: job boards on Searches; filters and resume on AI. */
@Composable
fun AssistantHelpFor(page: SetupPage, viewModel: AssistantHelpViewModel = koinViewModel()) {
  val tasks = page.assistantTasks
  if (tasks.isEmpty()) return
  val state by viewModel.state.collectAsStateWithLifecycle()
  tasks.forEach { task ->
    AssistantHelpCard(task, state, viewModel::answerChanged, viewModel::apply)
  }
}

/** The tasks an assistant can help with on [this] page. */
val SetupPage.assistantTasks: List<AssistantTask>
  get() =
    when (this) {
      SetupPage.AI -> listOf(AssistantTask.FILTERS, AssistantTask.RESUME)
      SetupPage.SEARCHES -> listOf(AssistantTask.JOB_BOARDS)
      SetupPage.PHONE -> emptyList()
    }

/**
 * One way an outside assistant can help: copy the request, open Claude, Gemini or ChatGPT, attach
 * the resume there, and paste the answer back here (job boards and filters).
 */
@Composable
fun AssistantHelpCard(
  task: AssistantTask,
  state: AssistantHelpState,
  onAnswer: (AssistantTask, String) -> Unit,
  onApply: (AssistantTask) -> Unit,
  modifier: Modifier = Modifier,
) {
  @Suppress("DEPRECATION") val clipboard = LocalClipboardManager.current
  val uriHandler = LocalUriHandler.current
  var copied by remember(task) { mutableStateOf(false) }
  val request = state.requests[task].orEmpty()
  GlassPanel(
    hue = EnergyHue.Violet,
    shape = MaterialTheme.shapes.large,
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(
        stringResource(task.title),
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.semantics { heading() },
      )
      Text(
        stringResource(task.text),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        EnergyButton(
          onClick = {
            clipboard.setText(AnnotatedString(request))
            copied = true
          },
          enabled = request.isNotEmpty(),
          hue = EnergyHue.Violet,
        ) {
          Icon(
            vectorResource(Res.drawable.ic_content_copy_filled),
            null,
            Modifier.padding(end = 8.dp).size(18.dp),
          )
          Text(
            stringResource(
              if (copied) Res.string.setup_helper_copied else Res.string.setup_helper_copy
            )
          )
        }
        Assistant.entries.forEach { assistant ->
          EnergyGhostButton(
            onClick = { uriHandler.openUri(assistant.url) },
            hue = EnergyHue.Violet,
          ) {
            Icon(
              vectorResource(Res.drawable.ic_open_in_new_filled),
              null,
              Modifier.padding(end = 8.dp).size(18.dp),
            )
            Text(stringResource(Res.string.setup_helper_open, assistant.label))
          }
        }
      }
      task.answerLabel?.let { label ->
        val applying = state.applying == task
        EnergyTextField(
          value = state.answers[task].orEmpty(),
          onValueChange = { onAnswer(task, it) },
          label = stringResource(label),
          singleLine = false,
          minLines = 4,
          maxLines = 8,
          hue = EnergyHue.Violet,
          modifier = Modifier.fillMaxWidth(),
        )
        EnergySecondaryButton(
          onClick = { onApply(task) },
          enabled = !applying && !state.answers[task].isNullOrBlank(),
          hue = EnergyHue.Violet,
        ) {
          Text(
            stringResource(
              if (applying) Res.string.setup_helper_applying else Res.string.setup_helper_apply
            )
          )
        }
      }
      state.results[task]?.let { ResultText(it) }
    }
  }
}

@Preview(name = "Assistant Help Light", widthDp = 480, showBackground = true)
@Composable
private fun AssistantHelpCardLightPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    Box(Modifier.padding(16.dp)) {
      AssistantHelpCard(AssistantTask.JOB_BOARDS, SetupPreviewData.helpers, { _, _ -> }, {})
    }
  }
}

@Preview(
  name = "Assistant Help Dark",
  widthDp = 480,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun AssistantHelpCardDarkPreview() {
  PreviewHost(darkTheme = true, fillMaxSize = false) {
    Box(Modifier.padding(16.dp)) {
      AssistantHelpCard(AssistantTask.JOB_BOARDS, SetupPreviewData.helpers, { _, _ -> }, {})
    }
  }
}

@Composable
private fun ResultText(result: AssistantResult) {
  val failed =
    result is AssistantResult.Failed ||
      result is AssistantResult.NothingFound ||
      (result is AssistantResult.SearchesAdded && result.failed > 0)
  Text(
    when (result) {
      is AssistantResult.SearchesAdded ->
        if (result.failed == 0) {
          pluralStringResource(Res.plurals.setup_helper_searches_added, result.added, result.added)
        } else {
          stringResource(Res.string.setup_helper_searches_failed, result.added, result.failed)
        }
      is AssistantResult.FiltersSaved ->
        stringResource(Res.string.setup_helper_filters_saved, result.companies)
      AssistantResult.NothingFound -> stringResource(Res.string.setup_helper_nothing)
      AssistantResult.Failed -> stringResource(Res.string.setup_helper_failed)
    },
    style = MaterialTheme.typography.bodyMedium,
    color = if (failed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
  )
}

private val AssistantTask.title: StringResource
  get() =
    when (this) {
      AssistantTask.JOB_BOARDS -> Res.string.setup_helper_boards_title
      AssistantTask.FILTERS -> Res.string.setup_helper_filters_title
      AssistantTask.RESUME -> Res.string.setup_helper_resume_title
    }

private val AssistantTask.text: StringResource
  get() =
    when (this) {
      AssistantTask.JOB_BOARDS -> Res.string.setup_helper_boards_text
      AssistantTask.FILTERS -> Res.string.setup_helper_filters_text
      AssistantTask.RESUME -> Res.string.setup_helper_resume_text
    }

/** The label of the paste field; `null` when the answer is not pasted back here. */
private val AssistantTask.answerLabel: StringResource?
  get() =
    when (this) {
      AssistantTask.JOB_BOARDS -> Res.string.setup_helper_boards_answer
      AssistantTask.FILTERS -> Res.string.setup_helper_filters_answer
      AssistantTask.RESUME -> null
    }
