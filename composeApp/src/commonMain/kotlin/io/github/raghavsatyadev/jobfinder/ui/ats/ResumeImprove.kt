package io.github.raghavsatyadev.jobfinder.ui.ats

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.snap
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ic_auto_awesome_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_content_copy_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_hourglass_top_filled
import io.github.raghavsatyadev.jobfinder.resources.improve_busy
import io.github.raghavsatyadev.jobfinder.resources.improve_copied
import io.github.raghavsatyadev.jobfinder.resources.improve_copy
import io.github.raghavsatyadev.jobfinder.resources.improve_failed
import io.github.raghavsatyadev.jobfinder.resources.improve_hint
import io.github.raghavsatyadev.jobfinder.resources.improve_load_failed
import io.github.raghavsatyadev.jobfinder.resources.improve_match
import io.github.raghavsatyadev.jobfinder.resources.improve_no_review
import io.github.raghavsatyadev.jobfinder.resources.improve_none
import io.github.raghavsatyadev.jobfinder.resources.improve_queued
import io.github.raghavsatyadev.jobfinder.resources.improve_save
import io.github.raghavsatyadev.jobfinder.resources.improve_saved
import io.github.raghavsatyadev.jobfinder.resources.improve_title
import io.github.raghavsatyadev.jobfinder.resources.improve_write_again
import io.github.raghavsatyadev.jobfinder.resources.interview_prep_hide
import io.github.raghavsatyadev.jobfinder.resources.interview_prep_running
import io.github.raghavsatyadev.jobfinder.resources.pdf_save_job
import io.github.raghavsatyadev.jobfinder.shared.model.ImprovementState
import io.github.raghavsatyadev.jobfinder.shared.model.ImprovementStatus
import io.github.raghavsatyadev.jobfinder.shared.model.MakeResumePdf
import io.github.raghavsatyadev.jobfinder.shared.model.ResumeEdit
import io.github.raghavsatyadev.jobfinder.shared.model.ResumeImprovement
import io.github.raghavsatyadev.jobfinder.shared.model.ResumeSection
import io.github.raghavsatyadev.jobfinder.shared.repository.ResumeImproveRepository
import io.github.raghavsatyadev.jobfinder.shared.repository.ResumePdfRepository
import io.github.raghavsatyadev.jobfinder.ui.components.LuminousReasoningStrip
import io.github.raghavsatyadev.jobfinder.ui.components.animateCountFrom
import io.github.raghavsatyadev.jobfinder.ui.fake.SampleData
import io.github.raghavsatyadev.jobfinder.ui.platform.FilePicker
import io.github.raghavsatyadev.jobfinder.ui.resume.PdfOutcome
import io.github.raghavsatyadev.jobfinder.ui.resume.PdfOutcomeText
import io.github.raghavsatyadev.jobfinder.ui.resume.makeAndSavePdf
import io.github.raghavsatyadev.jobfinder.ui.theme.AppMotion
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import io.github.raghavsatyadev.jobfinder.ui.theme.animationsEnabled
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.getKoin
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * Inlined resume fix plan panel for [jobId]. Keeping the ViewModel mounted outside the
 * [AnimatedVisibility] ensures hiding/collapsing the panel never cancels the AI request or drops
 * its server-side progress updates.
 */
@Composable
fun ResumeImproveInline(
  jobId: Long,
  expanded: Boolean,
  onHide: () -> Unit,
  onStateChange: (ImprovementState?) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val viewModel =
    koinViewModel<ResumeImproveViewModel>(key = "improve-$jobId") { parametersOf(jobId) }
  val state by viewModel.state.collectAsStateWithLifecycle()
  LaunchedEffect(state.status?.state) { onStateChange(state.status?.state) }
  val koin = getKoin()
  val picker = remember(koin) { koin.getOrNull<FilePicker>() }
  val pdfs = remember(koin) { koin.getOrNull<ResumePdfRepository>() }
  var pdfBusy by remember { mutableStateOf(false) }
  var pdfOutcome by remember { mutableStateOf<PdfOutcome?>(null) }
  @Suppress("DEPRECATION") val clipboard = LocalClipboardManager.current
  val scope = rememberCoroutineScope()
  ResumeImproveInlineContent(
    state = state,
    expanded = expanded,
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
    onHide = onHide,
    modifier = modifier,
  )
}

