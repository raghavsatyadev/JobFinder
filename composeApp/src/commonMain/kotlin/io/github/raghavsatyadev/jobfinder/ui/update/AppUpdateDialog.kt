@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.jobfinder.ui.update

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mikepenz.markdown.m3.Markdown
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.common_cancel
import io.github.raghavsatyadev.jobfinder.resources.common_close
import io.github.raghavsatyadev.jobfinder.resources.common_retry
import io.github.raghavsatyadev.jobfinder.resources.ic_check_circle_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_download_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_error_outline_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_security_filled
import io.github.raghavsatyadev.jobfinder.resources.update_available_text
import io.github.raghavsatyadev.jobfinder.resources.update_available_title
import io.github.raghavsatyadev.jobfinder.resources.update_checking
import io.github.raghavsatyadev.jobfinder.resources.update_downloading
import io.github.raghavsatyadev.jobfinder.resources.update_failed_text
import io.github.raghavsatyadev.jobfinder.resources.update_failed_title
import io.github.raghavsatyadev.jobfinder.resources.update_install
import io.github.raghavsatyadev.jobfinder.resources.update_later
import io.github.raghavsatyadev.jobfinder.resources.update_notes_title
import io.github.raghavsatyadev.jobfinder.resources.update_permission_install
import io.github.raghavsatyadev.jobfinder.resources.update_permission_text
import io.github.raghavsatyadev.jobfinder.resources.update_permission_title
import io.github.raghavsatyadev.jobfinder.resources.update_up_to_date_text
import io.github.raghavsatyadev.jobfinder.resources.update_up_to_date_title
import io.github.raghavsatyadev.jobfinder.ui.platform.AppUpdateState
import io.github.raghavsatyadev.jobfinder.ui.platform.AppUpdates
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

/**
 * The self-updater over the whole app: checks once on start (the updater throttles it to once a
 * day) and shows the dialog for whatever [updates] is doing.
 */
@Composable
fun AppUpdatePrompt(updates: AppUpdates) {
  LaunchedEffect(updates) { updates.check(manual = false) }
  val state by updates.state.collectAsStateWithLifecycle()
  AppUpdateDialog(
    state = state,
    onInstall = updates::install,
    onRetry = { updates.check(manual = true) },
    onDismiss = updates::dismiss,
  )
}

/** The stateless dialog of [AppUpdatePrompt]; [AppUpdateState.Idle] shows nothing. */
@Composable
fun AppUpdateDialog(
  state: AppUpdateState,
  onInstall: () -> Unit,
  onRetry: () -> Unit,
  onDismiss: () -> Unit,
) {
  when (state) {
    AppUpdateState.Idle -> Unit
    AppUpdateState.Checking ->
      UpdateDialog(
        icon = Res.drawable.ic_download_filled,
        title = stringResource(Res.string.update_checking),
        onDismiss = onDismiss,
        dismissLabel = stringResource(Res.string.common_cancel),
      ) {
        LinearProgressIndicator(Modifier.fillMaxWidth())
      }
    is AppUpdateState.UpToDate ->
      UpdateDialog(
        icon = Res.drawable.ic_check_circle_filled,
        title = stringResource(Res.string.update_up_to_date_title),
        onDismiss = onDismiss,
        dismissLabel = stringResource(Res.string.common_close),
      ) {
        BodyText(stringResource(Res.string.update_up_to_date_text, state.version))
      }
    is AppUpdateState.Available ->
      UpdateDialog(
        icon = Res.drawable.ic_download_filled,
        title = stringResource(Res.string.update_available_title, state.version),
        onDismiss = onDismiss,
        dismissLabel = stringResource(Res.string.update_later),
        confirmLabel = stringResource(Res.string.update_install),
        onConfirm = onInstall,
      ) {
        BodyText(stringResource(Res.string.update_available_text))
        if (state.notes.isNotBlank()) ReleaseNotes(state.notes)
      }
    is AppUpdateState.Downloading ->
      UpdateDialog(
        icon = Res.drawable.ic_download_filled,
        title = stringResource(Res.string.update_downloading, state.version),
        onDismiss = onDismiss,
        dismissLabel = stringResource(Res.string.common_cancel),
        // A tap beside the dialog must not drop a download half way.
        dismissOnOutside = false,
      ) {
        val progress = state.progress
        if (progress == null) {
          LinearProgressIndicator(Modifier.fillMaxWidth())
        } else {
          LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
        }
      }
    is AppUpdateState.NeedsPermission ->
      UpdateDialog(
        icon = Res.drawable.ic_security_filled,
        title = stringResource(Res.string.update_permission_title),
        onDismiss = onDismiss,
        dismissLabel = stringResource(Res.string.update_later),
        confirmLabel = stringResource(Res.string.update_permission_install),
        onConfirm = onInstall,
      ) {
        BodyText(stringResource(Res.string.update_permission_text))
      }
    AppUpdateState.Failed ->
      UpdateDialog(
        icon = Res.drawable.ic_error_outline_filled,
        title = stringResource(Res.string.update_failed_title),
        onDismiss = onDismiss,
        dismissLabel = stringResource(Res.string.common_close),
        confirmLabel = stringResource(Res.string.common_retry),
        onConfirm = onRetry,
      ) {
        BodyText(stringResource(Res.string.update_failed_text))
      }
  }
}

