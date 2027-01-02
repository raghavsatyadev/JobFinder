package io.github.raghavsatyadev.jobfinder.ui.jobs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import io.github.raghavsatyadev.appkit.energy.EnergyButton
import io.github.raghavsatyadev.appkit.energy.EnergyDialog
import io.github.raghavsatyadev.appkit.energy.EnergyGhostButton
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.appkit.energy.EnergyOpenRing
import io.github.raghavsatyadev.appkit.energy.EnergyTextField
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.common_cancel
import io.github.raghavsatyadev.jobfinder.resources.ic_flag
import io.github.raghavsatyadev.jobfinder.resources.jobs_report
import io.github.raghavsatyadev.jobfinder.resources.jobs_report_checking
import io.github.raghavsatyadev.jobfinder.resources.jobs_report_close
import io.github.raghavsatyadev.jobfinder.resources.jobs_report_failed
import io.github.raghavsatyadev.jobfinder.resources.jobs_report_hint
import io.github.raghavsatyadev.jobfinder.resources.jobs_report_move_anyway
import io.github.raghavsatyadev.jobfinder.resources.jobs_report_note
import io.github.raghavsatyadev.jobfinder.resources.jobs_report_right
import io.github.raghavsatyadev.jobfinder.resources.jobs_report_send
import io.github.raghavsatyadev.jobfinder.resources.jobs_report_wrong
import io.github.raghavsatyadev.jobfinder.shared.model.JobReportResult
import io.github.raghavsatyadev.jobfinder.ui.components.LocalComputerOffline
import io.github.raghavsatyadev.jobfinder.ui.components.OfflineNote
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

/** The note, then the AI's answer: right (the job moved to Filtered out) or wrong (why it fits). */
@Composable
fun ReportDialog(report: ReportUi, onEvent: (JobDetailEvent) -> Unit) {
  val result = report.result
  val offline = LocalComputerOffline.current
  EnergyDialog(
    modifier = Modifier.padding(horizontal = 16.dp).widthIn(max = 520.dp).fillMaxWidth(),
    properties = DialogProperties(usePlatformDefaultWidth = false),
    onDismissRequest = { if (!report.checking) onEvent(JobDetailEvent.CloseReport) },
    hue = EnergyHue.Violet,
    icon = { Icon(vectorResource(Res.drawable.ic_flag), null) },
    title = { Text(stringResource(Res.string.jobs_report)) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        when {
          result != null -> {
            Text(
              stringResource(
                if (result.userRight) Res.string.jobs_report_right else Res.string.jobs_report_wrong
              ),
              style = MaterialTheme.typography.titleSmall,
            )
            result.reason?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
          }
          report.checking ->
            Row(verticalAlignment = Alignment.CenterVertically) {
              EnergyOpenRing(size = 32.dp, strokeWidth = 3.dp, hue = EnergyHue.Violet)
              Spacer(Modifier.width(12.dp))
              Text(
                stringResource(Res.string.jobs_report_checking),
                style = MaterialTheme.typography.bodyMedium,
              )
            }
          else -> {
            Text(
              stringResource(Res.string.jobs_report_hint),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            EnergyTextField(
              value = report.note,
              onValueChange = { onEvent(JobDetailEvent.SetReportNote(it)) },
              label = stringResource(Res.string.jobs_report_note),
              singleLine = false,
              minLines = 3,
              maxLines = 5,
              modifier = Modifier.fillMaxWidth(),
            )
            if (report.failed) {
              Text(
                stringResource(Res.string.jobs_report_failed),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
              )
            }
            if (offline) OfflineNote()
          }
        }
      }
    },
    confirmButton = {
      when {
        result != null && !result.userRight ->
          EnergyButton(onClick = { onEvent(JobDetailEvent.MoveAnyway) }, hue = EnergyHue.Coral) {
            Text(stringResource(Res.string.jobs_report_move_anyway))
          }
        result != null ->
          EnergyButton(onClick = { onEvent(JobDetailEvent.CloseReport) }, hue = EnergyHue.Violet) {
            Text(stringResource(Res.string.jobs_report_close))
          }
        else ->
          EnergyButton(
            onClick = { onEvent(JobDetailEvent.SendReport) },
            enabled = !report.checking && !offline,
            hue = EnergyHue.Violet,
          ) {
            Text(stringResource(Res.string.jobs_report_send))
          }
      }
    },
    dismissButton = {
      if (result == null || !result.userRight) {
        EnergyGhostButton(
          onClick = { onEvent(JobDetailEvent.CloseReport) },
          enabled = !report.checking,
        ) {
          Text(
            stringResource(
              if (result != null) Res.string.jobs_report_close else Res.string.common_cancel
            )
          )
        }
      }
    },
  )
}

@Preview(name = "Report Note", widthDp = 412, heightDp = 640, showBackground = true)
@Composable
private fun JobReportDialogNotePreview() {
  PreviewHost(darkTheme = false) {
    ReportDialog(report = ReportUi(note = "I don't want fintech companies."), onEvent = {})
  }
}

@Preview(name = "Report Answer", widthDp = 412, heightDp = 640, showBackground = true)
@Composable
private fun JobReportDialogAnswerPreview() {
  PreviewHost(darkTheme = false) {
    ReportDialog(
      report =
        ReportUi(
          result =
            JobReportResult(
              userRight = false,
              reason =
                "Senior Android role, remote in India, Kotlin: it matches what you asked for.",
            )
        ),
      onEvent = {},
    )
  }
}
