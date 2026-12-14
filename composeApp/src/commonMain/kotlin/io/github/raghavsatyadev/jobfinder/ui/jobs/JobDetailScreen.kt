@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)

package io.github.raghavsatyadev.jobfinder.ui.jobs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ats_section_title
import io.github.raghavsatyadev.jobfinder.resources.common_error_generic
import io.github.raghavsatyadev.jobfinder.resources.common_stale
import io.github.raghavsatyadev.jobfinder.resources.ghost_section_title
import io.github.raghavsatyadev.jobfinder.resources.ic_arrow_back_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_delete_outline
import io.github.raghavsatyadev.jobfinder.resources.ic_refresh
import io.github.raghavsatyadev.jobfinder.resources.ic_search_off_filled
import io.github.raghavsatyadev.jobfinder.resources.insights_section_title
import io.github.raghavsatyadev.jobfinder.resources.jobs_action_delete
import io.github.raghavsatyadev.jobfinder.resources.jobs_delete_text
import io.github.raghavsatyadev.jobfinder.resources.jobs_delete_title
import io.github.raghavsatyadev.jobfinder.resources.jobs_detail_close
import io.github.raghavsatyadev.jobfinder.resources.jobs_detail_description
import io.github.raghavsatyadev.jobfinder.resources.jobs_detail_labels
import io.github.raghavsatyadev.jobfinder.resources.jobs_detail_not_found
import io.github.raghavsatyadev.jobfinder.resources.jobs_detail_refresh_description
import io.github.raghavsatyadev.jobfinder.resources.jobs_notes
import io.github.raghavsatyadev.jobfinder.resources.tips_section_title
import io.github.raghavsatyadev.jobfinder.shared.model.DetailSection
import io.github.raghavsatyadev.jobfinder.shared.model.Job
import io.github.raghavsatyadev.jobfinder.shared.model.JobLabel
import io.github.raghavsatyadev.jobfinder.shared.model.JobStatus
import io.github.raghavsatyadev.jobfinder.ui.ats.AtsSection
import io.github.raghavsatyadev.jobfinder.ui.ats.InterviewPrepDialog
import io.github.raghavsatyadev.jobfinder.ui.ats.ResumeImproveDialog
import io.github.raghavsatyadev.jobfinder.ui.ats.interviewPrepAvailable
import io.github.raghavsatyadev.jobfinder.ui.ats.resumeImproveAvailable
import io.github.raghavsatyadev.jobfinder.ui.components.ConfirmDialog
import io.github.raghavsatyadev.jobfinder.ui.components.EmptyState
import io.github.raghavsatyadev.jobfinder.ui.components.ErrorState
import io.github.raghavsatyadev.jobfinder.ui.components.IconTooltip
import io.github.raghavsatyadev.jobfinder.ui.components.LoadingState
import io.github.raghavsatyadev.jobfinder.ui.components.detailBodyFade
import io.github.raghavsatyadev.jobfinder.ui.components.jobContainerKey
import io.github.raghavsatyadev.jobfinder.ui.components.paddingAbove
import io.github.raghavsatyadev.jobfinder.ui.components.screenInsets
import io.github.raghavsatyadev.jobfinder.ui.components.scrollBottom
import io.github.raghavsatyadev.jobfinder.ui.components.sharedContainer
import io.github.raghavsatyadev.jobfinder.ui.components.stale
import io.github.raghavsatyadev.jobfinder.ui.ghost.GhostSection
import io.github.raghavsatyadev.jobfinder.ui.insights.InsightsSection
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import io.github.raghavsatyadev.jobfinder.ui.tips.TipsSection
import io.github.raghavsatyadev.jobfinder.ui.translate.TranslationBar
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** What the detail ViewModel is built from: the route's job id and the list's copy of the job. */
data class JobDetailArgs(val jobId: Long, val preview: Job?)

/** The widest the detail's text runs; wider reads poorly. */
private val ReadingWidth = 840.dp

/**
 * Job [jobId] with its description, labels and notes. [preview] is the list's copy, shown at once.
 * The nav entry calls it through `JobDetailPane`; screenshot tests call it directly.
 */
