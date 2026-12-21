@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.jobfinder.ui.ghost

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.components.IconTooltip
import io.github.raghavsatyadev.appkit.components.StatusPill
import io.github.raghavsatyadev.appkit.components.StatusTone
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ghost_careers_found
import io.github.raghavsatyadev.jobfinder.resources.ghost_careers_found_as
import io.github.raghavsatyadev.jobfinder.resources.ghost_careers_not_found
import io.github.raghavsatyadev.jobfinder.resources.ghost_careers_unknown
import io.github.raghavsatyadev.jobfinder.resources.ghost_company_never
import io.github.raghavsatyadev.jobfinder.resources.ghost_failed
import io.github.raghavsatyadev.jobfinder.resources.ghost_load_failed
import io.github.raghavsatyadev.jobfinder.resources.ghost_looks_real
import io.github.raghavsatyadev.jobfinder.resources.ghost_no_salary
import io.github.raghavsatyadev.jobfinder.resources.ghost_none
import io.github.raghavsatyadev.jobfinder.resources.ghost_not_on_site
import io.github.raghavsatyadev.jobfinder.resources.ghost_old
import io.github.raghavsatyadev.jobfinder.resources.ghost_open_board
import io.github.raghavsatyadev.jobfinder.resources.ghost_open_job
import io.github.raghavsatyadev.jobfinder.resources.ghost_possible
import io.github.raghavsatyadev.jobfinder.resources.ghost_queued
import io.github.raghavsatyadev.jobfinder.resources.ghost_reposted
import io.github.raghavsatyadev.jobfinder.resources.ghost_retry
import io.github.raghavsatyadev.jobfinder.resources.ghost_some_signs
import io.github.raghavsatyadev.jobfinder.resources.ghost_unavailable
import io.github.raghavsatyadev.jobfinder.resources.ghost_vague
import io.github.raghavsatyadev.jobfinder.resources.ic_check_circle_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_help_outline
import io.github.raghavsatyadev.jobfinder.resources.ic_open_in_new
import io.github.raghavsatyadev.jobfinder.resources.ic_warning_amber_filled
import io.github.raghavsatyadev.jobfinder.resources.offline_later
import io.github.raghavsatyadev.jobfinder.shared.model.CareersCheck
import io.github.raghavsatyadev.jobfinder.shared.model.CareersHost
import io.github.raghavsatyadev.jobfinder.shared.model.CareersResult
import io.github.raghavsatyadev.jobfinder.shared.model.GhostCheck
import io.github.raghavsatyadev.jobfinder.shared.model.GhostSignal
import io.github.raghavsatyadev.jobfinder.shared.model.GhostStatus
import io.github.raghavsatyadev.jobfinder.shared.model.InsightsState
import io.github.raghavsatyadev.jobfinder.ui.components.LocalComputerOffline
import io.github.raghavsatyadev.jobfinder.ui.components.WavyProgress
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

/**
 * The job detail's ghost-job check: a verdict, its reasons, and whether the company's own careers
 * site lists the job.
 */
@Composable
fun GhostSection(status: GhostStatus?, loadFailed: Boolean, now: Long, onRetry: () -> Unit) {
  val check = status?.check
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    when {
      loadFailed && LocalComputerOffline.current -> Muted(stringResource(Res.string.offline_later))
      loadFailed -> Retry(stringResource(Res.string.ghost_load_failed), onRetry)
      status == null -> WavyProgress()
      else -> {
        check?.let {
          Verdict(status, it)
          SelectionContainer { Signals(it, now) }
        }
        when (status.state) {
          InsightsState.QUEUED -> {
            Muted(stringResource(Res.string.ghost_queued))
            WavyProgress()
          }
          InsightsState.FAILED -> Retry(stringResource(Res.string.ghost_failed), onRetry)
          InsightsState.UNAVAILABLE ->
            if (check?.careers == null) Muted(stringResource(Res.string.ghost_unavailable))
          InsightsState.READY -> Unit
        }
        check?.careers?.let { Careers(it) }
      }
    }
  }
}

private const val PREVIEW_NOW = 1_760_000_000_000L
private const val PREVIEW_DAY = 86_400_000L

@Preview(name = "Light", widthDp = 480, showBackground = true)
@Composable
private fun GhostSectionLightPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) { SampleGhostSections() }
}

@Preview(
  name = "Dark",
  widthDp = 480,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun GhostSectionDarkPreview() {
  PreviewHost(darkTheme = true, fillMaxSize = false) { SampleGhostSections() }
}

@Composable
private fun SampleGhostSections() {
  Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
    GhostSection(
      status =
        GhostStatus(
          InsightsState.READY,
          GhostCheck(
            listOf(
              GhostSignal.Reposted(3, PREVIEW_NOW - 52 * PREVIEW_DAY),
              GhostSignal.OldPosting(52),
              GhostSignal.NoSalary,
              GhostSignal.NotOnCareersSite,
            ),
            CareersCheck(
              CareersResult.NOT_FOUND,
              CareersHost.GREENHOUSE,
              "https://job-boards.greenhouse.io/acme",
              openJobs = 42,
              checkedAt = PREVIEW_NOW,
            ),
          ),
        ),
      loadFailed = false,
      now = PREVIEW_NOW,
      onRetry = {},
    )
    GhostSection(
      status =
        GhostStatus(
          InsightsState.READY,
          GhostCheck(
            emptyList(),
            CareersCheck(
              CareersResult.FOUND,
              CareersHost.LEVER,
              "https://jobs.lever.co/northwind",
              "https://jobs.lever.co/northwind/1",
              matchedTitle = "Senior Android Engineer (Kotlin)",
              openJobs = 12,
              checkedAt = PREVIEW_NOW,
            ),
          ),
        ),
      loadFailed = false,
      now = PREVIEW_NOW,
      onRetry = {},
    )
  }
}

