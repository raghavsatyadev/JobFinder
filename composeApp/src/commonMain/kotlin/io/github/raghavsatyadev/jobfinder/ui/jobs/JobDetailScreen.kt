@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)

package io.github.raghavsatyadev.jobfinder.ui.jobs

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.appkit.energy.EnergySnackbarHost
import io.github.raghavsatyadev.appkit.energy.StageLight
import io.github.raghavsatyadev.appkit.motion.LocalFlyToTargetState
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.common_error_generic
import io.github.raghavsatyadev.jobfinder.resources.common_stale
import io.github.raghavsatyadev.jobfinder.resources.ic_delete_outline
import io.github.raghavsatyadev.jobfinder.resources.ic_search_off_filled
import io.github.raghavsatyadev.jobfinder.resources.jobs_action_delete
import io.github.raghavsatyadev.jobfinder.resources.jobs_delete_text
import io.github.raghavsatyadev.jobfinder.resources.jobs_delete_title
import io.github.raghavsatyadev.jobfinder.resources.jobs_detail_not_found
import io.github.raghavsatyadev.jobfinder.shared.model.DetailSection
import io.github.raghavsatyadev.jobfinder.shared.model.ImprovementState
import io.github.raghavsatyadev.jobfinder.shared.model.InterviewPrepState
import io.github.raghavsatyadev.jobfinder.shared.model.Job
import io.github.raghavsatyadev.jobfinder.shared.model.JobStatus
import io.github.raghavsatyadev.jobfinder.ui.ats.InterviewPrepInline
import io.github.raghavsatyadev.jobfinder.ui.ats.ResumeImproveInline
import io.github.raghavsatyadev.jobfinder.ui.ats.interviewPrepAvailable
import io.github.raghavsatyadev.jobfinder.ui.ats.resumeImproveAvailable
import io.github.raghavsatyadev.jobfinder.ui.components.ConfirmDialog
import io.github.raghavsatyadev.jobfinder.ui.components.EmptyState
import io.github.raghavsatyadev.jobfinder.ui.components.ErrorState
import io.github.raghavsatyadev.jobfinder.ui.components.LoadingState
import io.github.raghavsatyadev.jobfinder.ui.components.detailBodyFade
import io.github.raghavsatyadev.jobfinder.ui.components.jobContainerKey
import io.github.raghavsatyadev.jobfinder.ui.components.paddingAbove
import io.github.raghavsatyadev.jobfinder.ui.components.screenInsets
import io.github.raghavsatyadev.jobfinder.ui.components.scrollBottom
import io.github.raghavsatyadev.jobfinder.ui.components.sharedContainer
import io.github.raghavsatyadev.jobfinder.ui.components.stale
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import io.github.raghavsatyadev.jobfinder.ui.translate.TranslationBar
import io.github.raghavsatyadev.jobfinder.ui.translate.shownTranslation
import kotlinx.coroutines.Job as CoroutineJob
import kotlinx.coroutines.launch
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
  val fly by rememberUpdatedState(LocalFlyToTargetState.current)
  val flights = LocalAppliedFlights.current
  // Mark applied is gone once the job is applied, so where it was is read at the tap.
  var appliedFrom by remember { mutableStateOf<Offset?>(null) }
  LaunchedEffect(viewModel) {
    var snackbarJob: CoroutineJob? = null
    viewModel.effects.collect { effect ->
      when (effect) {
        JobDetailEffect.Close -> close()
        is JobDetailEffect.Message -> {
          // Only after the status was saved: a failed save sends `Failed` instead.
          if (effect.message == JobsMessage.StatusChanged(JobStatus.APPLIED)) {
            flights.launch(fly, appliedFrom)
            appliedFrom = null
          }
          effect.message.text()?.let { message ->
            snackbarJob?.cancel()
            snackbarJob = launch { snackbar.showSnackbar(message) }
          }
        }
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
    onEvent = { event ->
      if (event == JobDetailEvent.ChangeStatus(JobStatus.APPLIED)) {
        appliedFrom = fly?.sourceBounds(AppliedFlight.SOURCE)?.center
      }
      viewModel.onEvent(event)
    },
    onClose = onClose,
    canImproveResume = canImproveResume,
    resumeImproveInline = { id, expanded, hide, onStateChange ->
      ResumeImproveInline(
        id,
        expanded,
        hide,
        onStateChange,
        Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
      )
    },
    canInterviewPrep = canInterviewPrep,
    interviewPrepInline = { id, expanded, hide, onStateChange ->
      InterviewPrepInline(
        id,
        expanded,
        hide,
        onStateChange,
        Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
      )
    },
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
  resumeImproveInline:
    @Composable
    (Long, Boolean, () -> Unit, (ImprovementState?) -> Unit) -> Unit =
    { _, _, _, _ ->
    },
  canInterviewPrep: Boolean = false,
  interviewPrepInline:
    @Composable
    (Long, Boolean, () -> Unit, (InterviewPrepState?) -> Unit) -> Unit =
    { _, _, _, _ ->
    },
) {
  var confirmDelete by remember { mutableStateOf(false) }
  val scrollState = rememberScrollState()
  Scaffold(
    snackbarHost = { EnergySnackbarHost(snackbar) },
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = screenInsets(),
    modifier = Modifier.sharedContainer(jobContainerKey(state.jobId), fullScreen = true),
  ) { padding ->
    val job = state.job
    val scrolled by remember(job) { derivedStateOf { job != null && scrollState.value > 0 } }
    Box(Modifier.fillMaxSize().paddingAbove(padding).imePadding()) {
      StageLight(
        hue = {
          when (job?.status) {
            JobStatus.APPLIED -> EnergyHue.Emerald
            JobStatus.EXCLUDED_BY_ADVANCED_MATCHING -> EnergyHue.Coral
            else -> EnergyHue.Cobalt
          }
        },
        gain = { 0.24f },
      )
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
            scrollState = scrollState,
            onEvent = onEvent,
            canImproveResume = canImproveResume,
            resumeImproveInline = resumeImproveInline,
            canInterviewPrep = canInterviewPrep,
            interviewPrepInline = interviewPrepInline,
          )
      }
      DetailTopBar(
        title = job?.let { state.shownTranslation()?.title ?: it.title },
        job = job,
        canReport = state.canReport,
        busy = state.busy,
        scrolled = scrolled,
        readingWidth = ReadingWidth,
        onClose = onClose,
        onEvent = onEvent,
        onDelete = { confirmDelete = true },
        modifier = Modifier.align(Alignment.TopCenter),
      )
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
      canInterviewPrep = true,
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
      canInterviewPrep = true,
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
  scrollState: ScrollState,
  onEvent: (JobDetailEvent) -> Unit,
  canImproveResume: Boolean,
  resumeImproveInline: @Composable (Long, Boolean, () -> Unit, (ImprovementState?) -> Unit) -> Unit,
  canInterviewPrep: Boolean,
  interviewPrepInline:
    @Composable
    (Long, Boolean, () -> Unit, (InterviewPrepState?) -> Unit) -> Unit,
) {
  val staleReason = stringResource(Res.string.common_stale)
  val shown = state.layout.shown
  val firstCompanyOrTips = shown.firstOrNull {
    it == DetailSection.COMPANY || it == DetailSection.TIPS
  }
  val firstGhostOrNotes = shown.firstOrNull {
    it == DetailSection.GHOST || it == DetailSection.NOTES
  }
  Column(
    Modifier.fillMaxSize()
      .verticalScroll(scrollState)
      .stale(state.failed, staleReason)
      .padding(start = 16.dp, end = 16.dp, top = 60.dp, bottom = 32.dp + scrollBottom()),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      Modifier.widthIn(max = ReadingWidth).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Header(state, job, now)
      // Everything below the header stays put while the header's pieces fly back to the card, so it
      // fades out first and never shows past the shrinking container.
      Column(
        Modifier.fillMaxWidth().detailBodyFade(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        TranslationBar(state, onEvent)
        job.excludeReason
          ?.takeIf { job.status == JobStatus.EXCLUDED_BY_ADVANCED_MATCHING }
          ?.let { ExcludedReason(it) }
        Actions(job, busy = state.busy, onEvent = onEvent)
        for (section in shown) {
          key(section) {
            MovableSection(
              section = section,
              firstCompanyOrTips = firstCompanyOrTips,
              firstGhostOrNotes = firstGhostOrNotes,
              shown = shown,
              state = state,
              job = job,
              now = now,
              onEvent = onEvent,
              canImproveResume = canImproveResume,
              resumeImproveInline = resumeImproveInline,
              canInterviewPrep = canInterviewPrep,
              interviewPrepInline = interviewPrepInline,
            )
          }
        }
      }
    }
  }
  // A dialog is its own window: kept outside the fading body so the body's alpha never dims it.
  state.report?.let { ReportDialog(it, onEvent) }
}