@Composable
fun JobDetailView(jobId: Long, preview: Job?, onClose: () -> Unit) {
  val viewModel =
    koinViewModel<JobDetailViewModel>(key = "job-detail-$jobId") {
      parametersOf(JobDetailArgs(jobId, preview))
    }
  val state by viewModel.state.collectAsStateWithLifecycle()
  val snackbar = remember { SnackbarHostState() }
  val close by rememberUpdatedState(onClose)
  LaunchedEffect(viewModel) {
    viewModel.effects.collect { effect ->
      when (effect) {
        JobDetailEffect.Close -> close()
        is JobDetailEffect.Message -> effect.message.text()?.let { snackbar.showSnackbar(it) }
      }
    }
  }
  val clock = koinInject<JobsClock>()
  val canImproveResume = resumeImproveAvailable()
  val canInterviewPrep = interviewPrepAvailable()
  JobDetailContent(
    state = state,
    now = clock.now(),
    snackbar = snackbar,
    onEvent = viewModel::onEvent,
    onClose = onClose,
    canImproveResume = canImproveResume,
    improveDialog = { id, dismiss -> ResumeImproveDialog(id, dismiss) },
    canInterviewPrep = canInterviewPrep,
    interviewPrepDialog = { id, dismiss -> InterviewPrepDialog(id, dismiss) },
  )
}

/** One job drawn from [state]; [JobDetailView] feeds it from its ViewModel. */
@Composable
fun JobDetailContent(
  state: JobDetailUiState,
  now: Long,
  snackbar: SnackbarHostState = remember { SnackbarHostState() },
  onEvent: (JobDetailEvent) -> Unit = {},
  onClose: () -> Unit = {},
  canImproveResume: Boolean = false,
  improveDialog: @Composable (Long, () -> Unit) -> Unit = { _, _ -> },
  canInterviewPrep: Boolean = false,
  interviewPrepDialog: @Composable (Long, () -> Unit) -> Unit = { _, _ -> },
) {
  var confirmDelete by remember { mutableStateOf(false) }
  Scaffold(
    snackbarHost = { SnackbarHost(snackbar) },
    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
    contentWindowInsets = screenInsets(),
    modifier = Modifier.sharedContainer(jobContainerKey(state.jobId), fullScreen = true),
  ) { padding ->
    val job = state.job
    Box(Modifier.fillMaxSize().paddingAbove(padding)) {
      when {
        state.notFound ->
          EmptyState(
            icon = vectorResource(Res.drawable.ic_search_off_filled),
            title = stringResource(Res.string.jobs_detail_not_found),
            hint = "",
          )
        job == null && state.failed ->
          ErrorState(
            stringResource(Res.string.common_error_generic),
            onRetry = { onEvent(JobDetailEvent.Retry) },
          )
        job == null -> LoadingState()
        else ->
          DetailBody(
            state = state,
            job = job,
            now = now,
            onEvent = onEvent,
            onDelete = { confirmDelete = true },
            canImproveResume = canImproveResume,
            improveDialog = improveDialog,
            canInterviewPrep = canInterviewPrep,
            interviewPrepDialog = interviewPrepDialog,
          )
      }
      IconTooltip(
        stringResource(Res.string.jobs_detail_close),
        // The back arrow does not fly: it fades first on the way back to the card.
        modifier = Modifier.align(Alignment.TopStart).padding(4.dp).detailBodyFade(),
      ) {
        IconButton(
          onClick = onClose,
          shapes = IconButtonDefaults.shapes(),
        ) {
          Icon(
            vectorResource(Res.drawable.ic_arrow_back_filled),
            stringResource(Res.string.jobs_detail_close),
          )
        }
      }
    }
  }
  if (confirmDelete) {
    ConfirmDialog(
      icon = vectorResource(Res.drawable.ic_delete_outline),
      title = stringResource(Res.string.jobs_delete_title),
      text = stringResource(Res.string.jobs_delete_text),
      confirmLabel = stringResource(Res.string.jobs_action_delete),
      onConfirm = {
        confirmDelete = false
        onEvent(JobDetailEvent.ChangeStatus(JobStatus.DELETED))
      },
      onDismiss = { confirmDelete = false },
    )
  }
}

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

@Composable
private fun DetailBody(
  state: JobDetailUiState,
  job: Job,
  now: Long,
  onEvent: (JobDetailEvent) -> Unit,
  onDelete: () -> Unit,
  canImproveResume: Boolean,
  improveDialog: @Composable (Long, () -> Unit) -> Unit,
  canInterviewPrep: Boolean,
  interviewPrepDialog: @Composable (Long, () -> Unit) -> Unit,
) {
  val staleReason = stringResource(Res.string.common_stale)
  Column(
    Modifier.fillMaxSize()
      .verticalScroll(rememberScrollState())
      .stale(state.failed, staleReason)
      .padding(start = 24.dp, end = 24.dp, top = 56.dp, bottom = 32.dp + scrollBottom()),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      Modifier.widthIn(max = ReadingWidth).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
      Header(state, job, now)
      // Everything below the header stays put while the header's pieces fly back to the card, so it
      // fades out first and never shows past the shrinking container.
      Column(
        Modifier.fillMaxWidth().detailBodyFade(),
        verticalArrangement = Arrangement.spacedBy(24.dp),
      ) {
        TranslationBar(state, onEvent)
        job.excludeReason
          ?.takeIf { job.status == JobStatus.EXCLUDED_BY_ADVANCED_MATCHING }
          ?.let { ExcludedReason(it) }
        Actions(job, busy = state.busy, onEvent = onEvent, onDelete = onDelete)
        if (state.canReport && job.status == JobStatus.NEW) {
          ReportButton(onClick = { onEvent(JobDetailEvent.OpenReport) })
        }
        JobAiReportButton(state, job)
        for (section in state.layout.shown) {
          key(section) {
            MovableSection(
              section,
              state,
              job,
              now,
              onEvent,
              canImproveResume,
              improveDialog,
              canInterviewPrep,
              interviewPrepDialog,
            )
          }
        }
      }
    }
  }
  // A dialog is its own window: kept outside the fading body so the body's alpha never dims it.
  state.report?.let { ReportDialog(it, onEvent) }
}

