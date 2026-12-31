package io.github.raghavsatyadev.jobfinder.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.raghavsatyadev.appkit.energy.EnergyButton
import io.github.raghavsatyadev.appkit.energy.EnergyDialog
import io.github.raghavsatyadev.appkit.energy.EnergyGhostButton
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ai_problem_expired
import io.github.raghavsatyadev.jobfinder.resources.ai_problem_failing
import io.github.raghavsatyadev.jobfinder.resources.ai_problem_paused
import io.github.raghavsatyadev.jobfinder.resources.ai_problem_refused
import io.github.raghavsatyadev.jobfinder.resources.ai_problems_dismiss
import io.github.raghavsatyadev.jobfinder.resources.ai_problems_hint
import io.github.raghavsatyadev.jobfinder.resources.ai_problems_mute
import io.github.raghavsatyadev.jobfinder.resources.ai_problems_open_settings
import io.github.raghavsatyadev.jobfinder.resources.ai_problems_title
import io.github.raghavsatyadev.jobfinder.shared.model.AiProblem
import io.github.raghavsatyadev.jobfinder.shared.model.AiProblemKind
import io.github.raghavsatyadev.jobfinder.ui.fake.SampleData
import io.github.raghavsatyadev.jobfinder.ui.platform.AiProblems
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import kotlin.time.Clock
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

/** What is wrong with a model, and how long no work tries it. */
@Composable
internal fun aiProblemText(problem: AiProblem, currentTimeMillis: Long = now()): String {
  val what =
    when (problem.kind) {
      AiProblemKind.KEY_REFUSED -> stringResource(Res.string.ai_problem_refused, problem.name)
      AiProblemKind.KEY_EXPIRED -> stringResource(Res.string.ai_problem_expired, problem.name)
      AiProblemKind.FAILING ->
        stringResource(
          Res.string.ai_problem_failing,
          problem.name,
          problem.detail,
          problem.failures,
        )
    }
  val left = problem.pausedUntil - currentTimeMillis
  if (left <= 0) return what
  val hours = ((left + HOUR_MS - 1) / HOUR_MS).toInt()
  return what + " " + stringResource(Res.string.ai_problem_paused, hours)
}

/** A model's problem under its row in Settings. */
@Composable
internal fun AiProblemLine(problem: AiProblem) {
  Text(
    aiProblemText(problem),
    style = MaterialTheme.typography.bodySmall,
    color = MaterialTheme.colorScheme.error,
  )
}

/**
 * The warning over the main window when a model has a new problem. Each problem shows once; one
 * paused in an earlier run of the app is not shown again. "Mute for a day" hides all of them until
 * the same time tomorrow.
 */
@Composable
fun AiProblemsWarning(source: AiProblems, onOpenSettings: () -> Unit) {
  val problems by source.problems.collectAsStateWithLifecycle()
  val mutedUntil by source.mutedUntil.collectAsStateWithLifecycle()
  var seen by remember { mutableStateOf(emptySet<String>()) }
  // Read the time again each minute, so the warning comes back when a mute ends.
  val current by
    produceState(now()) {
      while (true) {
        delay(MINUTE_MS)
        value = now()
      }
    }
  val fresh = problems.filter { !it.carriedOver && id(it) !in seen }
  if (fresh.isEmpty() || current < mutedUntil) return
  fun close() {
    seen = seen + fresh.map(::id)
  }
  AiProblemsWarningDialog(
    problems = fresh,
    now = current,
    onOpenSettings = {
      close()
      onOpenSettings()
    },
    onMute = {
      close()
      source.muteForDay()
    },
    onDismiss = ::close,
  )
}

/** Stateless AI problems warning dialog, for [AiProblemsWarning] and previews. */
@Composable
fun AiProblemsWarningDialog(
  problems: List<AiProblem>,
  now: Long,
  onOpenSettings: () -> Unit,
  onMute: () -> Unit,
  onDismiss: () -> Unit,
) {
  EnergyDialog(
    modifier = Modifier.padding(horizontal = 16.dp).widthIn(max = 520.dp).fillMaxWidth(),
    properties = DialogProperties(usePlatformDefaultWidth = false),
    onDismissRequest = onDismiss,
    hue = EnergyHue.Gold,
    title = { Text(stringResource(Res.string.ai_problems_title)) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        problems.forEach {
          Text(aiProblemText(it, now), style = MaterialTheme.typography.bodyMedium)
        }
        Text(
          stringResource(Res.string.ai_problems_hint),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    },
    confirmButton = {
      EnergyButton(onClick = onOpenSettings, hue = EnergyHue.Gold) {
        Text(stringResource(Res.string.ai_problems_open_settings))
      }
    },
    dismissButton = {
      Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        EnergyGhostButton(onClick = onMute) {
          Text(stringResource(Res.string.ai_problems_mute))
        }
        EnergyGhostButton(onClick = onDismiss) {
          Text(stringResource(Res.string.ai_problems_dismiss))
        }
      }
    },
  )
}

@Preview(name = "AI Problems Light", widthDp = 412, heightDp = 480, showBackground = true)
@Composable
private fun AiProblemsWarningLightPreview() {
  PreviewHost(darkTheme = false) {
    AiProblemsWarningDialog(
      problems =
        listOf(
          AiProblem(
            routeId = "g",
            name = "Groq",
            kind = AiProblemKind.KEY_EXPIRED,
            pausedUntil = SampleData.NOW + 4 * 3_600_000L,
          )
        ),
      now = SampleData.NOW,
      onOpenSettings = {},
      onMute = {},
      onDismiss = {},
    )
  }
}

@Preview(
  name = "AI Problems Dark",
  widthDp = 412,
  heightDp = 480,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun AiProblemsWarningDarkPreview() {
  PreviewHost(darkTheme = true) {
    AiProblemsWarningDialog(
      problems =
        listOf(
          AiProblem(
            routeId = "g",
            name = "Groq",
            kind = AiProblemKind.FAILING,
            detail = "429 Too Many Requests",
            failures = 3,
            pausedUntil = SampleData.NOW + 2 * 3_600_000L,
          )
        ),
      now = SampleData.NOW,
      onOpenSettings = {},
      onMute = {},
      onDismiss = {},
    )
  }
}

private fun id(problem: AiProblem) = "${problem.routeId}/${problem.kind}/${problem.pausedUntil}"

private fun now() = Clock.System.now().toEpochMilliseconds()

private const val MINUTE_MS = 60_000L
private const val HOUR_MS = 60 * MINUTE_MS
