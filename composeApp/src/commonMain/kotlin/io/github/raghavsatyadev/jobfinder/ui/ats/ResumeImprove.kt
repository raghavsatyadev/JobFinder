package io.github.raghavsatyadev.jobfinder.ui.ats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.common_close
import io.github.raghavsatyadev.jobfinder.resources.improve_blanks
import io.github.raghavsatyadev.jobfinder.resources.improve_busy
import io.github.raghavsatyadev.jobfinder.resources.improve_copied
import io.github.raghavsatyadev.jobfinder.resources.improve_copy
import io.github.raghavsatyadev.jobfinder.resources.improve_failed
import io.github.raghavsatyadev.jobfinder.resources.improve_gains
import io.github.raghavsatyadev.jobfinder.resources.improve_hint
import io.github.raghavsatyadev.jobfinder.resources.improve_load_failed
import io.github.raghavsatyadev.jobfinder.resources.improve_match
import io.github.raghavsatyadev.jobfinder.resources.improve_new
import io.github.raghavsatyadev.jobfinder.resources.improve_new_numbers
import io.github.raghavsatyadev.jobfinder.resources.improve_new_skills
import io.github.raghavsatyadev.jobfinder.resources.improve_no_review
import io.github.raghavsatyadev.jobfinder.resources.improve_none
import io.github.raghavsatyadev.jobfinder.resources.improve_now
import io.github.raghavsatyadev.jobfinder.resources.improve_queued
import io.github.raghavsatyadev.jobfinder.resources.improve_save
import io.github.raghavsatyadev.jobfinder.resources.improve_saved
import io.github.raghavsatyadev.jobfinder.resources.improve_section_experience
import io.github.raghavsatyadev.jobfinder.resources.improve_section_other
import io.github.raghavsatyadev.jobfinder.resources.improve_section_projects
import io.github.raghavsatyadev.jobfinder.resources.improve_section_skills
import io.github.raghavsatyadev.jobfinder.resources.improve_section_summary
import io.github.raghavsatyadev.jobfinder.resources.improve_title
import io.github.raghavsatyadev.jobfinder.resources.improve_write_again
import io.github.raghavsatyadev.jobfinder.resources.pdf_save_job
import io.github.raghavsatyadev.jobfinder.shared.model.ImprovementState
import io.github.raghavsatyadev.jobfinder.shared.model.ImprovementStatus
import io.github.raghavsatyadev.jobfinder.shared.model.MakeResumePdf
import io.github.raghavsatyadev.jobfinder.shared.model.ResumeEdit
import io.github.raghavsatyadev.jobfinder.shared.model.ResumeImprovement
import io.github.raghavsatyadev.jobfinder.shared.model.ResumeSection
import io.github.raghavsatyadev.jobfinder.shared.repository.ResumeImproveRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.ResumePdfRepository
import io.github.raghavsatyadev.jobfinder.ui.components.AiReportButton
import io.github.raghavsatyadev.jobfinder.ui.components.LuminousReasoningStrip
import io.github.raghavsatyadev.jobfinder.ui.fake.SampleData
import io.github.raghavsatyadev.jobfinder.ui.platform.FilePicker
import io.github.raghavsatyadev.jobfinder.ui.resume.PdfOutcome
import io.github.raghavsatyadev.jobfinder.ui.resume.PdfOutcomeText
import io.github.raghavsatyadev.jobfinder.ui.resume.makeAndSavePdf
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.getKoin
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** Opens the fix plan of [jobId]; nothing where no computer writes plans. */
@Composable
fun ResumeImproveDialog(jobId: Long, onDismiss: () -> Unit) {
  val viewModel =
    koinViewModel<ResumeImproveViewModel>(key = "improve-$jobId") { parametersOf(jobId) }
  val state by viewModel.state.collectAsStateWithLifecycle()
  val koin = getKoin()
  val picker = remember(koin) { koin.getOrNull<FilePicker>() }
  val pdfs = remember(koin) { koin.getOrNull<ResumePdfRepository>() }
  var pdfBusy by remember { mutableStateOf(false) }
  var pdfOutcome by remember { mutableStateOf<PdfOutcome?>(null) }
  @Suppress("DEPRECATION") val clipboard = LocalClipboardManager.current
  val scope = rememberCoroutineScope()
  ResumeImproveContent(
    state = state,
    onEvent = viewModel::onEvent,
    onCopy = {
      scope.launch {
        val text = viewModel.improvedText()
        if (text != null) clipboard.setText(AnnotatedString(text))
        viewModel.finished(if (text != null) ImproveDone.COPIED else ImproveDone.FAILED)
      }
    },
    onSave = {
      scope.launch {
        val text = viewModel.improvedText()
        val saved =
          text != null &&
            picker != null &&
            runCatching {
                picker.save("resume-for-job-$jobId.txt", "text/plain", text.encodeToByteArray())
              }
              .getOrDefault(false)
        viewModel.finished(
          when {
            saved -> ImproveDone.SAVED
            text == null -> ImproveDone.FAILED
            else -> null
          }
        )
      }
    },
    onSavePdf =
      if (pdfs != null && picker != null) {
        {
          scope.launch {
            pdfBusy = true
            pdfOutcome = null
            val edits = viewModel.state.value.taken.sorted()
            pdfOutcome = makeAndSavePdf(pdfs, picker, MakeResumePdf(jobId, edits))
            pdfBusy = false
          }
        }
      } else null,
    pdfBusy = pdfBusy,
    pdfOutcome = pdfOutcome,
    onDismiss = onDismiss,
  )
}

