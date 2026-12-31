package io.github.raghavsatyadev.jobfinder.ui.pairing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import io.github.raghavsatyadev.appkit.energy.EnergyButton
import io.github.raghavsatyadev.appkit.energy.EnergyDialog
import io.github.raghavsatyadev.appkit.energy.EnergyGhostButton
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ic_phone_android_filled
import io.github.raghavsatyadev.jobfinder.resources.pairing_request_allow
import io.github.raghavsatyadev.jobfinder.resources.pairing_request_code_label
import io.github.raghavsatyadev.jobfinder.resources.pairing_request_deny
import io.github.raghavsatyadev.jobfinder.resources.pairing_request_text
import io.github.raghavsatyadev.jobfinder.resources.pairing_request_title
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

/**
 * Asks the user to allow or deny a phone's pairing request. The code is shown large so the user can
 * compare it with the phone in their hand. Only the two buttons answer it: a click beside the
 * dialog or Escape must not deny a phone the user meant to allow. Unanswered, it expires.
 */
@Composable
fun PairingApprovalDialog(
  deviceName: String,
  /** The code the phone shows. */
  code: String,
  onAllow: () -> Unit,
  onDeny: () -> Unit,
) {
  val codeLabel = stringResource(Res.string.pairing_request_code_label)
  val spaced = code.chunked(3).joinToString(" ")
  EnergyDialog(
    modifier = Modifier.padding(horizontal = 16.dp).widthIn(max = 520.dp).fillMaxWidth(),
    properties = DialogProperties(usePlatformDefaultWidth = false),
    onDismissRequest = {},
    hue = EnergyHue.Cobalt,
    icon = {
      Icon(vectorResource(Res.drawable.ic_phone_android_filled), contentDescription = null)
    },
    title = { Text(stringResource(Res.string.pairing_request_title)) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(Res.string.pairing_request_text, deviceName))
        Text(codeLabel, style = MaterialTheme.typography.labelLarge)
        Text(
          spaced,
          style = MaterialTheme.typography.displaySmall,
          fontFamily = FontFamily.Monospace,
          modifier = Modifier.semantics { contentDescription = "$codeLabel $code" },
        )
      }
    },
    confirmButton = {
      EnergyButton(onClick = onAllow, hue = EnergyHue.Emerald) {
        Text(stringResource(Res.string.pairing_request_allow))
      }
    },
    dismissButton = {
      EnergyGhostButton(onClick = onDeny) {
        Text(stringResource(Res.string.pairing_request_deny))
      }
    },
  )
}

@Preview(name = "Desktop Pairing Dialog", widthDp = 412, heightDp = 480, showBackground = true)
@Composable
private fun PairingApprovalDialogPreview() {
  PreviewHost(darkTheme = false) {
    PairingApprovalDialog(deviceName = "Pixel 9 Pro", code = "042917", onAllow = {}, onDeny = {})
  }
}
