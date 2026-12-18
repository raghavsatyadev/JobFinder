@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.jobfinder.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.raghavsatyadev.appkit.components.IconTooltip
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.common_cancel
import io.github.raghavsatyadev.jobfinder.resources.common_delete
import io.github.raghavsatyadev.jobfinder.resources.common_retry
import io.github.raghavsatyadev.jobfinder.resources.common_save
import io.github.raghavsatyadev.jobfinder.resources.form_answers_answer
import io.github.raghavsatyadev.jobfinder.resources.form_answers_change_failed
import io.github.raghavsatyadev.jobfinder.resources.form_answers_count
import io.github.raghavsatyadev.jobfinder.resources.form_answers_delete
import io.github.raghavsatyadev.jobfinder.resources.form_answers_delete_all
import io.github.raghavsatyadev.jobfinder.resources.form_answers_delete_all_text
import io.github.raghavsatyadev.jobfinder.resources.form_answers_delete_all_title
import io.github.raghavsatyadev.jobfinder.resources.form_answers_delete_text
import io.github.raghavsatyadev.jobfinder.resources.form_answers_delete_title
import io.github.raghavsatyadev.jobfinder.resources.form_answers_edit
import io.github.raghavsatyadev.jobfinder.resources.form_answers_empty
import io.github.raghavsatyadev.jobfinder.resources.form_answers_intro
import io.github.raghavsatyadev.jobfinder.resources.form_answers_job
import io.github.raghavsatyadev.jobfinder.resources.form_answers_load_failed
import io.github.raghavsatyadev.jobfinder.resources.form_answers_more
import io.github.raghavsatyadev.jobfinder.resources.form_answers_none_found
import io.github.raghavsatyadev.jobfinder.resources.form_answers_refresh
import io.github.raghavsatyadev.jobfinder.resources.form_answers_search
import io.github.raghavsatyadev.jobfinder.resources.ic_close_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_delete_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_edit_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_refresh_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_search_filled
import io.github.raghavsatyadev.jobfinder.shared.model.FormAnswer
import io.github.raghavsatyadev.jobfinder.ui.components.ConfirmDialog
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun FormAnswersSettings() {
  val viewModel = koinViewModel<FormAnswersViewModel>()
  val state by viewModel.state.collectAsStateWithLifecycle()
  // Loads each time the section opens, so answers saved since show up.
  LaunchedEffect(viewModel) { viewModel.onEvent(FormAnswersEvent.Load) }
  FormAnswersContent(state, viewModel::onEvent)
}

@Composable
fun FormAnswersContent(state: FormAnswersUiState, onEvent: (FormAnswersEvent) -> Unit) {
  Column(Modifier.padding(vertical = 8.dp)) {
    Note(stringResource(Res.string.form_answers_intro))
    val answers = state.answers
    when {
      answers == null && state.loadFailed ->
        Row(
          Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Note(stringResource(Res.string.form_answers_load_failed), Modifier.weight(1f))
          TextButton(
            onClick = { onEvent(FormAnswersEvent.Load) },
            shapes = ButtonDefaults.shapes(),
          ) {
            Text(stringResource(Res.string.common_retry))
          }
        }
      answers == null -> Unit
      answers.isEmpty() -> Note(stringResource(Res.string.form_answers_empty))
      else -> AnswerList(state, answers, onEvent)
    }
    if (state.changeFailed) {
      Text(
        stringResource(Res.string.form_answers_change_failed),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.error,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
      )
    }
  }
  state.editing?.let { EditDialog(it, state.draft, onEvent) }
  state.confirmDelete?.let { answer ->
    ConfirmDialog(
      icon = vectorResource(Res.drawable.ic_delete_filled),
      title = stringResource(Res.string.form_answers_delete_title),
      text =
        stringResource(Res.string.form_answers_delete_text, answer.value.take(80), answer.question),
      confirmLabel = stringResource(Res.string.common_delete),
      onConfirm = { onEvent(FormAnswersEvent.ConfirmDelete) },
      onDismiss = { onEvent(FormAnswersEvent.CancelDelete) },
    )
  }
  if (state.confirmDeleteAll) {
    ConfirmDialog(
      icon = vectorResource(Res.drawable.ic_delete_filled),
      title = stringResource(Res.string.form_answers_delete_all_title, state.answers?.size ?: 0),
      text = stringResource(Res.string.form_answers_delete_all_text),
      confirmLabel = stringResource(Res.string.form_answers_delete_all),
      onConfirm = { onEvent(FormAnswersEvent.ConfirmDeleteAll) },
      onDismiss = { onEvent(FormAnswersEvent.CancelDelete) },
    )
  }
}

