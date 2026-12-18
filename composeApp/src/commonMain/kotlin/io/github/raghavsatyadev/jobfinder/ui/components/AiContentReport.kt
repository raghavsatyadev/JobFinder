@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.jobfinder.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ai_report
import io.github.raghavsatyadev.jobfinder.resources.ai_report_failed
import io.github.raghavsatyadev.jobfinder.resources.ai_report_hint
import io.github.raghavsatyadev.jobfinder.resources.ai_report_note
import io.github.raghavsatyadev.jobfinder.resources.ai_report_offensive
import io.github.raghavsatyadev.jobfinder.resources.ai_report_other
import io.github.raghavsatyadev.jobfinder.resources.ai_report_send
import io.github.raghavsatyadev.jobfinder.resources.ai_report_wrong
import io.github.raghavsatyadev.jobfinder.resources.common_cancel
import io.github.raghavsatyadev.jobfinder.resources.ic_flag
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import io.ktor.http.encodeURLParameter
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

/** Where reports go: the developer address shown on the store listing. */
private const val REPORT_EMAIL = "raghavsatyadev@gmail.com"

/** Long `mailto:` addresses are cut off by some mail apps. */
private const val MAX_EXCERPT = 800
private const val MAX_NOTE = 500

private enum class AiReportReason(val label: StringResource) {
  OFFENSIVE(Res.string.ai_report_offensive),
  WRONG(Res.string.ai_report_wrong),
  OTHER(Res.string.ai_report_other),
}

/**
 * Flags AI-written text to the developer. There is no developer server, so the report is an email
 * the user checks and sends. [source] names the feature, [excerpt] is the text on screen.
 */
@Composable
fun AiReportButton(source: String, excerpt: String, modifier: Modifier = Modifier) {
  var open by rememberSaveable { mutableStateOf(false) }
  var reason by rememberSaveable { mutableStateOf(AiReportReason.OFFENSIVE) }
  var note by rememberSaveable { mutableStateOf("") }
  var failed by rememberSaveable { mutableStateOf(false) }
  val uriHandler = LocalUriHandler.current
  TextButton(
    onClick = {
      failed = false
      open = true
    },
    shapes = ButtonDefaults.shapes(),
    modifier = modifier,
  ) {
    Icon(vectorResource(Res.drawable.ic_flag), null, Modifier.size(ButtonDefaults.IconSize))
    Spacer(Modifier.size(ButtonDefaults.IconSpacing))
    Text(stringResource(Res.string.ai_report))
  }
  if (open) {
    AiReportDialog(
      reason = reason,
      onReason = { reason = it },
      note = note,
      onNote = { note = it.take(MAX_NOTE) },
      failed = failed,
      onSend = {
        runCatching { uriHandler.openUri(reportMail(source, reason, note, excerpt)) }
          .onSuccess {
            open = false
            note = ""
          }
          .onFailure { failed = true }
      },
      onDismiss = { open = false },
    )
  }
}

private fun reportMail(
  source: String,
  reason: AiReportReason,
  note: String,
  excerpt: String,
): String {
  val subject = "JobFinder AI content report"
  val body =
    "Reason: ${reason.name.lowercase()}\nFeature: $source\nDetails: ${note.trim()}\n\n" +
      "AI text:\n${excerpt.take(MAX_EXCERPT)}"
  return "mailto:$REPORT_EMAIL?subject=${subject.encodeURLParameter()}" +
    "&body=${body.encodeURLParameter()}"
}

@Composable
private fun AiReportDialog(
  reason: AiReportReason,
  onReason: (AiReportReason) -> Unit,
  note: String,
  onNote: (String) -> Unit,
  failed: Boolean,
  onSend: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    modifier = Modifier.padding(horizontal = 16.dp).widthIn(max = 520.dp).fillMaxWidth(),
    properties = DialogProperties(usePlatformDefaultWidth = false),
    onDismissRequest = onDismiss,
    icon = { Icon(vectorResource(Res.drawable.ic_flag), null) },
    title = { Text(stringResource(Res.string.ai_report)) },
    text = {
      Column(
        Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          stringResource(Res.string.ai_report_hint),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          AiReportReason.entries.forEach {
            FilterChip(
              selected = it == reason,
              onClick = { onReason(it) },
              label = { Text(stringResource(it.label)) },
            )
          }
        }
        OutlinedTextField(
          value = note,
          onValueChange = onNote,
          label = { Text(stringResource(Res.string.ai_report_note)) },
          minLines = 2,
          maxLines = 5,
          modifier = Modifier.fillMaxWidth(),
        )
        if (failed) {
          Text(
            stringResource(Res.string.ai_report_failed, REPORT_EMAIL),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
          )
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onSend) { Text(stringResource(Res.string.ai_report_send)) }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(stringResource(Res.string.common_cancel)) }
    },
  )
}

@Preview(name = "AI Report", widthDp = 412, heightDp = 640, showBackground = true)
@Composable
private fun AiReportDialogPreview() {
  PreviewHost(darkTheme = false) {
    AiReportDialog(
      reason = AiReportReason.WRONG,
      onReason = {},
      note = "It says the job is remote. It is not.",
      onNote = {},
      failed = false,
      onSend = {},
      onDismiss = {},
    )
  }
}
