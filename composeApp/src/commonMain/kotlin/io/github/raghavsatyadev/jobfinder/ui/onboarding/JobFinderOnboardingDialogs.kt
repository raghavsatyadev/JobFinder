@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)

package io.github.raghavsatyadev.jobfinder.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost

/**
 * In-flow dialog for setting the user's primary target role, location, and work mode right inside
 * onboarding so the first Home screen immediately surfaces relevant matches.
 */
@Composable
internal fun MatchProfileDialog(
  initialRole: String,
  initialLocation: String,
  initialWorkMode: String,
  onSave: (role: String, location: String, workMode: String) -> Unit,
  onDismiss: () -> Unit,
) {
  var role by remember(initialRole) { mutableStateOf(initialRole) }
  var location by remember(initialLocation) { mutableStateOf(initialLocation) }
  var workMode by remember(initialWorkMode) { mutableStateOf(initialWorkMode) }

  val workModes =
    listOf(
      JobFinderOnboardingKeys.WORK_MODE_ANY to "Any",
      JobFinderOnboardingKeys.WORK_MODE_REMOTE to "Remote",
      JobFinderOnboardingKeys.WORK_MODE_HYBRID to "Hybrid",
      JobFinderOnboardingKeys.WORK_MODE_ONSITE to "On-site",
    )

  AlertDialog(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).widthIn(max = 520.dp),
    properties = DialogProperties(usePlatformDefaultWidth = false),
    onDismissRequest = onDismiss,
    title = { Text("Target role & work mode") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
          text = "JobFinder uses this to highlight top matches on your home feed.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
          value = role,
          onValueChange = { role = it },
          label = { Text("Target role or keywords") },
          placeholder = { Text("e.g. Android / Kotlin Engineer") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = location,
          onValueChange = { location = it },
          label = { Text("Preferred location (optional)") },
          placeholder = { Text("e.g. Remote, Bengaluru, Berlin") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "Work mode",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            workModes.forEach { (id, label) ->
              FilterChip(
                selected = workMode == id,
                onClick = { workMode = id },
                label = { Text(label) },
              )
            }
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onSave(role.trim(), location.trim(), workMode) },
        shapes = ButtonDefaults.shapes(),
      ) {
        Text("Save profile")
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

/**
 * In-flow dialog for entering a Desktop JobFinder Server LAN address or pasting a pairing JSON code
 * directly during Phone onboarding.
 */
@Composable
internal fun ManualServerUrlDialog(
  initialValue: String,
  busy: Boolean,
  errorText: String?,
  onConnect: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  var value by remember(initialValue) { mutableStateOf(initialValue) }

  AlertDialog(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).widthIn(max = 520.dp),
    properties = DialogProperties(usePlatformDefaultWidth = false),
    onDismissRequest = { if (!busy) onDismiss() },
    title = { Text("Connect to Desktop Server") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text =
            "Enter your computer's JobFinder LAN address (for example 192.168.1.20:47821) or paste a pairing code from Desktop Settings.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
          value = value,
          onValueChange = { value = it },
          label = { Text("Server address or pairing code") },
          placeholder = { Text("192.168.1.20:47821") },
          singleLine = true,
          enabled = !busy,
          modifier = Modifier.fillMaxWidth(),
        )
        if (!errorText.isNullOrBlank()) {
          Text(
            text = errorText,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onConnect(value.trim()) },
        enabled = value.isNotBlank() && !busy,
        shapes = ButtonDefaults.shapes(),
      ) {
        Text(if (busy) "Connecting…" else "Connect")
      }
    },
    dismissButton = { TextButton(onClick = onDismiss, enabled = !busy) { Text("Cancel") } },
  )
}

@Preview(name = "Match Profile Dialog Light", showBackground = true)
@Composable
private fun MatchProfileDialogLightPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    MatchProfileDialog(
      initialRole = "Senior Android Engineer",
      initialLocation = "Remote",
      initialWorkMode = JobFinderOnboardingKeys.WORK_MODE_REMOTE,
      onSave = { _, _, _ -> },
      onDismiss = {},
    )
  }
}

@Preview(name = "Manual Server Dialog Dark", showBackground = true)
@Composable
private fun ManualServerDialogDarkPreview() {
  PreviewHost(darkTheme = true, fillMaxSize = false) {
    ManualServerUrlDialog(
      initialValue = "192.168.1.20:47821",
      busy = false,
      errorText = null,
      onConnect = {},
      onDismiss = {},
    )
  }
}
