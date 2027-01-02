package io.github.raghavsatyadev.jobfinder.ui.pairing

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.raghavsatyadev.appkit.components.IconTooltip
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.appkit.energy.EnergyIconButton
import io.github.raghavsatyadev.appkit.energy.EnergyVolumetricOrb
import io.github.raghavsatyadev.appkit.energy.StageLight
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ic_close_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_devices_filled
import io.github.raghavsatyadev.jobfinder.resources.pairing_close
import io.github.raghavsatyadev.jobfinder.resources.pairing_intro
import io.github.raghavsatyadev.jobfinder.resources.pairing_title
import io.github.raghavsatyadev.jobfinder.ui.components.PrivacyPolicyLink
import io.github.raghavsatyadev.jobfinder.ui.platform.PairingError
import io.github.raghavsatyadev.jobfinder.ui.sample.SampleMode
import io.github.raghavsatyadev.jobfinder.ui.sample.SampleModeEntry
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.getKoin
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * Koin bindings of the pairing and doctor screens; their platform parts are bound on Android only.
 */
val pairingUiModule = module {
  viewModel { PairingViewModel(get()) }
  viewModel { ConnectionDoctorViewModel(get(), get()) }
}

/**
 * The pairing screen: while no computer is paired, and when adding another. Lists the computers on
 * this Wi-Fi; one tap asks that computer, where the user allows the phone. A typed address or a
 * scanned or pasted code work too.
 */
@Composable
fun PairingScreen(viewModel: PairingViewModel = koinViewModel()) {
  val state by viewModel.state.collectAsStateWithLifecycle()
  LaunchedEffect(viewModel) { viewModel.watchNetwork() }
  val koin = getKoin()
  val sample = remember(koin) { koin.getOrNull<SampleMode>() }
  PairingContent(state, viewModel::onEvent, sample = sample)
}

/** The stateless pairing screen, for [PairingScreen] and previews. */
@Composable
fun PairingContent(
  state: PairingUiState,
  onEvent: (PairingUiEvent) -> Unit,
  modifier: Modifier = Modifier,
  sample: SampleMode? = null,
  onStartSample: (() -> Unit)? = sample?.let { it::start },
) {
  Box(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    StageLight(hue = { EnergyHue.Cobalt }, gain = { 0.34f })
    Box(
      Modifier.fillMaxSize()
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .imePadding()
        .verticalScroll(rememberScrollState())
    ) {
      Column(
        Modifier.align(Alignment.TopCenter)
          .widthIn(max = 520.dp)
          .fillMaxWidth()
          .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          EnergyVolumetricOrb(onClick = null, active = true, hue = EnergyHue.Cobalt, size = 56.dp) {
            Icon(
              vectorResource(Res.drawable.ic_devices_filled),
              contentDescription = null,
              modifier = Modifier.size(28.dp),
            )
          }
          Spacer(Modifier.weight(1f))
          if (state.canClose) {
            IconTooltip(stringResource(Res.string.pairing_close)) {
              EnergyIconButton(onClick = { onEvent(PairingUiEvent.Close) }) {
                Icon(
                  vectorResource(Res.drawable.ic_close_filled),
                  stringResource(Res.string.pairing_close),
                )
              }
            }
          }
        }
        Text(
          stringResource(Res.string.pairing_title),
          style = MaterialTheme.typography.headlineMedium,
          modifier = Modifier.semantics { heading() },
        )
        Text(
          stringResource(Res.string.pairing_intro),
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        // The card waits for the computer to take the request, so it never flashes up and away.
        val approval = state.approval?.takeIf { it.code != null }
        if (approval != null) {
          ApprovalCard(approval) { onEvent(PairingUiEvent.CancelApproval) }
        } else {
          FoundSection(state, onEvent)
          Status(state)
          if (state.saved.isNotEmpty()) SavedSection(state, onEvent)
          ManualSection(state, onEvent)
          ScanButton(state, onEvent)
          if (onStartSample != null && !state.canClose) SampleModeEntry(onStart = onStartSample)
        }
        PrivacyPolicyLink(Modifier.align(Alignment.CenterHorizontally))
      }
    }
  }
}

@Preview(name = "Light", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun PairingLightPreview() {
  PreviewHost(darkTheme = false) {
    PairingContent(
      state =
        PairingUiState(
          found = PairingPreviewData.foundComputers,
          saved = PairingPreviewData.savedComputers,
        ),
      onEvent = {},
      onStartSample = {},
    )
  }
}

@Preview(
  name = "Dark",
  widthDp = 412,
  heightDp = 915,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun PairingDarkPreview() {
  PreviewHost(darkTheme = true) {
    PairingContent(
      state =
        PairingUiState(
          found = PairingPreviewData.foundComputers,
          saved = PairingPreviewData.savedComputers,
        ),
      onEvent = {},
      onStartSample = {},
    )
  }
}

@Preview(name = "Approval Code", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun PairingApprovalPreview() {
  PreviewHost(darkTheme = false) {
    PairingContent(
      state = PairingUiState(busy = true, approval = PendingApproval("DESK-PC", "042917")),
      onEvent = {},
    )
  }
}

@Preview(name = "Busy", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun PairingBusyPreview() {
  PreviewHost(darkTheme = false) {
    PairingContent(
      state = PairingUiState(code = "http://192.168.1.20:47821", busy = true, canClose = true),
      onEvent = {},
    )
  }
}

@Preview(name = "Error", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun PairingErrorPreview() {
  PreviewHost(darkTheme = false) {
    PairingContent(
      state =
        PairingUiState(
          found = PairingPreviewData.foundComputers,
          error = PairingError.DESKTOP_DID_NOT_ANSWER,
        ),
      onEvent = {},
    )
  }
}
