package io.github.raghavsatyadev.jobfinder.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.diagnostics.DiagnosticsManager
import io.github.raghavsatyadev.appkit.diagnostics.LogLevel
import io.github.raghavsatyadev.appkit.energy.EnergyGhostButton
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ic_open_in_new
import io.github.raghavsatyadev.jobfinder.resources.settings_privacy_policy
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

/** The hosted policy, the same address as in the store listings. */
private const val PRIVACY_POLICY_URL =
  "https://raghavsatyadev.github.io/projects/jobfinder/privacy/"

/** Opens the privacy policy in the browser. */
@Composable
fun PrivacyPolicyLink(modifier: Modifier = Modifier) {
  val uriHandler = LocalUriHandler.current
  EnergyGhostButton(
    onClick = {
      runCatching { uriHandler.openUri(PRIVACY_POLICY_URL) }
        .onFailure {
          DiagnosticsManager.log(
            LogLevel.WARN,
            "PrivacyPolicy",
            "Could not open privacy policy",
            it,
          )
        }
    },
    modifier = modifier,
  ) {
    Icon(vectorResource(Res.drawable.ic_open_in_new), null, Modifier.size(18.dp))
    Spacer(Modifier.size(8.dp))
    Text(stringResource(Res.string.settings_privacy_policy))
  }
}

@Preview(name = "Privacy Link", showBackground = true)
@Composable
private fun PrivacyPolicyLinkPreview() {
  PreviewHost(darkTheme = false) { PrivacyPolicyLink() }
}