@Preview(name = "Form Answers Light", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun FormAnswersLightPreview() {
  SettingsPreviewData.SectionHost(SettingsSection.FORM_ANSWERS, darkTheme = false) {
    FormAnswersContent(FormAnswersUiState(answers = SettingsPreviewData.answers), onEvent = {})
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
  SettingsPreviewData.SectionHost(SettingsSection.FORM_ANSWERS, darkTheme = true) {
    FormAnswersContent(FormAnswersUiState(answers = SettingsPreviewData.answers), onEvent = {})
  }
}

@Preview(name = "Form Answers Empty", widthDp = 412, heightDp = 640, showBackground = true)
@Composable
private fun FormAnswersEmptyPreview() {
  SettingsPreviewData.SectionHost(SettingsSection.FORM_ANSWERS, darkTheme = false) {
    FormAnswersContent(FormAnswersUiState(answers = emptyList()), onEvent = {})
  }
}

@Preview(name = "Form Answers Edit", widthDp = 412, heightDp = 640, showBackground = true)
@Composable
private fun FormAnswersEditDialogPreview() {
  PreviewHost(darkTheme = false) {
    FormAnswersContent(
      FormAnswersUiState(
        answers = SettingsPreviewData.answers,
        editing = SettingsPreviewData.answers[1],
        draft = "60 days, can be bought out",
      ),
      onEvent = {},
    )
  }
}

@Composable
private fun AnswerList(
  state: FormAnswersUiState,
  answers: List<FormAnswer>,
  onEvent: (FormAnswersEvent) -> Unit,
) {
  val query = state.query
  val matching =
    remember(answers, query) {
      val words = query.trim().lowercase().split(Regex("\\s+")).filter { it.isNotEmpty() }
      if (words.isEmpty()) answers
      else
        answers.filter { a ->
          val haystack =
            listOfNotNull(a.question, a.value, a.site, a.jobTitle, a.companyName, a.questionKey)
              .joinToString(" ")
              .lowercase()
          words.all { it in haystack }
        }
    }
  Row(
    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    OutlinedTextField(
      value = query,
      onValueChange = { onEvent(FormAnswersEvent.Query(it)) },
      placeholder = { Text(stringResource(Res.string.form_answers_search)) },
      leadingIcon = {
        Icon(vectorResource(Res.drawable.ic_search_filled), contentDescription = null)
      },
      trailingIcon =
        if (query.isEmpty()) null
        else {
          {
            IconTooltip(stringResource(Res.string.common_cancel)) {
              IconButton(onClick = { onEvent(FormAnswersEvent.Query("")) }) {
                Icon(
                  vectorResource(Res.drawable.ic_close_filled),
                  contentDescription = stringResource(Res.string.common_cancel),
                )
              }
            }
          }
        },
      singleLine = true,
      shape = MaterialTheme.shapes.extraLarge,
      modifier = Modifier.weight(1f),
    )
    IconTooltip(stringResource(Res.string.form_answers_refresh)) {
      IconButton(
        onClick = { onEvent(FormAnswersEvent.Load) },
        shapes = IconButtonDefaults.shapes(),
        modifier = Modifier.padding(start = 8.dp),
      ) {
        Icon(
          vectorResource(Res.drawable.ic_refresh_filled),
          contentDescription = stringResource(Res.string.form_answers_refresh),
        )
      }
    }
  }
  Row(Modifier.fillMaxWidth().padding(end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
    Note(stringResource(Res.string.form_answers_count, answers.size), Modifier.weight(1f))
    TextButton(
      onClick = { onEvent(FormAnswersEvent.AskDeleteAll) },
      shapes = ButtonDefaults.shapes(),
    ) {
      Text(
        stringResource(Res.string.form_answers_delete_all),
        color = MaterialTheme.colorScheme.error,
      )
    }
  }
  if (matching.isEmpty()) {
    Note(stringResource(Res.string.form_answers_none_found, query.trim()))
    return
  }
  matching.take(state.shown).forEachIndexed { index, answer ->
    key(answer.id) {
      if (index > 0) HorizontalDivider(Modifier.padding(horizontal = 16.dp))
      AnswerRow(answer, onEvent)
    }
  }
  val more = matching.size - state.shown
  if (more > 0) {
    TextButton(
      onClick = { onEvent(FormAnswersEvent.ShowMore) },
      shapes = ButtonDefaults.shapes(),
      modifier = Modifier.padding(horizontal = 8.dp),
    ) {
      Text(stringResource(Res.string.form_answers_more, minOf(more, FORM_ANSWERS_PAGE)))
    }
  }
}

@Composable
private fun AnswerRow(answer: FormAnswer, onEvent: (FormAnswersEvent) -> Unit) {
  Row(
    Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        answer.question,
        style = MaterialTheme.typography.titleSmall,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        answer.value,
        style = MaterialTheme.typography.bodyMedium,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
      )
      val title = answer.jobTitle
      val company = answer.companyName
      val job =
        if (title != null && company != null)
          stringResource(Res.string.form_answers_job, title, company)
        else null
      Text(
        listOfNotNull(answer.site, job).joinToString(" · "),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
    IconTooltip(stringResource(Res.string.form_answers_edit)) {
      IconButton(
        onClick = { onEvent(FormAnswersEvent.Edit(answer)) },
        shapes = IconButtonDefaults.shapes(),
      ) {
        Icon(
          vectorResource(Res.drawable.ic_edit_filled),
          contentDescription = stringResource(Res.string.form_answers_edit),
        )
      }
    }
    IconTooltip(stringResource(Res.string.form_answers_delete)) {
      IconButton(
        onClick = { onEvent(FormAnswersEvent.AskDelete(answer)) },
        shapes = IconButtonDefaults.shapes(),
      ) {
        Icon(
          vectorResource(Res.drawable.ic_delete_filled),
          contentDescription = stringResource(Res.string.form_answers_delete),
          tint = MaterialTheme.colorScheme.error,
        )
      }
    }
  }
}

@Composable
private fun EditDialog(answer: FormAnswer, draft: String, onEvent: (FormAnswersEvent) -> Unit) {
  AlertDialog(
    modifier = Modifier.padding(horizontal = 16.dp).widthIn(max = 520.dp).fillMaxWidth(),
    properties = DialogProperties(usePlatformDefaultWidth = false),
    onDismissRequest = { onEvent(FormAnswersEvent.CancelEdit) },
    icon = { Icon(vectorResource(Res.drawable.ic_edit_filled), contentDescription = null) },
    title = { Text(answer.question, maxLines = 3, overflow = TextOverflow.Ellipsis) },
    text = {
      OutlinedTextField(
        value = draft,
        onValueChange = { onEvent(FormAnswersEvent.Draft(it)) },
        label = { Text(stringResource(Res.string.form_answers_answer)) },
        minLines = 2,
        maxLines = 8,
        modifier = Modifier.fillMaxWidth(),
      )
    },
    confirmButton = {
      TextButton(
        onClick = { onEvent(FormAnswersEvent.SaveEdit) },
        enabled = draft.isNotBlank(),
        shapes = ButtonDefaults.shapes(),
      ) {
        Text(stringResource(Res.string.common_save))
      }
    },
    dismissButton = {
      TextButton(
        onClick = { onEvent(FormAnswersEvent.CancelEdit) },
        shapes = ButtonDefaults.shapes(),
      ) {
        Text(stringResource(Res.string.common_cancel))
      }
    },
  )
}

@Composable
private fun Note(text: String, modifier: Modifier = Modifier) {
  Text(
    text,
    style = MaterialTheme.typography.bodyMedium,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    modifier = modifier.padding(horizontal = 16.dp, vertical = 8.dp),
  )
}

/** Answers listed at a time. */
const val FORM_ANSWERS_PAGE = 50
