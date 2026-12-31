package io.github.raghavsatyadev.jobfinder.desktop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sun.jna.Platform
import io.github.raghavsatyadev.appkit.database.DatabaseKeyStoreException
import io.github.raghavsatyadev.appkit.energy.EnergyButton
import io.github.raghavsatyadev.appkit.energy.EnergyDialog
import io.github.raghavsatyadev.appkit.energy.EnergyGhostButton
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.appkit.energy.EnergyOpenRing
import io.github.raghavsatyadev.appkit.energy.StageLight
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.common_cancel
import io.github.raghavsatyadev.jobfinder.resources.common_retry
import io.github.raghavsatyadev.jobfinder.resources.database_opening
import io.github.raghavsatyadev.jobfinder.resources.database_opening_keyring
import io.github.raghavsatyadev.jobfinder.resources.database_start_empty
import io.github.raghavsatyadev.jobfinder.resources.database_start_empty_text
import io.github.raghavsatyadev.jobfinder.resources.database_start_empty_title
import io.github.raghavsatyadev.jobfinder.ui.theme.AppTheme
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

/** A normal start opens the database faster than this, and then shows no progress at all. */
private const val PROGRESS_DELAY_MS = 500L

/**
 * Shown at desktop startup while the database opens, and when it cannot (see [DatabaseStartup]).
 * [onStartEmpty] is offered only for a missing key, and asks first.
 */
@Composable
internal fun DatabaseUnlockScreen(
  state: DatabaseState,
  onRetry: () -> Unit,
  onStartEmpty: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    StageLight(hue = { EnergyHue.Cobalt }, gain = { 0.28f })
    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
      Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
      ) {
        when (state) {
          DatabaseState.Ready -> Unit
          DatabaseState.Opening -> OpeningProgress()
          is DatabaseState.Failed -> FailedContent(state.reason, onRetry, onStartEmpty)
        }
      }
    }
  }
}

@Composable
private fun OpeningProgress() {
  val preview = LocalInspectionMode.current
  var visible by remember { mutableStateOf(preview) }
  LaunchedEffect(Unit) {
    delay(PROGRESS_DELAY_MS)
    visible = true
  }
  if (!visible) return
  EnergyOpenRing(size = 44.dp, strokeWidth = 4.dp)
  Message(
    stringResource(
      if (Platform.isLinux()) Res.string.database_opening_keyring else Res.string.database_opening
    )
  )
}

@Composable
private fun FailedContent(
  reason: DatabaseKeyStoreException.Reason?,
  onRetry: () -> Unit,
  onStartEmpty: () -> Unit,
) {
  var confirming by remember { mutableStateOf(false) }
  Message(stringResource(databaseMessage(reason)))
  EnergyButton(onClick = onRetry) { Text(stringResource(Res.string.common_retry)) }
  if (reason == DatabaseKeyStoreException.Reason.KEY_MISSING) {
    EnergyGhostButton(onClick = { confirming = true }, hue = EnergyHue.Coral) {
      Text(stringResource(Res.string.database_start_empty))
    }
  }
  if (confirming) {
    EnergyDialog(
      onDismissRequest = { confirming = false },
      hue = EnergyHue.Coral,
      title = { Text(stringResource(Res.string.database_start_empty_title)) },
      text = { Text(stringResource(Res.string.database_start_empty_text)) },
      confirmButton = {
        EnergyButton(
          onClick = {
            confirming = false
            onStartEmpty()
          },
          hue = EnergyHue.Coral,
        ) {
          Text(stringResource(Res.string.database_start_empty))
        }
      },
      dismissButton = {
        EnergyGhostButton(onClick = { confirming = false }) {
          Text(stringResource(Res.string.common_cancel))
        }
      },
    )
  }
}

@Composable
private fun Message(text: String) {
  Text(
    text,
    modifier = Modifier.widthIn(max = 480.dp),
    style = MaterialTheme.typography.bodyLarge,
    textAlign = TextAlign.Center,
  )
}

@Preview(name = "Opening, light")
@Composable
private fun DatabaseOpeningPreview() {
  AppTheme(darkTheme = false) {
    DatabaseUnlockScreen(DatabaseState.Opening, onRetry = {}, onStartEmpty = {})
  }
}

@Preview(name = "Locked keyring, light")
@Composable
private fun DatabaseLockedPreview() {
  AppTheme(darkTheme = false) {
    DatabaseUnlockScreen(
      DatabaseState.Failed(DatabaseKeyStoreException.Reason.LOCKED),
      onRetry = {},
      onStartEmpty = {},
    )
  }
}

@Preview(name = "Missing key, dark")
@Composable
private fun DatabaseKeyMissingPreview() {
  AppTheme(darkTheme = true) {
    DatabaseUnlockScreen(
      DatabaseState.Failed(DatabaseKeyStoreException.Reason.KEY_MISSING),
      onRetry = {},
      onStartEmpty = {},
    )
  }
}
