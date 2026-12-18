package io.github.raghavsatyadev.jobfinder.ui.ats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.common_close
import io.github.raghavsatyadev.jobfinder.resources.interview_prep_failed
import io.github.raghavsatyadev.jobfinder.resources.interview_prep_gap_scripts
import io.github.raghavsatyadev.jobfinder.resources.interview_prep_hint
import io.github.raghavsatyadev.jobfinder.resources.interview_prep_keywords
import io.github.raghavsatyadev.jobfinder.resources.interview_prep_load_failed
import io.github.raghavsatyadev.jobfinder.resources.interview_prep_no_review
import io.github.raghavsatyadev.jobfinder.resources.interview_prep_now
import io.github.raghavsatyadev.jobfinder.resources.interview_prep_queued
import io.github.raghavsatyadev.jobfinder.resources.interview_prep_talking_points
import io.github.raghavsatyadev.jobfinder.resources.interview_prep_title
import io.github.raghavsatyadev.jobfinder.resources.interview_prep_write_again
import io.github.raghavsatyadev.jobfinder.shared.model.GapCategory
import io.github.raghavsatyadev.jobfinder.shared.model.GapScript
import io.github.raghavsatyadev.jobfinder.shared.model.InterviewPrep
import io.github.raghavsatyadev.jobfinder.shared.model.InterviewPrepState
import io.github.raghavsatyadev.jobfinder.shared.model.InterviewPrepStatus
import io.github.raghavsatyadev.jobfinder.shared.repository.InterviewPrepRepository
import io.github.raghavsatyadev.jobfinder.ui.components.AiReportButton
import io.github.raghavsatyadev.jobfinder.ui.components.LuminousReasoningStrip
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.getKoin
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** Whether the computer is wired to write interview prep. */
@Composable
fun interviewPrepAvailable(): Boolean {
  val koin = getKoin()
  return remember(koin) { koin.getOrNull<InterviewPrepRepository>() != null }
}

/** Opens the on-demand interview prep dialog for [jobId]. */
@Composable
fun InterviewPrepDialog(jobId: Long, onDismiss: () -> Unit) {
  val viewModel =
    koinViewModel<InterviewPrepViewModel>(key = "interview-prep-$jobId") { parametersOf(jobId) }
  val state by viewModel.state.collectAsStateWithLifecycle()
  InterviewPrepContent(state = state, onEvent = viewModel::onEvent, onDismiss = onDismiss)
}

/** Stateless dialog content for [InterviewPrepDialog] and previews. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun InterviewPrepContent(
  state: InterviewPrepUiState,
  onEvent: (InterviewPrepEvent) -> Unit,
  onDismiss: () -> Unit,
) {
  val status = state.status
  AlertDialog(
    modifier = Modifier.padding(horizontal = 16.dp).widthIn(max = 520.dp).fillMaxWidth(),
    properties = DialogProperties(usePlatformDefaultWidth = false),
    onDismissRequest = onDismiss,
    title = { Text(stringResource(Res.string.interview_prep_title)) },
    text = {
      Column(
        Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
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
            status.prep?.let { prep ->
              PrepBody(prep)
              AiReportButton(
                source = "Interview prep",
                excerpt = prep.talkingPoints.joinToString("\n"),
              )
            } ?: LuminousReasoningStrip()
        }
      }
    },
    confirmButton = {
      if (status?.state == InterviewPrepState.READY) {
        FilledTonalButton(
          onClick = { onEvent(InterviewPrepEvent.Write) },
          shapes = ButtonDefaults.shapes(),
        ) {
          Text(stringResource(Res.string.interview_prep_write_again))
        }
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(stringResource(Res.string.common_close)) }
    },
  )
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
    FilledTonalButton(onClick = onWrite, shapes = ButtonDefaults.shapes()) {
      Text(stringResource(Res.string.interview_prep_now))
    }
  }
}

@Composable
private fun PrepBody(prep: InterviewPrep) {
  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    if (prep.talkingPoints.isNotEmpty()) {
      PrepHeading(stringResource(Res.string.interview_prep_talking_points))
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        prep.talkingPoints.forEachIndexed { i, point ->
          Text("${i + 1}. $point", style = MaterialTheme.typography.bodyMedium)
        }
      }
    }
    if (prep.gapScripts.isNotEmpty()) {
      PrepHeading(stringResource(Res.string.interview_prep_gap_scripts))
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        prep.gapScripts.forEach { script ->
          Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                stringResource(script.category.label),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                script.gap,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
              )
              Text(
                script.framing,
                style = MaterialTheme.typography.bodySmall,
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
    style = MaterialTheme.typography.titleSmall,
    fontWeight = FontWeight.SemiBold,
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

@Preview(name = "Interview Prep Light", widthDp = 480, showBackground = true)
@Composable
private fun InterviewPrepLightPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    InterviewPrepContent(
      state =
        InterviewPrepUiState(
          loading = false,
          status = InterviewPrepStatus(InterviewPrepState.READY, samplePrep),
        ),
      onEvent = {},
      onDismiss = {},
    )
  }
}

@Preview(
  name = "Interview Prep Dark",
  widthDp = 480,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun InterviewPrepDarkPreview() {
  PreviewHost(darkTheme = true, fillMaxSize = false) {
    InterviewPrepContent(
      state =
        InterviewPrepUiState(
          loading = false,
          status = InterviewPrepStatus(InterviewPrepState.READY, samplePrep),
        ),
      onEvent = {},
      onDismiss = {},
    )
  }
}