@Composable
fun ResumeImproveContent(
  state: ResumeImproveUiState,
  onEvent: (ResumeImproveEvent) -> Unit,
  onCopy: () -> Unit,
  onSave: () -> Unit,
  onDismiss: () -> Unit,
  /** Saves the resume as a PDF fitted to the job; `null` hides the button. */
  onSavePdf: (() -> Unit)? = null,
  pdfBusy: Boolean = false,
  pdfOutcome: PdfOutcome? = null,
) {
  val plan = state.status?.improvement?.takeIf { state.status.state == ImprovementState.READY }
  AlertDialog(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).widthIn(max = 520.dp),
    properties = DialogProperties(usePlatformDefaultWidth = false),
    onDismissRequest = onDismiss,
    title = { Text(stringResource(Res.string.improve_title)) },
    text = {
      Column(
        Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        when {
          state.loadFailed -> Muted(stringResource(Res.string.improve_load_failed))
          state.status == null -> LuminousReasoningStrip()
          state.status.state == ImprovementState.NO_REVIEW ->
            Muted(stringResource(Res.string.improve_no_review))
          state.status.state == ImprovementState.QUEUED -> {
            Muted(stringResource(Res.string.improve_queued))
            LuminousReasoningStrip()
          }
          state.status.state == ImprovementState.FAILED ->
            Muted(
              stringResource(
                if (state.status.busy) Res.string.improve_busy else Res.string.improve_failed
              )
            )
          plan != null && plan.edits.isEmpty() -> Muted(stringResource(Res.string.improve_none))
          plan != null -> {
            Text(
              stringResource(
                Res.string.improve_match,
                plan.baseMatch,
                plan.projectedMatch(state.taken),
              ),
              style = MaterialTheme.typography.titleMedium,
            )
            Muted(stringResource(Res.string.improve_hint))
            plan.edits.forEach { edit ->
              EditCard(edit, edit.id in state.taken) {
                onEvent(ResumeImproveEvent.Toggle(edit.id))
              }
            }
            AiReportButton(
              source = "Resume edits",
              excerpt = plan.edits.joinToString("\n") { it.after },
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedButton(
                onClick = onSave,
                enabled = !state.working,
                shapes = ButtonDefaults.shapes(),
              ) {
                Text(stringResource(Res.string.improve_save))
              }
              if (onSavePdf != null) {
                OutlinedButton(
                  onClick = onSavePdf,
                  enabled = !state.working && !pdfBusy,
                  shapes = ButtonDefaults.shapes(),
                ) {
                  Text(stringResource(Res.string.pdf_save_job))
                }
              }
              OutlinedButton(
                onClick = { onEvent(ResumeImproveEvent.Write) },
                enabled = !state.working,
                shapes = ButtonDefaults.shapes(),
              ) {
                Text(stringResource(Res.string.improve_write_again))
              }
            }
            if (state.working || pdfBusy) LuminousReasoningStrip()
            pdfOutcome?.let { PdfOutcomeText(it) }
            when (state.done) {
              ImproveDone.COPIED -> Muted(stringResource(Res.string.improve_copied))
              ImproveDone.SAVED -> Muted(stringResource(Res.string.improve_saved))
              ImproveDone.FAILED -> Muted(stringResource(Res.string.improve_load_failed))
              null -> Unit
            }
          }
        }
        val retry =
          state.loadFailed ||
            state.status?.state == ImprovementState.FAILED ||
            state.status?.state == ImprovementState.NONE ||
            plan?.edits?.isEmpty() == true
        if (retry) {
          FilledTonalButton(
            onClick = { onEvent(ResumeImproveEvent.Write) },
            shapes = ButtonDefaults.shapes(),
          ) {
            Text(stringResource(Res.string.improve_write_again))
          }
        }
      }
    },
    confirmButton = {
      if (plan != null) {
        TextButton(onClick = onCopy, enabled = !state.working && state.taken.isNotEmpty()) {
          Text(stringResource(Res.string.improve_copy))
        }
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(stringResource(Res.string.common_close)) }
    },
  )
}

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

