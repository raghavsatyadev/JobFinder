package io.github.raghavsatyadev.jobfinder.ui.setup

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.raghavsatyadev.appkit.components.IconTooltip
import io.github.raghavsatyadev.appkit.energy.EnergyButton
import io.github.raghavsatyadev.appkit.energy.EnergyDialog
import io.github.raghavsatyadev.appkit.energy.EnergyDivider
import io.github.raghavsatyadev.appkit.energy.EnergyGhostButton
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.appkit.energy.EnergyIconButton
import io.github.raghavsatyadev.appkit.energy.EnergySecondaryButton
import io.github.raghavsatyadev.appkit.energy.GlassPanel
import io.github.raghavsatyadev.appkit.energy.StageLight
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ic_close_filled
import io.github.raghavsatyadev.jobfinder.resources.setup_all_done
import io.github.raghavsatyadev.jobfinder.resources.setup_back
import io.github.raghavsatyadev.jobfinder.resources.setup_check_again
import io.github.raghavsatyadev.jobfinder.resources.setup_close
import io.github.raghavsatyadev.jobfinder.resources.setup_confirm_cancel
import io.github.raghavsatyadev.jobfinder.resources.setup_confirm_go
import io.github.raghavsatyadev.jobfinder.resources.setup_confirm_install
import io.github.raghavsatyadev.jobfinder.resources.setup_confirm_intro
import io.github.raghavsatyadev.jobfinder.resources.setup_confirm_model
import io.github.raghavsatyadev.jobfinder.resources.setup_confirm_permission
import io.github.raghavsatyadev.jobfinder.resources.setup_confirm_start
import io.github.raghavsatyadev.jobfinder.resources.setup_confirm_title
import io.github.raghavsatyadev.jobfinder.resources.setup_finish
import io.github.raghavsatyadev.jobfinder.resources.setup_intro
import io.github.raghavsatyadev.jobfinder.resources.setup_next
import io.github.raghavsatyadev.jobfinder.resources.setup_title
import io.github.raghavsatyadev.jobfinder.ui.platform.ModelTier
import io.github.raghavsatyadev.jobfinder.ui.platform.PairingInfo
import io.github.raghavsatyadev.jobfinder.ui.platform.SetupPage
import io.github.raghavsatyadev.jobfinder.ui.platform.SetupProblem
import io.github.raghavsatyadev.jobfinder.ui.platform.SetupStep
import io.github.raghavsatyadev.jobfinder.ui.platform.SetupStepKind
import io.github.raghavsatyadev.jobfinder.ui.platform.SetupStepState
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val setupUiModule = module {
  viewModel { SetupViewModel(get(), getOrNull(), getOrNull()) }
  viewModel { AssistantHelpViewModel(get(), get(), get(), get()) }
}

/** The setup assistant, full screen over the app. */
@Composable
fun SetupDialog(viewModel: SetupViewModel = koinViewModel()) {
  val state by viewModel.state.collectAsStateWithLifecycle()
  Dialog(
    onDismissRequest = { viewModel.onEvent(SetupUiEvent.Close) },
    // A full-screen page: only the close button and Escape or Back close it.
    properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false),
  ) {
    SetupContent(state, viewModel::onEvent, helpers = { AssistantHelpFor(it) })
  }
  if (state.confirming) SetupConfirmDialog(state, viewModel::onEvent)
}

