package io.github.raghavsatyadev.jobfinder.ui.pairing

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.energy.AuroraShape
import io.github.raghavsatyadev.appkit.energy.EnergyButton
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.appkit.energy.EnergyOpenRing
import io.github.raghavsatyadev.appkit.energy.EnergySecondaryButton
import io.github.raghavsatyadev.appkit.energy.EnergySectionHeader
import io.github.raghavsatyadev.appkit.energy.EnergyTextField
import io.github.raghavsatyadev.appkit.energy.GlassPanel
import io.github.raghavsatyadev.appkit.energy.aurora
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ic_computer_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_error_outline_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_link_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_qr_code_scanner_filled
import io.github.raghavsatyadev.jobfinder.resources.pairing_approval_cancel
import io.github.raghavsatyadev.jobfinder.resources.pairing_approval_code_description
import io.github.raghavsatyadev.jobfinder.resources.pairing_approval_sending
import io.github.raghavsatyadev.jobfinder.resources.pairing_approval_text
import io.github.raghavsatyadev.jobfinder.resources.pairing_approval_title
import io.github.raghavsatyadev.jobfinder.resources.pairing_contacting
import io.github.raghavsatyadev.jobfinder.resources.pairing_error_address
import io.github.raghavsatyadev.jobfinder.resources.pairing_error_busy
import io.github.raghavsatyadev.jobfinder.resources.pairing_error_code
import io.github.raghavsatyadev.jobfinder.resources.pairing_error_denied
import io.github.raghavsatyadev.jobfinder.resources.pairing_error_expired
import io.github.raghavsatyadev.jobfinder.resources.pairing_error_silent
import io.github.raghavsatyadev.jobfinder.resources.pairing_error_unreachable
import io.github.raghavsatyadev.jobfinder.resources.pairing_found_hint
import io.github.raghavsatyadev.jobfinder.resources.pairing_found_new
import io.github.raghavsatyadev.jobfinder.resources.pairing_found_saved
import io.github.raghavsatyadev.jobfinder.resources.pairing_found_searching
import io.github.raghavsatyadev.jobfinder.resources.pairing_found_title
import io.github.raghavsatyadev.jobfinder.resources.pairing_in_progress
import io.github.raghavsatyadev.jobfinder.resources.pairing_manual_hint
import io.github.raghavsatyadev.jobfinder.resources.pairing_manual_label
import io.github.raghavsatyadev.jobfinder.resources.pairing_manual_submit
import io.github.raghavsatyadev.jobfinder.resources.pairing_manual_title
import io.github.raghavsatyadev.jobfinder.resources.pairing_saved_switch
import io.github.raghavsatyadev.jobfinder.resources.pairing_saved_title
import io.github.raghavsatyadev.jobfinder.resources.pairing_scan
import io.github.raghavsatyadev.jobfinder.resources.pairing_scan_failed
import io.github.raghavsatyadev.jobfinder.ui.components.LuminousLockOnSurface
import io.github.raghavsatyadev.jobfinder.ui.platform.PairingError
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

private const val CODE_GROUP = 3

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    EnergySectionHeader(title = title)
    GlassPanel(shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) { content() }
  }
}

@Composable
private fun ComputerRow(
  name: String,
  detail: String,
  enabled: Boolean,
  testTag: String,
  onClick: () -> Unit,
) {
  ListItem(
    headlineContent = { Text(name) },
    supportingContent = { Text(detail) },
    leadingContent = {
      Icon(vectorResource(Res.drawable.ic_computer_filled), contentDescription = null)
    },
    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
    modifier =
      Modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick).testTag(testTag),
  )
}