/** One edit: tick to keep it, what it replaces and what it says now, and what to check. */
@Composable
private fun EditCard(edit: ResumeEdit, taken: Boolean, onToggle: () -> Unit) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    shape = MaterialTheme.shapes.medium,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(Modifier.padding(8.dp), verticalAlignment = Alignment.Top) {
      Checkbox(checked = taken, onCheckedChange = { onToggle() })
      Column(
        Modifier.padding(top = 12.dp, end = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
          stringResource(edit.section.label) + " · " + edit.reason,
          style = MaterialTheme.typography.labelLarge,
        )
        Text(
          stringResource(Res.string.improve_now, edit.before),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          stringResource(Res.string.improve_new, edit.after),
          style = MaterialTheme.typography.bodyMedium,
        )
        if (edit.gains.isNotEmpty()) {
          Text(
            stringResource(Res.string.improve_gains, edit.gains.joinToString(", ")),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        Check(edit.newSkills, Res.string.improve_new_skills)
        Check(edit.newNumbers, Res.string.improve_new_numbers)
        Check(edit.blanks, Res.string.improve_blanks)
      }
    }
  }
}

@Composable
private fun Check(items: List<String>, text: StringResource) {
  if (items.isEmpty()) return
  Text(
    stringResource(text, items.joinToString(", ")),
    style = MaterialTheme.typography.bodySmall,
    color = MaterialTheme.colorScheme.error,
  )
}

@Composable
private fun Muted(text: String) {
  Text(
    text,
    style = MaterialTheme.typography.bodyMedium,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
  )
}

private val ResumeSection.label: StringResource
  get() =
    when (this) {
      ResumeSection.SUMMARY -> Res.string.improve_section_summary
      ResumeSection.EXPERIENCE -> Res.string.improve_section_experience
      ResumeSection.SKILLS -> Res.string.improve_section_skills
      ResumeSection.PROJECTS -> Res.string.improve_section_projects
      ResumeSection.OTHER -> Res.string.improve_section_other
    }

/** Whether this app can ask for fix plans. */
@Composable
fun resumeImproveAvailable(): Boolean {
  val koin = getKoin()
  return remember(koin) { koin.getOrNull<ResumeImproveRepository>() != null }
}