@Composable
private fun UpdateDialog(
  icon: DrawableResource,
  title: String,
  onDismiss: () -> Unit,
  dismissLabel: String,
  confirmLabel: String? = null,
  onConfirm: () -> Unit = {},
  dismissOnOutside: Boolean = true,
  body: @Composable () -> Unit,
) {
  AlertDialog(
    onDismissRequest = { if (dismissOnOutside) onDismiss() },
    icon = { Icon(vectorResource(icon), contentDescription = null) },
    title = { Text(title) },
    text = { Column(verticalArrangement = Arrangement.spacedBy(12.dp)) { body() } },
    confirmButton = {
      if (confirmLabel != null) {
        Button(onClick = onConfirm, shapes = ButtonDefaults.shapes()) { Text(confirmLabel) }
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, shapes = ButtonDefaults.shapes()) { Text(dismissLabel) }
    },
  )
}

@Composable
private fun BodyText(text: String) {
  Text(
    text,
    style = MaterialTheme.typography.bodyMedium,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
  )
}

/** The release's notes from GitHub (Markdown), scrolling when long. */
@Composable
private fun ReleaseNotes(notes: String) {
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Text(stringResource(Res.string.update_notes_title), style = MaterialTheme.typography.titleSmall)
    Markdown(
      content = notes.trim(),
      modifier = Modifier.heightIn(max = 240.dp).verticalScroll(rememberScrollState()),
    )
  }
}

private val previewAvailable =
  AppUpdateState.Available(
    version = "0.0.64",
    notes =
      "## What's Changed\n" +
        "* Faster job list on the phone\n" +
        "* Fix the scan schedule after a restart\n" +
        "* Clearer setup steps on Windows",
  )

@Preview(name = "Update Available Light", showBackground = true)
@Composable
private fun AppUpdateAvailableLightPreview() {
  PreviewHost(darkTheme = false) { AppUpdateDialog(previewAvailable, {}, {}, {}) }
}

@Preview(
  name = "Update Available Dark",
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun AppUpdateAvailableDarkPreview() {
  PreviewHost(darkTheme = true) { AppUpdateDialog(previewAvailable, {}, {}, {}) }
}

@Preview(name = "Update Downloading", showBackground = true)
@Composable
private fun AppUpdateDownloadingPreview() {
  PreviewHost(darkTheme = false) {
    AppUpdateDialog(AppUpdateState.Downloading("0.0.64", 0.42f), {}, {}, {})
  }
}

@Preview(name = "Update Needs Permission", showBackground = true)
@Composable
private fun AppUpdatePermissionPreview() {
  PreviewHost(darkTheme = false) {
    AppUpdateDialog(AppUpdateState.NeedsPermission("0.0.64"), {}, {}, {})
  }
}

@Preview(name = "Update Up To Date", showBackground = true)
@Composable
private fun AppUpdateUpToDatePreview() {
  PreviewHost(darkTheme = false) { AppUpdateDialog(AppUpdateState.UpToDate("0.0.63"), {}, {}, {}) }
}

@Preview(name = "Update Failed", showBackground = true)
@Composable
private fun AppUpdateFailedPreview() {
  PreviewHost(darkTheme = false) { AppUpdateDialog(AppUpdateState.Failed, {}, {}, {}) }
}
