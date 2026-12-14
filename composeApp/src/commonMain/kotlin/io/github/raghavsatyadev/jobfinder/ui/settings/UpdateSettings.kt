@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.jobfinder.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ic_refresh_filled
import io.github.raghavsatyadev.jobfinder.resources.update_check_now
import io.github.raghavsatyadev.jobfinder.resources.update_current_version
import io.github.raghavsatyadev.jobfinder.resources.update_hint
import io.github.raghavsatyadev.jobfinder.ui.platform.AppUpdates
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.koinInject

/**
 * Settings → Updates, in builds that update themselves from GitHub. The result shows in the app's
 * update dialog (`AppUpdatePrompt`).
 */
@Composable
fun UpdateSettings() {
  val updates = koinInject<AppUpdates>()
  UpdateSettingsContent(updates.currentVersion, onCheck = { updates.check(manual = true) })
}

/** The stateless body of [UpdateSettings]. */
@Composable
fun UpdateSettingsContent(currentVersion: String, onCheck: () -> Unit) {
  Column(
    Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Text(
      stringResource(Res.string.update_current_version, currentVersion),
      style = MaterialTheme.typography.titleMedium,
    )
    Text(
      stringResource(Res.string.update_hint),
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    FilledTonalButton(onClick = onCheck, shapes = ButtonDefaults.shapes()) {
      Icon(
        vectorResource(Res.drawable.ic_refresh_filled),
        contentDescription = null,
        modifier = Modifier.size(ButtonDefaults.IconSize),
      )
      Spacer(Modifier.size(ButtonDefaults.IconSpacing))
      Text(stringResource(Res.string.update_check_now))
    }
  }
}

@Preview(name = "Updates Light", showBackground = true)
@Composable
private fun UpdateSettingsLightPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    UpdateSettingsContent(currentVersion = "0.0.63", onCheck = {})
  }
}

@Preview(
  name = "Updates Dark",
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun UpdateSettingsDarkPreview() {
  PreviewHost(darkTheme = true, fillMaxSize = false) {
    UpdateSettingsContent(currentVersion = "0.0.63", onCheck = {})
  }
}
