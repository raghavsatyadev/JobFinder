package io.github.raghavsatyadev.jobfinder.ui.pairing

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ic_settings_backup_restore_filled
import io.github.raghavsatyadev.jobfinder.resources.restore_request_allow
import io.github.raghavsatyadev.jobfinder.resources.restore_request_deny
import io.github.raghavsatyadev.jobfinder.resources.restore_request_text
import io.github.raghavsatyadev.jobfinder.resources.restore_request_title
import io.github.raghavsatyadev.jobfinder.shared.model.BackupManifest
import io.github.raghavsatyadev.jobfinder.ui.fake.SampleData
import io.github.raghavsatyadev.jobfinder.ui.settings.isoDate
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

/**
 * Asks the user to allow a phone's request to replace everything here with its backup. Only the two
 * buttons answer it; unanswered, it expires as refused.
 */
@Composable
fun RestoreApprovalDialog(
  /** What the phone's backup holds. */
  manifest: BackupManifest,
  onAllow: () -> Unit,
  onDeny: () -> Unit,
) {
  val m = manifest
  AlertDialog(
    modifier = Modifier.padding(horizontal = 16.dp).widthIn(max = 520.dp).fillMaxWidth(),
    properties = DialogProperties(usePlatformDefaultWidth = false),
    onDismissRequest = {},
    icon = {
      Icon(
        vectorResource(Res.drawable.ic_settings_backup_restore_filled),
        contentDescription = null,
      )
    },
    title = { Text(stringResource(Res.string.restore_request_title)) },
    text = {
      Text(
        stringResource(
          Res.string.restore_request_text,
          m.jobs,
          m.searches,
          m.notes,
          isoDate(m.exportedAt),
        )
      )
    },
    confirmButton = {
      Button(
        onClick = onAllow,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.error,
            contentColor = MaterialTheme.colorScheme.onError,
          ),
      ) {
        Text(stringResource(Res.string.restore_request_allow))
      }
    },
    dismissButton = {
      TextButton(onClick = onDeny) { Text(stringResource(Res.string.restore_request_deny)) }
    },
  )
}

@Preview(name = "Desktop Restore Dialog", widthDp = 412, heightDp = 480, showBackground = true)
@Composable
private fun RestoreApprovalDialogPreview() {
  PreviewHost(darkTheme = false) {
    RestoreApprovalDialog(
      manifest = BackupManifest(exportedAt = SampleData.NOW, searches = 4, jobs = 128, notes = 9),
      onAllow = {},
      onDeny = {},
    )
  }
}