/** The stateless setup screen, for [SetupDialog] and previews: one page of steps at a time. */
@Composable
fun SetupContent(
  state: SetupUiState,
  onEvent: (SetupUiEvent) -> Unit,
  modifier: Modifier = Modifier,
  /** Extra cards under a page's steps: the AI-assistant helpers. */
  helpers: @Composable (SetupPage) -> Unit = {},
) {
  val pages = SetupPage.entries
  val index = pages.indexOf(state.page)
  val pageHue =
    when (state.page) {
      SetupPage.AI -> EnergyHue.Violet
      SetupPage.SEARCHES -> EnergyHue.Emerald
      SetupPage.PHONE -> EnergyHue.Cobalt
    }
  CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
    Box(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
      StageLight(hue = { pageHue }, gain = { 0.28f })
      Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
        Box(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
          Column(
            Modifier.align(Alignment.TopCenter)
              .widthIn(max = 640.dp)
              .fillMaxWidth()
              .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                stringResource(Res.string.setup_title),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.weight(1f).semantics { heading() },
              )
              IconTooltip(stringResource(Res.string.setup_close)) {
                EnergyIconButton(onClick = { onEvent(SetupUiEvent.Close) }) {
                  Icon(
                    vectorResource(Res.drawable.ic_close_filled),
                    stringResource(Res.string.setup_close),
                  )
                }
              }
            }
            Text(
              stringResource(Res.string.setup_intro),
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            PageTabs(state, onEvent)
            PageHeader(state.page, index, pages.size)
            if (state.page == SetupPage.AI) {
              state.profile?.takeIf { it.tier != ModelTier.UNKNOWN }?.let { AiPathCard(it) }
            }
            GlassPanel(
              hue = pageHue,
              shape = MaterialTheme.shapes.large,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(Modifier.padding(vertical = 8.dp)) {
                state.pageSteps.forEachIndexed { i, step ->
                  if (i > 0) EnergyDivider(Modifier.padding(horizontal = 16.dp))
                  StepRow(step, state, onEvent)
                }
              }
            }
            helpers(state.page)
            val fix = state.page.fixLabel
            if (fix != null && state.plan.isNotEmpty()) {
              EnergyButton(onClick = { onEvent(SetupUiEvent.FixPage) }, hue = pageHue) {
                Text(stringResource(fix))
              }
            }
            if (state.allDone && index == pages.lastIndex) {
              Text(
                stringResource(Res.string.setup_all_done),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
              )
            }
          }
        }
        EnergyDivider()
        Row(
          Modifier.align(Alignment.CenterHorizontally)
            .widthIn(max = 640.dp)
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (index > 0) {
            EnergyGhostButton(onClick = { onEvent(SetupUiEvent.GoTo(pages[index - 1])) }) {
              Text(stringResource(Res.string.setup_back))
            }
          }
          Spacer(Modifier.weight(1f))
          EnergySecondaryButton(onClick = { onEvent(SetupUiEvent.CheckAgain) }) {
            Text(stringResource(Res.string.setup_check_again))
          }
          EnergyButton(
            onClick = {
              if (index < pages.lastIndex) onEvent(SetupUiEvent.GoTo(pages[index + 1]))
              else onEvent(SetupUiEvent.Close)
            }
          ) {
            Text(
              stringResource(
                if (index < pages.lastIndex) Res.string.setup_next else Res.string.setup_finish
              )
            )
          }
        }
      }
    }
  }
}

@Preview(name = "AI Page Light", widthDp = 720, heightDp = 960, showBackground = true)
@Composable
private fun SetupAiPageLightPreview() {
  PreviewHost(darkTheme = false) {
    SetupContent(
      state = SetupPreviewData.aiState,
      onEvent = {},
      helpers = { page ->
        page.assistantTasks.forEach {
          AssistantHelpCard(it, SetupPreviewData.helpers, { _, _ -> }, {})
        }
      },
    )
  }
}