/** One of the sections the user can move or hide; a section with nothing to show is left out. */
@Composable
private fun MovableSection(
  section: DetailSection,
  state: JobDetailUiState,
  job: Job,
  now: Long,
  onEvent: (JobDetailEvent) -> Unit,
  canImproveResume: Boolean,
  improveDialog: @Composable (Long, () -> Unit) -> Unit,
  canInterviewPrep: Boolean,
  interviewPrepDialog: @Composable (Long, () -> Unit) -> Unit,
) {
  when (section) {
    DetailSection.LABELS ->
      Section(stringResource(Res.string.jobs_detail_labels)) {
        LabelPicker((job.labels - JobLabel.STARRED).firstOrNull()) {
          onEvent(JobDetailEvent.SetLabel(it))
        }
      }
    DetailSection.ATS -> {
      var improving by rememberSaveable { mutableStateOf(false) }
      var prepping by rememberSaveable { mutableStateOf(false) }
      Section(stringResource(Res.string.ats_section_title), selectable = true) {
        AtsSection(
          state.ats,
          state.atsFailed,
          onRetry = { onEvent(JobDetailEvent.RetryAts) },
          onImprove = if (canImproveResume) ({ improving = true }) else null,
          onInterviewPrep = if (canInterviewPrep) ({ prepping = true }) else null,
          onScoreAnyway = { onEvent(JobDetailEvent.ScoreAtsAnyway) },
        )
      }
      // Outside the selectable section: a dialog over selectable text crashes on a press.
      if (improving) improveDialog(job.id) { improving = false }
      if (prepping) interviewPrepDialog(job.id) { prepping = false }
    }
    DetailSection.COMPANY ->
      if (state.insights != null || state.insightsFailed) {
        Section(stringResource(Res.string.insights_section_title), selectable = true) {
          InsightsSection(
            state.insights,
            state.insightsFailed,
            onRetry = { onEvent(JobDetailEvent.RetryInsights) },
          )
        }
      }
    DetailSection.GHOST ->
      if (state.ghost != null || state.ghostFailed) {
        Section(stringResource(Res.string.ghost_section_title), selectable = true) {
          GhostSection(
            state.ghost,
            state.ghostFailed,
            now,
            onRetry = { onEvent(JobDetailEvent.RetryGhost) },
          )
        }
      }
    DetailSection.TIPS ->
      if (state.tips != null || state.tipsFailed) {
        Section(stringResource(Res.string.tips_section_title), selectable = true) {
          TipsSection(
            state.tips,
            state.tipsFailed,
            onWrite = { onEvent(JobDetailEvent.WriteTips) },
          )
        }
      }
    DetailSection.DESCRIPTION ->
      Section(
        stringResource(Res.string.jobs_detail_description),
        selectable = true,
        action = {
          IconTooltip(stringResource(Res.string.jobs_detail_refresh_description)) {
            IconButton(
              onClick = { onEvent(JobDetailEvent.RefreshDescription) },
              enabled = !state.descriptionLoading,
              shapes = IconButtonDefaults.shapes(),
            ) {
              Icon(
                vectorResource(Res.drawable.ic_refresh),
                stringResource(Res.string.jobs_detail_refresh_description),
              )
            }
          }
        },
      ) {
        Description(state, job)
      }
    DetailSection.NOTES ->
      Section(stringResource(Res.string.jobs_notes)) {
        JobNotesSection(
          notes = state.notes,
          now = now,
          onAdd = { onEvent(JobDetailEvent.AddNote(it)) },
          onEdit = { id, text -> onEvent(JobDetailEvent.EditNote(id, text)) },
          onDelete = { onEvent(JobDetailEvent.DeleteNote(it)) },
        )
      }
  }
}
