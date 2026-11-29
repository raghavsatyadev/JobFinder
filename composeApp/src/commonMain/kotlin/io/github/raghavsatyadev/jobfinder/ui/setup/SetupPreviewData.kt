package io.github.raghavsatyadev.jobfinder.ui.setup

import io.github.raghavsatyadev.jobfinder.ui.platform.PairingInfo
import io.github.raghavsatyadev.jobfinder.ui.platform.PcProfile
import io.github.raghavsatyadev.jobfinder.ui.platform.SetupProblem
import io.github.raghavsatyadev.jobfinder.ui.platform.SetupStep
import io.github.raghavsatyadev.jobfinder.ui.platform.SetupStepKind
import io.github.raghavsatyadev.jobfinder.ui.platform.SetupStepState

/** Shared fixture states for setup screen and assistant help Compose Previews. */
internal object SetupPreviewData {
  val helpers =
    AssistantHelpState(
      requests = AssistantTask.entries.associateWith { "Request" },
      results =
        mapOf(AssistantTask.JOB_BOARDS to AssistantResult.SearchesAdded(added = 12, failed = 0)),
    )

  val aiState =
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
}
