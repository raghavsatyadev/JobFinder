package io.github.raghavsatyadev.jobfinder.ui.ats

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.snap
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ic_auto_awesome_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_hourglass_top_filled
import io.github.raghavsatyadev.jobfinder.resources.interview_prep_failed
import io.github.raghavsatyadev.jobfinder.resources.interview_prep_gap_scripts
import io.github.raghavsatyadev.jobfinder.resources.interview_prep_hide
import io.github.raghavsatyadev.jobfinder.resources.interview_prep_hint
import io.github.raghavsatyadev.jobfinder.resources.interview_prep_keywords
import io.github.raghavsatyadev.jobfinder.resources.interview_prep_load_failed
import io.github.raghavsatyadev.jobfinder.resources.interview_prep_no_review
import io.github.raghavsatyadev.jobfinder.resources.interview_prep_now
import io.github.raghavsatyadev.jobfinder.resources.interview_prep_queued
import io.github.raghavsatyadev.jobfinder.resources.interview_prep_running
import io.github.raghavsatyadev.jobfinder.resources.interview_prep_talking_points
import io.github.raghavsatyadev.jobfinder.resources.interview_prep_title
import io.github.raghavsatyadev.jobfinder.resources.interview_prep_write_again
import io.github.raghavsatyadev.jobfinder.shared.model.GapCategory
import io.github.raghavsatyadev.jobfinder.shared.model.GapScript
import io.github.raghavsatyadev.jobfinder.shared.model.InterviewPrep
import io.github.raghavsatyadev.jobfinder.shared.model.InterviewPrepState
import io.github.raghavsatyadev.jobfinder.shared.model.InterviewPrepStatus
import io.github.raghavsatyadev.jobfinder.shared.repository.InterviewPrepRepository
import io.github.raghavsatyadev.jobfinder.ui.components.LuminousReasoningStrip
import io.github.raghavsatyadev.jobfinder.ui.theme.AppMotion
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import io.github.raghavsatyadev.jobfinder.ui.theme.animationsEnabled
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.getKoin
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** Whether the computer is wired to write interview prep. */
@Composable
fun interviewPrepAvailable(): Boolean {
  val koin = getKoin()
  return remember(koin) { koin.getOrNull<InterviewPrepRepository>() != null }
}

/**
 * Inlined interview prep panel for [jobId]. Keeping the ViewModel mounted outside the
 * [AnimatedVisibility] ensures hiding/collapsing the panel never cancels the AI request or drops
 * its server-side progress updates.
 */
@Composable
fun InterviewPrepInline(
  jobId: Long,
  expanded: Boolean,
  onHide: () -> Unit,
  onStateChange: (InterviewPrepState?) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val viewModel =
    koinViewModel<InterviewPrepViewModel>(key = "interview-prep-$jobId") { parametersOf(jobId) }
  val state by viewModel.state.collectAsStateWithLifecycle()
  LaunchedEffect(state.status?.state) { onStateChange(state.status?.state) }
  InterviewPrepInlineContent(
    state = state,
    expanded = expanded,
    onEvent = viewModel::onEvent,
    onHide = onHide,
    modifier = modifier,
  )
}