@Preview(
  name = "AI Page Dark",
  widthDp = 720,
  heightDp = 960,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun SetupAiPageDarkPreview() {
  PreviewHost(darkTheme = true) {
    SetupContent(
      state = SetupPreviewData.aiState,
      onEvent = {},
      helpers = { page ->
        page.assistantTasks.forEach {
          AssistantHelpCard(it, SetupPreviewData.helpers, { _, _ -> }, {})
        }
      },
    )
  }
}

@Preview(name = "Searches Page", widthDp = 720, heightDp = 960, showBackground = true)
@Composable
private fun SetupSearchesPagePreview() {
  PreviewHost(darkTheme = false) {
    SetupContent(
      state =
        SetupUiState(
          steps =
            SetupStepKind.entries.map {
              if (it == SetupStepKind.SIGN_IN) SetupStep(it, SetupStepState.TODO)
              else SetupStep(it, SetupStepState.DONE)
            },
          computerName = "DESK-PC",
          page = SetupPage.SEARCHES,
          canCopySignIns = true,
        ),
      onEvent = {},
    )
  }
}

@Preview(name = "Phone Page", widthDp = 720, heightDp = 960, showBackground = true)
@Composable
private fun SetupPhonePagePreview() {
  PreviewHost(darkTheme = false) {
    SetupContent(
      state =
        SetupUiState(
          steps =
            SetupStepKind.entries.map {
              when (it) {
                SetupStepKind.FIREWALL ->
                  SetupStep(it, SetupStepState.TODO, SetupProblem.NO_FIREWALL_RULE)
                SetupStepKind.PHONE -> SetupStep(it, SetupStepState.TODO)
                else -> SetupStep(it, SetupStepState.DONE)
              }
            },
          computerName = "DESK-PC",
          page = SetupPage.PHONE,
          pairing =
            PairingInfo("http://192.168.1.20:47821", "{\"url\":\"http://192.168.1.20:47821\"}"),
        ),
      onEvent = {},
    )
  }
}

@Preview(name = "Working", widthDp = 720, heightDp = 960, showBackground = true)
@Composable
private fun SetupWorkingPreview() {
  PreviewHost(darkTheme = false) {
    SetupContent(
      state =
        SetupUiState(
          steps =
            SetupStepKind.entries.map {
              when (it) {
                SetupStepKind.FIREWALL ->
                  SetupStep(it, SetupStepState.FAILED, SetupProblem.PERMISSION_DECLINED)
                SetupStepKind.MODEL ->
                  SetupStep(it, SetupStepState.WORKING, null, 9_400_000_000L, 22_000_000_000L)
                else -> SetupStep(it, SetupStepState.DONE)
              }
            },
          computerName = "DESK-PC",
          modelBytes = 22_000_000_000L,
        ),
      onEvent = {},
    )
  }
}

@Preview(name = "All Done", widthDp = 720, heightDp = 960, showBackground = true)
@Composable
private fun SetupAllDonePreview() {
  PreviewHost(darkTheme = false) {
    SetupContent(
      state =
        SetupUiState(
          steps = SetupStepKind.entries.map { SetupStep(it, SetupStepState.DONE) },
          computerName = "DESK-PC",
          page = SetupPage.PHONE,
        ),
      onEvent = {},
    )
  }
}

@Composable
internal fun SetupConfirmDialog(state: SetupUiState, onEvent: (SetupUiEvent) -> Unit) {
  EnergyDialog(
    modifier = Modifier.padding(horizontal = 16.dp).widthIn(max = 520.dp).fillMaxWidth(),
    properties = DialogProperties(usePlatformDefaultWidth = false),
    onDismissRequest = { onEvent(SetupUiEvent.Cancel) },
    title = { Text(stringResource(Res.string.setup_confirm_title)) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(Res.string.setup_confirm_intro))
        state.plan.forEach { item ->
          val text =
            when (item) {
              SetupPlanItem.PERMISSION -> stringResource(Res.string.setup_confirm_permission)
              SetupPlanItem.INSTALL_OLLAMA -> stringResource(Res.string.setup_confirm_install)
              SetupPlanItem.START_OLLAMA -> stringResource(Res.string.setup_confirm_start)
              SetupPlanItem.DOWNLOAD_MODEL ->
                stringResource(Res.string.setup_confirm_model, gb(state.modelBytes))
            }
          Text("•  $text")
        }
      }
    },
    confirmButton = {
      EnergyButton(onClick = { onEvent(SetupUiEvent.Confirm) }) {
        Text(stringResource(Res.string.setup_confirm_go))
      }
    },
    dismissButton = {
      EnergyGhostButton(onClick = { onEvent(SetupUiEvent.Cancel) }) {
        Text(stringResource(Res.string.setup_confirm_cancel))
      }
    },
  )
}

@Preview(name = "Confirm Dialog", widthDp = 412, heightDp = 480, showBackground = true)
@Composable
private fun SetupConfirmDialogPreview() {
  PreviewHost(darkTheme = false) {
    SetupConfirmDialog(state = SetupPreviewData.aiState, onEvent = {})
  }
}