/** Stateless inline resume fix plan panel for [ResumeImproveInline] and previews. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ResumeImproveInlineContent(
  state: ResumeImproveUiState,
  expanded: Boolean,
  onEvent: (ResumeImproveEvent) -> Unit,
  onCopy: () -> Unit,
  onSave: () -> Unit,
  onHide: () -> Unit,
  /** Saves the resume as a PDF fitted to the job; `null` hides the button. */
  onSavePdf: (() -> Unit)? = null,
  pdfBusy: Boolean = false,
  pdfOutcome: PdfOutcome? = null,
  modifier: Modifier = Modifier,
) {
  val animate = animationsEnabled()
  val isQueued = state.status?.state == ImprovementState.QUEUED
  val plan = state.status?.improvement?.takeIf { state.status.state == ImprovementState.READY }
  val buttonShapes = ButtonDefaults.shapes(shape = RoundedCornerShape(12.dp))
  val buttonPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
  AnimatedVisibility(
    visible = expanded,
    enter =
      if (animate) {
        expandVertically(AppMotion.containerSpec()) + fadeIn(AppMotion.effectsSpec())
      } else {
        fadeIn(snap())
      },
    exit =
      if (animate) {
        shrinkVertically(AppMotion.effectsSpec()) + fadeOut(AppMotion.effectsSpec())
      } else {
        fadeOut(snap())
      },
  ) {
    Surface(
      shape = MaterialTheme.shapes.medium,
      color = MaterialTheme.colorScheme.surfaceContainer,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
      modifier = modifier.fillMaxWidth(),
    ) {
      Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            vectorResource(Res.drawable.ic_auto_awesome_filled),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
          Text(
            stringResource(Res.string.improve_title),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).semantics { heading() },
          )
          TextButton(
            onClick = onHide,
            shapes = buttonShapes,
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
          ) {
            Text(
              stringResource(Res.string.interview_prep_hide),
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
        if (isQueued) {
          Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                vectorResource(Res.drawable.ic_hourglass_top_filled),
                contentDescription = null,
                modifier = Modifier.size(13.dp),
              )
              Text(
                stringResource(Res.string.interview_prep_running),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }
        }
        when {
          state.loadFailed -> Muted(stringResource(Res.string.improve_load_failed))
          state.status == null -> LuminousReasoningStrip()
          state.status.state == ImprovementState.NO_REVIEW ->
            Muted(stringResource(Res.string.improve_no_review))
          state.status.state == ImprovementState.QUEUED -> {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Muted(stringResource(Res.string.improve_queued))
              LuminousReasoningStrip()
            }
          }
          state.status.state == ImprovementState.FAILED ->
            Muted(
              stringResource(
                if (state.status.busy) Res.string.improve_busy else Res.string.improve_failed
              )
            )
          plan != null && plan.edits.isEmpty() -> Muted(stringResource(Res.string.improve_none))
          plan != null -> {
            // Rises from today's match to the one with the ticked fixes, and rolls on each tick.
            val projected = animateCountFrom(plan.baseMatch, plan.projectedMatch(state.taken))
            Text(
              stringResource(Res.string.improve_match, plan.baseMatch, projected),
              style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
            )
            Muted(stringResource(Res.string.improve_hint))
            plan.edits.forEach { edit ->
              EditCard(edit, edit.id in state.taken) {
                onEvent(ResumeImproveEvent.Toggle(edit.id))
              }
            }
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              FilledTonalButton(
                onClick = onCopy,
                enabled = !state.working && state.taken.isNotEmpty(),
                shapes = buttonShapes,
                contentPadding = buttonPadding,
              ) {
                Icon(
                  vectorResource(Res.drawable.ic_content_copy_filled),
                  null,
                  Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(stringResource(Res.string.improve_copy))
              }
              OutlinedButton(
                onClick = onSave,
                enabled = !state.working,
                shapes = buttonShapes,
                contentPadding = buttonPadding,
              ) {
                Text(stringResource(Res.string.improve_save))
              }
              if (onSavePdf != null) {
                OutlinedButton(
                  onClick = onSavePdf,
                  enabled = !state.working && !pdfBusy,
                  shapes = buttonShapes,
                  contentPadding = buttonPadding,
                ) {
                  Text(stringResource(Res.string.pdf_save_job))
                }
              }
              OutlinedButton(
                onClick = { onEvent(ResumeImproveEvent.Write) },
                enabled = !state.working,
                shapes = buttonShapes,
                contentPadding = buttonPadding,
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
            shapes = buttonShapes,
            contentPadding = buttonPadding,
          ) {
            Text(stringResource(Res.string.improve_write_again))
          }
        }
      }
    }
  }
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

@Preview(name = "Improve Light", widthDp = 480, showBackground = true)
@Composable
private fun ResumeImproveLightPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    ResumeImproveInlineContent(
      state =
        ResumeImproveUiState(
          status = ImprovementStatus(ImprovementState.READY, PREVIEW_IMPROVEMENT),
          taken = setOf(1),
        ),
      expanded = true,
      onEvent = {},
      onCopy = {},
      onSave = {},
      onHide = {},
      onSavePdf = {},
    )
  }
}

@Preview(
  name = "Improve Dark",
  widthDp = 480,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun ResumeImproveDarkPreview() {
  PreviewHost(darkTheme = true, fillMaxSize = false) {
    ResumeImproveInlineContent(
      state =
        ResumeImproveUiState(
          status = ImprovementStatus(ImprovementState.READY, PREVIEW_IMPROVEMENT),
          taken = setOf(1),
        ),
      expanded = true,
      onEvent = {},
      onCopy = {},
      onSave = {},
      onHide = {},
      onSavePdf = {},
    )
  }
}

@Preview(name = "Improve Queued", widthDp = 412, showBackground = true)
@Composable
private fun ResumeImproveQueuedPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    ResumeImproveInlineContent(
      state = ResumeImproveUiState(status = ImprovementStatus(ImprovementState.QUEUED)),
      expanded = true,
      onEvent = {},
      onCopy = {},
      onSave = {},
      onHide = {},
    )
  }
}

/** Whether this app can ask for fix plans. */
@Composable
fun resumeImproveAvailable(): Boolean {
  val koin = getKoin()
  return remember(koin) { koin.getOrNull<ResumeImproveRepository>() != null }
}