@Composable
private fun Verdict(status: GhostStatus, check: GhostCheck) {
  when {
    check.possibleGhost ->
      StatusPill(stringResource(Res.string.ghost_possible), StatusTone.Negative)
    check.signals.isNotEmpty() ->
      StatusPill(stringResource(Res.string.ghost_some_signs), StatusTone.Neutral)
    check.careers?.result == CareersResult.FOUND || status.state == InsightsState.READY ->
      StatusPill(stringResource(Res.string.ghost_looks_real), StatusTone.Positive)
  }
}

@Composable
private fun Signals(check: GhostCheck, now: Long) {
  if (check.signals.isEmpty()) {
    Muted(stringResource(Res.string.ghost_none))
    return
  }
  // The careers line below says it, and a repost already gives the days.
  val reposted = check.signals.any { it is GhostSignal.Reposted }
  val shown =
    check.signals.filterNot {
      it is GhostSignal.NotOnCareersSite || (reposted && it is GhostSignal.OldPosting)
    }
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    shown.forEach { signal ->
      val text =
        when (signal) {
          is GhostSignal.Reposted ->
            stringResource(
              Res.string.ghost_reposted,
              signal.times,
              ((now - signal.firstSeen) / DAY_MS).toInt(),
            )
          is GhostSignal.OldPosting -> stringResource(Res.string.ghost_old, signal.days)
          GhostSignal.NoSalary -> stringResource(Res.string.ghost_no_salary)
          GhostSignal.VagueText -> stringResource(Res.string.ghost_vague)
          GhostSignal.NotOnCareersSite -> stringResource(Res.string.ghost_not_on_site)
          is GhostSignal.CompanyNeverOnOwnSite ->
            stringResource(Res.string.ghost_company_never, signal.jobs)
        }
      Line(
        vectorResource(Res.drawable.ic_warning_amber_filled),
        MaterialTheme.colorScheme.error,
        text,
      )
    }
  }
}

@Composable
private fun Careers(careers: CareersCheck) {
  val host = careers.host?.label.orEmpty()
  when (careers.result) {
    CareersResult.FOUND ->
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Line(
            vectorResource(Res.drawable.ic_check_circle_filled),
            MaterialTheme.colorScheme.primary,
            stringResource(Res.string.ghost_careers_found, host),
            Modifier.weight(1f),
          )
          (careers.jobUrl ?: careers.boardUrl)?.let {
            Open(it, stringResource(Res.string.ghost_open_job))
          }
        }
        careers.matchedTitle?.let { Muted(stringResource(Res.string.ghost_careers_found_as, it)) }
      }
    CareersResult.NOT_FOUND ->
      Row(verticalAlignment = Alignment.CenterVertically) {
        Line(
          vectorResource(Res.drawable.ic_warning_amber_filled),
          MaterialTheme.colorScheme.error,
          stringResource(Res.string.ghost_careers_not_found, careers.openJobs ?: 0, host),
          Modifier.weight(1f),
        )
        careers.boardUrl?.let { Open(it, stringResource(Res.string.ghost_open_board)) }
      }
    CareersResult.UNKNOWN ->
      Line(
        vectorResource(Res.drawable.ic_help_outline),
        MaterialTheme.colorScheme.onSurfaceVariant,
        stringResource(Res.string.ghost_careers_unknown),
      )
  }
}

@Composable
private fun Line(icon: ImageVector, tint: Color, text: String, modifier: Modifier = Modifier) {
  Row(
    modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
    Text(text, style = MaterialTheme.typography.bodyMedium)
  }
}

@Composable
private fun Open(url: String, label: String) {
  val uriHandler = LocalUriHandler.current
  IconTooltip(label) {
    IconButton(
      onClick = { runCatching { uriHandler.openUri(url) } },
      shapes = IconButtonDefaults.shapes(),
    ) {
      Icon(vectorResource(Res.drawable.ic_open_in_new), label)
    }
  }
}

@Composable
private fun Muted(text: String) {
  Text(
    text,
    style = MaterialTheme.typography.bodyMedium,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
  )
}

@Composable
private fun Retry(text: String, onRetry: () -> Unit) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Muted(text)
    FilledTonalButton(onClick = onRetry, shapes = ButtonDefaults.shapes()) {
      Text(stringResource(Res.string.ghost_retry))
    }
  }
}

private const val DAY_MS = 86_400_000L
