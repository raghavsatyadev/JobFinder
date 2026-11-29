package io.github.raghavsatyadev.jobfinder.ui.setup

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.jobfinder.ui.platform.PairingInfo
import io.github.raghavsatyadev.jobfinder.ui.platform.PcProfile
import io.github.raghavsatyadev.jobfinder.ui.platform.SetupPage
import io.github.raghavsatyadev.jobfinder.ui.platform.SetupProblem
import io.github.raghavsatyadev.jobfinder.ui.platform.SetupStep
import io.github.raghavsatyadev.jobfinder.ui.platform.SetupStepKind
import io.github.raghavsatyadev.jobfinder.ui.platform.SetupStepState
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost

private val PREVIEW_HELPERS =
  AssistantHelpState(
    requests = AssistantTask.entries.associateWith { "Request" },
    results =
      mapOf(AssistantTask.JOB_BOARDS to AssistantResult.SearchesAdded(added = 12, failed = 0)),
  )

private val PREVIEW_AI_STATE =
  SetupUiState(
    steps =
      listOf(
        SetupStep(SetupStepKind.SERVER, SetupStepState.DONE),
        SetupStep(SetupStepKind.NETWORK, SetupStepState.DONE),
        SetupStep(SetupStepKind.FIREWALL, SetupStepState.TODO, SetupProblem.NO_FIREWALL_RULE),
        SetupStep(SetupStepKind.OLLAMA, SetupStepState.TODO, SetupProblem.OLLAMA_MISSING),
        SetupStep(SetupStepKind.MODEL, SetupStepState.TODO),
        SetupStep(SetupStepKind.SEARCHES, SetupStepState.TODO),
        SetupStep(SetupStepKind.SIGN_IN, SetupStepState.TODO, SetupProblem.NEEDS_SEARCH),
        SetupStep(SetupStepKind.PHONE, SetupStepState.TODO),
        SetupStep(SetupStepKind.EXTENSION, SetupStepState.TODO),
      ),
    computerName = "DESK-PC",
    modelBytes = 22_000_000_000L,
    profile = PcProfile(ramGb = 63.8, gpuName = "RTX 5070 Ti", vramGb = 15.9, freeDiskGb = 300.0),
    pairing = PairingInfo("http://192.168.1.20:47821", "{\"url\":\"http://192.168.1.20:47821\"}"),
  )

@Preview(name = "AI Page Light", widthDp = 720, heightDp = 960, showBackground = true)
@Composable
private fun SetupAiPageLightPreview() {
  PreviewHost(darkTheme = false) {
    SetupContent(
      state = PREVIEW_AI_STATE,
      onEvent = {},
      helpers = { page ->
        page.assistantTasks.forEach { AssistantHelpCard(it, PREVIEW_HELPERS, { _, _ -> }, {}) }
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
      state = PREVIEW_AI_STATE,
      onEvent = {},
      helpers = { page ->
        page.assistantTasks.forEach { AssistantHelpCard(it, PREVIEW_HELPERS, { _, _ -> }, {}) }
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

@Preview(name = "Confirm Dialog", widthDp = 412, heightDp = 480, showBackground = true)
@Composable
private fun SetupConfirmDialogPreview() {
  PreviewHost(darkTheme = false) { SetupConfirmDialog(state = PREVIEW_AI_STATE, onEvent = {}) }
}

@Preview(name = "Assistant Help Light", widthDp = 480, showBackground = true)
@Composable
private fun AssistantHelpCardLightPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    Box(Modifier.padding(16.dp)) {
      AssistantHelpCard(AssistantTask.JOB_BOARDS, PREVIEW_HELPERS, { _, _ -> }, {})
    }
  }
}

@Preview(
  name = "Assistant Help Dark",
  widthDp = 480,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun AssistantHelpCardDarkPreview() {
  PreviewHost(darkTheme = true, fillMaxSize = false) {
    Box(Modifier.padding(16.dp)) {
      AssistantHelpCard(AssistantTask.JOB_BOARDS, PREVIEW_HELPERS, { _, _ -> }, {})
    }
  }
}
