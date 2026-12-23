@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.jobfinder.ui.onboarding

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.onboarding.OnboardingAnswers
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.doctor_fix_wifi
import io.github.raghavsatyadev.jobfinder.resources.ic_auto_awesome_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_check_circle_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_computer_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_error_outline_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_qr_code_scanner_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_refresh_filled
import io.github.raghavsatyadev.jobfinder.resources.onboarding_phone_back_to_connected
import io.github.raghavsatyadev.jobfinder.resources.onboarding_phone_checking_connection
import io.github.raghavsatyadev.jobfinder.resources.onboarding_phone_connected_title
import io.github.raghavsatyadev.jobfinder.resources.onboarding_phone_connecting
import io.github.raghavsatyadev.jobfinder.resources.onboarding_phone_connection_ok
import io.github.raghavsatyadev.jobfinder.resources.onboarding_phone_connection_waiting
import io.github.raghavsatyadev.jobfinder.resources.onboarding_phone_sample_text
import io.github.raghavsatyadev.jobfinder.resources.onboarding_phone_scan_qr
import io.github.raghavsatyadev.jobfinder.resources.onboarding_phone_switch_computer
import io.github.raghavsatyadev.jobfinder.resources.onboarding_phone_test_connection
import io.github.raghavsatyadev.jobfinder.resources.pairing_approval_cancel
import io.github.raghavsatyadev.jobfinder.resources.pairing_approval_text
import io.github.raghavsatyadev.jobfinder.resources.pairing_found_new
import io.github.raghavsatyadev.jobfinder.resources.pairing_found_saved
import io.github.raghavsatyadev.jobfinder.resources.pairing_found_searching
import io.github.raghavsatyadev.jobfinder.resources.pairing_found_title
import io.github.raghavsatyadev.jobfinder.resources.pairing_manual_hint
import io.github.raghavsatyadev.jobfinder.resources.pairing_manual_label
import io.github.raghavsatyadev.jobfinder.resources.pairing_manual_submit
import io.github.raghavsatyadev.jobfinder.resources.sample_banner_exit
import io.github.raghavsatyadev.jobfinder.resources.sample_entry_button
import io.github.raghavsatyadev.jobfinder.ui.pairing.text
import io.github.raghavsatyadev.jobfinder.ui.platform.DoctorCheck
import io.github.raghavsatyadev.jobfinder.ui.platform.DoctorCheckKind
import io.github.raghavsatyadev.jobfinder.ui.platform.DoctorCheckState
import io.github.raghavsatyadev.jobfinder.ui.platform.DoctorProblem
import io.github.raghavsatyadev.jobfinder.ui.platform.FoundComputer
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

/**
 * Inline phone-to-PC pairing and live connection verification step: discovery, QR scan, manual
 * server address/code, and live [DoctorCheck] status.
 */
@Composable
internal fun PhoneConnectStepBody(
  live: JobFinderOnboardingLiveState,
  answers: OnboardingAnswers,
  onUpdateAnswers: ((OnboardingAnswers) -> OnboardingAnswers) -> Unit,
  actions: JobFinderOnboardingActions,
  modifier: Modifier = Modifier,
) {
  val switching = answers.flag(JobFinderOnboardingKeys.FLAG_SWITCH_COMPUTER)

  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
    if (live.sampleModeActive) {
      SampleModeCard(onExit = actions.onExitSampleMode)
    } else if (live.isPaired && !switching) {
      ConnectedComputerCard(
        live = live,
        actions = actions,
        onSwitch = {
          onUpdateAnswers { it.withFlag(JobFinderOnboardingKeys.FLAG_SWITCH_COMPUTER, true) }
        },
      )
    } else if (!live.approvalCode.isNullOrBlank()) {
      ApprovalPendingCard(code = live.approvalCode, onCancel = actions.onCancelPairing)
    } else {
      DiscoveryAndManualSection(
        live = live,
        answers = answers,
        onUpdateAnswers = onUpdateAnswers,
        actions = actions,
        showCancelSwitch = live.isPaired && switching,
        onCancelSwitch = {
          onUpdateAnswers { it.withFlag(JobFinderOnboardingKeys.FLAG_SWITCH_COMPUTER, false) }
        },
      )
    }
  }
}

/** Sample mode has no pairing; leaving it restarts the app on the pairing screen. */
@Composable
private fun SampleModeCard(onExit: () -> Unit) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerHigh,
    shape = RoundedCornerShape(20.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Text(
        text = stringResource(Res.string.onboarding_phone_sample_text),
        style = MaterialTheme.typography.bodyMedium,
      )
      Button(onClick = onExit, shapes = ButtonDefaults.shapes()) {
        Text(stringResource(Res.string.sample_banner_exit))
      }
    }
  }
}

