package io.github.raghavsatyadev.jobfinder.ui.update

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.appkit.updater.AppUpdateState
import io.github.raghavsatyadev.appkit.updater.AppUpdates
import io.github.raghavsatyadev.appkit.updater.ui.UpdateDialog
import io.github.raghavsatyadev.appkit.updater.ui.UpdateStrings
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.common_cancel
import io.github.raghavsatyadev.jobfinder.resources.common_close
import io.github.raghavsatyadev.jobfinder.resources.common_retry
import io.github.raghavsatyadev.jobfinder.resources.settings_section_updates
import io.github.raghavsatyadev.jobfinder.resources.update_available_title
import io.github.raghavsatyadev.jobfinder.resources.update_checking
import io.github.raghavsatyadev.jobfinder.resources.update_current_version
import io.github.raghavsatyadev.jobfinder.resources.update_downloading
import io.github.raghavsatyadev.jobfinder.resources.update_failed_text
import io.github.raghavsatyadev.jobfinder.resources.update_failed_title
import io.github.raghavsatyadev.jobfinder.resources.update_install
import io.github.raghavsatyadev.jobfinder.resources.update_later
import io.github.raghavsatyadev.jobfinder.resources.update_notes_title
import io.github.raghavsatyadev.jobfinder.resources.update_permission_text
import io.github.raghavsatyadev.jobfinder.resources.update_permission_title
import io.github.raghavsatyadev.jobfinder.resources.update_up_to_date_text
import io.github.raghavsatyadev.jobfinder.resources.update_up_to_date_title
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/**
 * The self-updater over the whole app: checks once on start (the updater throttles it to once a
 * day) and shows AppKit's update dialog, in JobFinder's own words, for whatever [updates] is doing.
 */
@Composable
fun AppUpdatePrompt(updates: AppUpdates) {
  LaunchedEffect(updates) { updates.check(manual = false) }
  UpdateDialog(updates = updates, strings = jobFinderUpdateStrings())
}

/** AppKit's [UpdateStrings] from JobFinder's translatable `strings_update.xml`. */
@Composable
fun jobFinderUpdateStrings(): UpdateStrings {
  val upToDate = template(Res.string.update_up_to_date_text)
  val available = template(Res.string.update_available_title)
  val downloading = template(Res.string.update_downloading)
  val current = template(Res.string.update_current_version)
  return UpdateStrings(
    checkingTitle = stringResource(Res.string.update_checking),
    upToDateTitle = stringResource(Res.string.update_up_to_date_title),
    upToDateBody = upToDate,
    availableTitle = available,
    releaseNotesLabel = stringResource(Res.string.update_notes_title),
    downloadingTitle = downloading,
    permissionTitle = stringResource(Res.string.update_permission_title),
    permissionBody = stringResource(Res.string.update_permission_text),
    failedTitle = stringResource(Res.string.update_failed_title),
    failedBody = stringResource(Res.string.update_failed_text),
    install = stringResource(Res.string.update_install),
    retry = stringResource(Res.string.common_retry),
    later = stringResource(Res.string.update_later),
    close = stringResource(Res.string.common_close),
    cancel = stringResource(Res.string.common_cancel),
    settingsTitle = stringResource(Res.string.settings_section_updates),
    settingsSubtitle = current,
    settingsChecking = stringResource(Res.string.update_checking),
  )
}

/** A one-argument (`%1$s`) string as a formatter, for the [UpdateStrings] lambdas. */
@Composable
private fun template(res: StringResource): (String) -> String {
  val raw = stringResource(res)
  return { value -> raw.replace("%1\$s", value) }
}

@Composable
private fun PreviewDialog(state: AppUpdateState) {
  UpdateDialog(
    state = state,
    onInstall = {},
    onRetry = {},
    onDismiss = {},
    strings = jobFinderUpdateStrings(),
  )
}

private val previewAvailable =
  AppUpdateState.Available(
    version = "0.0.64",
    notes = "## What's new\n- Faster job sync\n- Fixed the resume picker on tablets",
  )

@Preview(name = "Update Available Light", showBackground = true)
@Composable
private fun AppUpdateAvailableLightPreview() {
  PreviewHost(darkTheme = false) { PreviewDialog(previewAvailable) }
}

@Preview(
  name = "Update Available Dark",
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun AppUpdateAvailableDarkPreview() {
  PreviewHost(darkTheme = true) { PreviewDialog(previewAvailable) }
}

@Preview(name = "Update Downloading", showBackground = true)
@Composable
private fun AppUpdateDownloadingPreview() {
  PreviewHost(darkTheme = false) { PreviewDialog(AppUpdateState.Downloading("0.0.64", 0.42f)) }
}

@Preview(name = "Update Needs Permission", showBackground = true)
@Composable
private fun AppUpdatePermissionPreview() {
  PreviewHost(darkTheme = false) { PreviewDialog(AppUpdateState.NeedsPermission("0.0.64")) }
}

@Preview(name = "Update Up To Date", showBackground = true)
@Composable
private fun AppUpdateUpToDatePreview() {
  PreviewHost(darkTheme = false) { PreviewDialog(AppUpdateState.UpToDate("0.0.63")) }
}

@Preview(name = "Update Failed", showBackground = true)
@Composable
private fun AppUpdateFailedPreview() {
  PreviewHost(darkTheme = false) { PreviewDialog(AppUpdateState.Failed()) }
}