/** Stateless inline interview prep panel for [InterviewPrepInline] and previews. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun InterviewPrepInlineContent(
  state: InterviewPrepUiState,
  expanded: Boolean,
  onEvent: (InterviewPrepEvent) -> Unit,
  onHide: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val animate = animationsEnabled()
  val isQueued = state.status?.state == InterviewPrepState.QUEUED
  val isReady = state.status?.state == InterviewPrepState.READY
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
            stringResource(Res.string.interview_prep_title),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).semantics { heading() },
          )
          TextButton(
            onClick = onHide,
            shapes = ButtonDefaults.shapes(shape = RoundedCornerShape(12.dp)),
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
        PrepStateBody(state = state, onEvent = onEvent)
        // Below the text: beside the title it leaves no room for it on a narrow phone.
        if (isReady) {
          FilledTonalButton(
            onClick = { onEvent(InterviewPrepEvent.Write) },
            shapes = ButtonDefaults.shapes(shape = RoundedCornerShape(12.dp)),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
          ) {
            Text(
              stringResource(Res.string.interview_prep_write_again),
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun PrepStateBody(state: InterviewPrepUiState, onEvent: (InterviewPrepEvent) -> Unit) {
  val status = state.status
  when {
    state.loadFailed ->
      PrepNotice(stringResource(Res.string.interview_prep_load_failed)) {
        onEvent(InterviewPrepEvent.Write)
      }
    state.loading || status == null -> LuminousReasoningStrip()
    status.state == InterviewPrepState.NO_REVIEW ->
      Text(
        stringResource(Res.string.interview_prep_no_review),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    status.state == InterviewPrepState.NONE ->
      PrepNotice(stringResource(Res.string.interview_prep_hint)) {
        onEvent(InterviewPrepEvent.Write)
      }
    status.state == InterviewPrepState.QUEUED -> {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          stringResource(Res.string.interview_prep_queued),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LuminousReasoningStrip()
      }
    }
    status.state == InterviewPrepState.FAILED ->
      PrepNotice(stringResource(Res.string.interview_prep_failed)) {
        onEvent(InterviewPrepEvent.Write)
      }
    status.state == InterviewPrepState.READY ->
      status.prep?.let { SelectionContainer { PrepBody(it) } } ?: LuminousReasoningStrip()
  }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PrepNotice(text: String, onWrite: () -> Unit) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(
      text,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    FilledTonalButton(
      onClick = onWrite,
      shapes = ButtonDefaults.shapes(shape = RoundedCornerShape(12.dp)),
    ) {
      Text(stringResource(Res.string.interview_prep_now))
    }
  }
}

@Composable
private fun PrepBody(prep: InterviewPrep) {
  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    if (prep.talkingPoints.isNotEmpty()) {
      PrepHeading(stringResource(Res.string.interview_prep_talking_points))
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        prep.talkingPoints.forEachIndexed { i, point ->
          Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = MaterialTheme.colorScheme.primaryContainer,
              contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.padding(top = 1.dp).size(22.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  "${i + 1}",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
            Text(
              point,
              style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }
    if (prep.gapScripts.isNotEmpty()) {
      PrepHeading(stringResource(Res.string.interview_prep_gap_scripts))
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        val last = prep.gapScripts.lastIndex
        prep.gapScripts.forEachIndexed { index, script ->
          val topRadius = if (index == 0) 16.dp else 4.dp
          val bottomRadius = if (index == last) 16.dp else 4.dp
          Surface(
            shape =
              RoundedCornerShape(
                topStart = topRadius,
                topEnd = topRadius,
                bottomStart = bottomRadius,
                bottomEnd = bottomRadius,
              ),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                stringResource(script.category.label),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                script.gap,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
              )
              Text(
                script.framing,
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    }
    if (prep.keywordsToWeave.isNotEmpty()) {
      PrepHeading(stringResource(Res.string.interview_prep_keywords))
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        prep.keywordsToWeave.forEach { kw ->
          Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
          ) {
            Text(
              kw,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Medium,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun PrepHeading(text: String) {
  Text(
    text,
    style = MaterialTheme.typography.labelLarge,
    fontWeight = FontWeight.SemiBold,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    modifier = Modifier.semantics { heading() },
  )
}

private val samplePrep =
  InterviewPrep(
    jobId = 1L,
    talkingPoints =
      listOf(
        "Lead with the Compose Multiplatform architecture shipping Android + Desktop from shared Kotlin.",
        "Highlight reducing cold startup time and keeping offline cache sync deterministic.",
      ),
    gapScripts =
      listOf(
        GapScript(
          category = GapCategory.SKILL,
          gap = "No GraphQL listed on resume",
          framing =
            "I have designed typed Ktor/REST contracts with strict serialization and pagination; picking up GraphQL queries and fragments maps directly to those patterns.",
        )
      ),
    keywordsToWeave = listOf("Compose Multiplatform", "Ktor", "Coroutines", "Offline-first"),
    createdAt = 0L,
  )

@Preview(name = "Interview Prep Inline Light", widthDp = 480, showBackground = true)
@Composable
private fun InterviewPrepInlineLightPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    InterviewPrepInlineContent(
      state =
        InterviewPrepUiState(
          loading = false,
          status = InterviewPrepStatus(InterviewPrepState.READY, samplePrep),
        ),
      expanded = true,
      onEvent = {},
      onHide = {},
      modifier = Modifier.padding(12.dp),
    )
  }
}

@Preview(
  name = "Interview Prep Inline Dark",
  widthDp = 480,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun InterviewPrepInlineDarkPreview() {
  PreviewHost(darkTheme = true, fillMaxSize = false) {
    InterviewPrepInlineContent(
      state =
        InterviewPrepUiState(
          loading = false,
          status = InterviewPrepStatus(InterviewPrepState.QUEUED),
        ),
      expanded = true,
      onEvent = {},
      onHide = {},
      modifier = Modifier.padding(12.dp),
    )
  }
}