@Composable
internal fun FoundSection(state: PairingUiState, onEvent: (PairingUiEvent) -> Unit) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    SectionCard(stringResource(Res.string.pairing_found_title)) {
      Column {
        state.found.forEach { computer ->
          val status =
            stringResource(
              if (computer.savedKey != null) Res.string.pairing_found_saved
              else Res.string.pairing_found_new
            )
          ComputerRow(
            computer.name,
            "$status · ${computer.address}",
            enabled = !state.busy,
            testTag = "found-computer",
          ) {
            onEvent(PairingUiEvent.PickFound(computer))
          }
        }
        Row(
          Modifier.fillMaxWidth().padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          EnergyOpenRing(size = 24.dp, strokeWidth = 2.5.dp, hue = EnergyHue.Cobalt)
          Text(
            stringResource(Res.string.pairing_found_searching),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
    Text(
      stringResource(Res.string.pairing_found_hint),
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
internal fun SavedSection(state: PairingUiState, onEvent: (PairingUiEvent) -> Unit) {
  SectionCard(stringResource(Res.string.pairing_saved_title)) {
    Column {
      val hint = stringResource(Res.string.pairing_saved_switch)
      state.saved.forEach { computer ->
        ComputerRow(
          computer.label,
          if (computer.name != null) "$hint · ${computer.address}" else hint,
          enabled = !state.busy,
          testTag = "saved-computer",
        ) {
          onEvent(PairingUiEvent.PickSaved(computer.key))
        }
      }
    }
  }
}

@Composable
internal fun ManualSection(state: PairingUiState, onEvent: (PairingUiEvent) -> Unit) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    EnergySectionHeader(title = stringResource(Res.string.pairing_manual_title))
    EnergyTextField(
      value = state.code,
      onValueChange = { onEvent(PairingUiEvent.CodeChanged(it)) },
      label = stringResource(Res.string.pairing_manual_label),
      supportingText = stringResource(Res.string.pairing_manual_hint),
      enabled = !state.busy,
      singleLine = false,
      maxLines = 4,
      keyboardOptions =
        KeyboardOptions(
          autoCorrectEnabled = false,
          keyboardType = KeyboardType.Uri,
          imeAction = ImeAction.Done,
        ),
      keyboardActions = KeyboardActions(onDone = { onEvent(PairingUiEvent.Submit) }),
      modifier = Modifier.fillMaxWidth(),
    )
    EnergyButton(
      onClick = { onEvent(PairingUiEvent.Submit) },
      enabled = state.canSubmit,
      modifier = Modifier.align(Alignment.End),
    ) {
      Icon(
        vectorResource(Res.drawable.ic_link_filled),
        contentDescription = null,
        modifier = Modifier.size(18.dp),
      )
      Spacer(Modifier.width(8.dp))
      Text(stringResource(Res.string.pairing_manual_submit))
    }
  }
}

@Composable
internal fun ScanButton(state: PairingUiState, onEvent: (PairingUiEvent) -> Unit) {
  LuminousLockOnSurface(
    onClick = { onEvent(PairingUiEvent.Scan) },
    enabled = !state.busy,
  ) {
    Row(
      modifier = Modifier.align(Alignment.Center),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        vectorResource(Res.drawable.ic_qr_code_scanner_filled),
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(22.dp),
      )
      Text(
        stringResource(Res.string.pairing_scan),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

/** The request waiting on the computer, with the code the user compares there. */
@Composable
internal fun ApprovalCard(approval: PendingApproval, onCancel: () -> Unit) {
  val auroraTime = remember { mutableFloatStateOf(0f) }
  GlassPanel(
    shape = MaterialTheme.shapes.extraLarge,
    hue = EnergyHue.Cobalt,
    glow = { 0.42f },
    modifier =
      Modifier.fillMaxWidth()
        .aurora(hue = { EnergyHue.Cobalt }, shape = AuroraShape.ARC, time = auroraTime)
        .semantics { liveRegion = LiveRegionMode.Polite },
  ) {
    Column(
      Modifier.fillMaxWidth().padding(24.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        stringResource(Res.string.pairing_approval_title, approval.computer),
        style = MaterialTheme.typography.titleLarge,
        textAlign = TextAlign.Center,
        modifier = Modifier.semantics { heading() },
      )
      val code = approval.code
      if (code == null) {
        EnergyOpenRing(size = 42.dp, strokeWidth = 3.5.dp, hue = EnergyHue.Cobalt)
        Text(stringResource(Res.string.pairing_approval_sending))
      } else {
        Text(
          stringResource(Res.string.pairing_approval_text),
          style = MaterialTheme.typography.bodyLarge,
          textAlign = TextAlign.Center,
        )
        val description = stringResource(Res.string.pairing_approval_code_description, code)
        Text(
          code.chunked(CODE_GROUP).joinToString(" "),
          style = MaterialTheme.typography.displayMedium,
          fontFamily = FontFamily.Monospace,
          modifier = Modifier.semantics { contentDescription = description },
        )
        EnergyOpenRing(size = 36.dp, strokeWidth = 3.dp, hue = EnergyHue.Cobalt)
      }
      EnergySecondaryButton(onClick = onCancel) {
        Text(stringResource(Res.string.pairing_approval_cancel))
      }
    }
  }
}

/** The check in progress, or why the last attempt failed. Read out when it changes. */
@Composable
internal fun Status(state: PairingUiState) {
  val message =
    when {
      state.busy -> null
      state.scanFailed -> Res.string.pairing_scan_failed
      else ->
        when (state.error) {
          PairingError.NOT_A_PAIRING_CODE -> Res.string.pairing_error_code
          PairingError.NOT_A_LAN_ADDRESS -> Res.string.pairing_error_address
          PairingError.DESKTOP_DID_NOT_ANSWER -> Res.string.pairing_error_unreachable
          PairingError.DENIED -> Res.string.pairing_error_denied
          PairingError.EXPIRED -> Res.string.pairing_error_expired
          PairingError.BUSY -> Res.string.pairing_error_busy
          null -> return
        }
    }
  Row(
    Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    val contacting = state.approval?.computer
    val silent = state.silentComputer
    if (message == null) {
      EnergyOpenRing(size = 32.dp, strokeWidth = 3.dp, hue = EnergyHue.Cobalt)
      Text(
        if (contacting != null) stringResource(Res.string.pairing_contacting, contacting)
        else stringResource(Res.string.pairing_in_progress),
        style = MaterialTheme.typography.bodyLarge,
      )
    } else {
      Icon(
        vectorResource(Res.drawable.ic_error_outline_filled),
        null,
        tint = MaterialTheme.colorScheme.error,
      )
      Text(
        if (silent != null && message == Res.string.pairing_error_unreachable)
          stringResource(Res.string.pairing_error_silent, silent)
        else stringResource(message),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.error,
      )
    }
  }
}