@Composable
private fun ConnectedComputerCard(
  live: JobFinderOnboardingLiveState,
  actions: JobFinderOnboardingActions,
  onSwitch: () -> Unit,
) {
  val colors = MaterialTheme.colorScheme
  val failedCheck = live.connectionChecks.firstOrNull { it.state == DoctorCheckState.FAILED }
  val checksPassed =
    !live.checkingConnection &&
      ((live.connectionChecks.isNotEmpty() && failedCheck == null) ||
        (live.connectionChecks.isEmpty() && live.phoneConnected))

  Surface(
    color =
      when {
        failedCheck != null -> colors.errorContainer
        checksPassed -> colors.primaryContainer
        else -> colors.surfaceContainerHigh
      },
    contentColor =
      when {
        failedCheck != null -> colors.onErrorContainer
        checksPassed -> colors.onPrimaryContainer
        else -> colors.onSurface
      },
    shape = RoundedCornerShape(20.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        when {
          live.checkingConnection -> LoadingIndicator(Modifier.size(22.dp))
          failedCheck != null ->
            Icon(vectorResource(Res.drawable.ic_error_outline_filled), null, Modifier.size(22.dp))
          else ->
            Icon(vectorResource(Res.drawable.ic_check_circle_filled), null, Modifier.size(22.dp))
        }
        Column(Modifier.weight(1f)) {
          Text(
            text =
              stringResource(
                Res.string.onboarding_phone_connected_title,
                live.pairedComputerLabel ?: live.pairedAddress.orEmpty(),
              ),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
          )
          live.pairedAddress?.let { addr ->
            Text(text = addr, style = MaterialTheme.typography.bodySmall)
          }
        }
      }

      val statusText =
        when {
          live.checkingConnection -> stringResource(Res.string.onboarding_phone_checking_connection)
          failedCheck?.problem != null -> stringResource(failedCheck.problem.text)
          checksPassed -> stringResource(Res.string.onboarding_phone_connection_ok)
          else -> stringResource(Res.string.onboarding_phone_connection_waiting)
        }
      Text(text = statusText, style = MaterialTheme.typography.bodyMedium)
    }
  }

  FlowRow(
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    FilledTonalButton(
      onClick = actions.onCheckPhoneConnection,
      enabled = !live.checkingConnection,
      shapes = ButtonDefaults.shapes(),
    ) {
      Icon(
        vectorResource(Res.drawable.ic_refresh_filled),
        null,
        Modifier.size(ButtonDefaults.IconSize),
      )
      Text(
        stringResource(Res.string.onboarding_phone_test_connection),
        Modifier.padding(start = ButtonDefaults.IconSpacing),
      )
    }
    if (
      failedCheck?.problem == DoctorProblem.WIFI_OFF ||
        failedCheck?.problem == DoctorProblem.OTHER_NETWORK
    ) {
      OutlinedButton(onClick = actions.onOpenWifiSettings, shapes = ButtonDefaults.shapes()) {
        Text(stringResource(Res.string.doctor_fix_wifi))
      }
    }
    OutlinedButton(onClick = onSwitch, shapes = ButtonDefaults.shapes()) {
      Text(stringResource(Res.string.onboarding_phone_switch_computer))
    }
  }
}

@Composable
private fun ApprovalPendingCard(code: String, onCancel: () -> Unit) {
  val colors = MaterialTheme.colorScheme
  Surface(
    color = colors.surfaceContainerHigh,
    shape = RoundedCornerShape(20.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = stringResource(Res.string.pairing_approval_text),
        style = MaterialTheme.typography.bodyMedium,
        color = colors.onSurfaceVariant,
      )
      Text(
        text = code.chunked(3).joinToString(" "),
        style = MaterialTheme.typography.displaySmall,
        fontFamily = FontFamily.Monospace,
        color = colors.primary,
      )
      OutlinedButton(onClick = onCancel, shapes = ButtonDefaults.shapes()) {
        Text(stringResource(Res.string.pairing_approval_cancel))
      }
    }
  }
}

