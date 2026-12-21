@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)

package io.github.raghavsatyadev.jobfinder.ui.jobs

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.raghavsatyadev.appkit.components.IconTooltip
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.common_error_generic
import io.github.raghavsatyadev.jobfinder.resources.common_stale
import io.github.raghavsatyadev.jobfinder.resources.ic_arrow_back_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_delete_outline
import io.github.raghavsatyadev.jobfinder.resources.ic_search_off_filled
import io.github.raghavsatyadev.jobfinder.resources.jobs_action_delete
import io.github.raghavsatyadev.jobfinder.resources.jobs_delete_text
import io.github.raghavsatyadev.jobfinder.resources.jobs_delete_title
import io.github.raghavsatyadev.jobfinder.resources.jobs_detail_close
import io.github.raghavsatyadev.jobfinder.resources.jobs_detail_not_found
import io.github.raghavsatyadev.jobfinder.shared.model.DetailSection
import io.github.raghavsatyadev.jobfinder.shared.model.InterviewPrepState
import io.github.raghavsatyadev.jobfinder.shared.model.Job
import io.github.raghavsatyadev.jobfinder.shared.model.JobStatus
import io.github.raghavsatyadev.jobfinder.ui.ats.InterviewPrepInline
import io.github.raghavsatyadev.jobfinder.ui.ats.ResumeImproveDialog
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
import io.github.raghavsatyadev.jobfinder.ui.theme.AppMotion
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import io.github.raghavsatyadev.jobfinder.ui.theme.animationsEnabled
import io.github.raghavsatyadev.jobfinder.ui.translate.TranslationBar
import io.github.raghavsatyadev.jobfinder.ui.translate.shownTranslation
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
  improveDialog: @Composable (Long, () -> Unit) -> Unit = { _, _ -> },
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
    snackbarHost = { SnackbarHost(snackbar) },
    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
    contentWindowInsets = screenInsets(),
    modifier = Modifier.sharedContainer(jobContainerKey(state.jobId), fullScreen = true),
  ) { padding ->
    val job = state.job
    val scrolled by remember(job) { derivedStateOf { job != null && scrollState.value > 0 } }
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
            scrollState = scrollState,
            onEvent = onEvent,
            onDelete = { confirmDelete = true },
            canImproveResume = canImproveResume,
            improveDialog = improveDialog,
            canInterviewPrep = canInterviewPrep,
            interviewPrepInline = interviewPrepInline,
          )
      }
      DetailTopBar(
        title = job?.let { state.shownTranslation()?.title ?: it.title },
        job = job,
        canReport = state.canReport,
        scrolled = scrolled,
        onClose = onClose,
        onEvent = onEvent,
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

@Composable
private fun DetailTopBar(
  title: String?,
  job: Job?,
  canReport: Boolean,
  scrolled: Boolean,
  onClose: () -> Unit,
  onEvent: (JobDetailEvent) -> Unit,
  modifier: Modifier = Modifier,
) {
  val animate = animationsEnabled()
  val barColor by
    animateColorAsState(
      targetValue =
        if (scrolled) MaterialTheme.colorScheme.surfaceContainer
        else MaterialTheme.colorScheme.surfaceContainerLowest,
      animationSpec = if (animate) AppMotion.effectsSpec() else snap(),
    )
  Surface(color = barColor, modifier = modifier.fillMaxWidth().detailBodyFade()) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
      Row(
        modifier =
          Modifier.widthIn(max = ReadingWidth + 32.dp)
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        IconTooltip(stringResource(Res.string.jobs_detail_close)) {
          IconButton(onClick = onClose, shapes = IconButtonDefaults.shapes()) {
            Icon(
              vectorResource(Res.drawable.ic_arrow_back_filled),
              stringResource(Res.string.jobs_detail_close),
            )
          }
        }
        Box(
          Modifier.weight(1f).padding(horizontal = 4.dp),
          contentAlignment = Alignment.CenterStart,
        ) {
          androidx.compose.animation.AnimatedVisibility(
            visible = scrolled && !title.isNullOrBlank(),
            enter = fadeIn(if (animate) AppMotion.effectsSpec() else snap()),
            exit = fadeOut(if (animate) AppMotion.effectsSpec() else snap()),
          ) {
            Text(
              title.orEmpty(),
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.SemiBold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        if (job != null) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            if (canReport && job.status == JobStatus.NEW) {
              ReportIconButton(onClick = { onEvent(JobDetailEvent.OpenReport) })
            }
            StarButton(job.starred, onClick = { onEvent(JobDetailEvent.ToggleStar) })
          }
        }
      }
      if (scrolled) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
      }
    }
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
  onDelete: () -> Unit,
  canImproveResume: Boolean,
  improveDialog: @Composable (Long, () -> Unit) -> Unit,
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
        Actions(job, busy = state.busy, onEvent = onEvent, onDelete = onDelete)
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
              improveDialog = improveDialog,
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