@Composable
private fun DiscoveryAndManualSection(
  live: JobFinderOnboardingLiveState,
  answers: OnboardingAnswers,
  onUpdateAnswers: ((OnboardingAnswers) -> OnboardingAnswers) -> Unit,
  actions: JobFinderOnboardingActions,
  showCancelSwitch: Boolean,
  onCancelSwitch: () -> Unit,
) {
  val colors = MaterialTheme.colorScheme
  val addressText = answers.text(JobFinderOnboardingKeys.TEXT_SERVER_ADDRESS).orEmpty()

  if (showCancelSwitch) {
    TextButton(onClick = onCancelSwitch, shapes = ButtonDefaults.shapes()) {
      Text(stringResource(Res.string.onboarding_phone_back_to_connected))
    }
  }

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(
      text = stringResource(Res.string.pairing_found_title),
      style = MaterialTheme.typography.titleSmall,
      color = colors.onSurfaceVariant,
    )
    Card(
      colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
      shape = RoundedCornerShape(20.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      live.foundComputers.forEachIndexed { index, computer ->
        if (index > 0) HorizontalDivider(Modifier.padding(horizontal = 16.dp))
        val badge =
          stringResource(
            if (computer.savedKey != null) Res.string.pairing_found_saved
            else Res.string.pairing_found_new
          )
        ListItem(
          headlineContent = { Text(computer.name) },
          supportingContent = { Text("$badge · ${computer.address}") },
          leadingContent = {
            Icon(vectorResource(Res.drawable.ic_computer_filled), contentDescription = null)
          },
          colors = ListItemDefaults.colors(containerColor = Color.Transparent),
          modifier =
            Modifier.clickable(enabled = !live.pairingBusy, role = Role.Button) {
              actions.onPairDiscovered(computer)
            },
        )
      }
      Row(
        Modifier.fillMaxWidth().padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        LoadingIndicator(Modifier.size(28.dp))
        Text(
          text = stringResource(Res.string.pairing_found_searching),
          style = MaterialTheme.typography.bodyMedium,
          color = colors.onSurfaceVariant,
        )
      }
    }
  }

  FilledTonalButton(
    onClick = actions.onScanQr,
    enabled = !live.pairingBusy,
    shapes = ButtonDefaults.shapes(),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Icon(
      vectorResource(Res.drawable.ic_qr_code_scanner_filled),
      null,
      Modifier.size(ButtonDefaults.IconSize),
    )
    Text(
      stringResource(Res.string.onboarding_phone_scan_qr),
      Modifier.padding(start = ButtonDefaults.IconSpacing),
    )
  }

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    OutlinedTextField(
      value = addressText,
      onValueChange = { value ->
        onUpdateAnswers { it.withText(JobFinderOnboardingKeys.TEXT_SERVER_ADDRESS, value) }
      },
      label = { Text(stringResource(Res.string.pairing_manual_label)) },
      placeholder = { Text("192.168.1.20:47821") },
      supportingText = { Text(stringResource(Res.string.pairing_manual_hint)) },
      singleLine = true,
      enabled = !live.pairingBusy,
      shape = RoundedCornerShape(16.dp),
      keyboardOptions =
        KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done),
      keyboardActions =
        KeyboardActions(
          onDone = {
            if (addressText.isNotBlank() && !live.pairingBusy) {
              actions.onPairAddress(addressText.trim())
            }
          }
        ),
      modifier = Modifier.fillMaxWidth(),
    )

    live.pairingError?.let { error ->
      Text(text = error, style = MaterialTheme.typography.bodyMedium, color = colors.error)
    }

    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Button(
        onClick = { actions.onPairAddress(addressText.trim()) },
        enabled = addressText.isNotBlank() && !live.pairingBusy,
        shapes = ButtonDefaults.shapes(),
      ) {
        Text(
          stringResource(
            if (live.pairingBusy) Res.string.onboarding_phone_connecting
            else Res.string.pairing_manual_submit
          )
        )
      }

      if (live.canStartSampleMode) {
        OutlinedButton(onClick = actions.onStartSampleMode, shapes = ButtonDefaults.shapes()) {
          Icon(
            vectorResource(Res.drawable.ic_auto_awesome_filled),
            null,
            Modifier.size(ButtonDefaults.IconSize),
          )
          Text(
            stringResource(Res.string.sample_entry_button),
            Modifier.padding(start = ButtonDefaults.IconSpacing),
          )
        }
      }
    }
  }
}

@Preview(name = "Phone Connect Unpaired Light", widthDp = 412, showBackground = true)
@Composable
private fun PhoneConnectUnpairedLightPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    PhoneConnectStepBody(
      live =
        JobFinderOnboardingLiveState(
          isPhone = true,
          isDesktop = false,
          foundComputers =
            listOf(FoundComputer("1", "WORKSTATION", "192.168.1.20:47821", savedKey = null)),
          canStartSampleMode = true,
        ),
      answers = OnboardingAnswers(),
      onUpdateAnswers = {},
      actions = JobFinderOnboardingActions(),
      modifier = Modifier.padding(16.dp),
    )
  }
}

@Preview(name = "Phone Connect Sample Mode Light", widthDp = 412, showBackground = true)
@Composable
private fun PhoneConnectSampleModeLightPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    PhoneConnectStepBody(
      live =
        JobFinderOnboardingLiveState(isPhone = true, isDesktop = false, sampleModeActive = true),
      answers = OnboardingAnswers(),
      onUpdateAnswers = {},
      actions = JobFinderOnboardingActions(),
      modifier = Modifier.padding(16.dp),
    )
  }
}

@Preview(
  name = "Phone Connect Connected Dark",
  widthDp = 412,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun PhoneConnectConnectedDarkPreview() {
  PreviewHost(darkTheme = true, fillMaxSize = false) {
    PhoneConnectStepBody(
      live =
        JobFinderOnboardingLiveState(
          isPhone = true,
          isDesktop = false,
          pairedComputerLabel = "WORKSTATION",
          pairedAddress = "192.168.1.20:47821",
          phoneConnected = true,
          connectionChecks =
            DoctorCheckKind.entries.map { DoctorCheck(it, DoctorCheckState.PASSED) },
        ),
      answers = OnboardingAnswers(),
      onUpdateAnswers = {},
      actions = JobFinderOnboardingActions(),
      modifier = Modifier.padding(16.dp),
    )
  }
}
