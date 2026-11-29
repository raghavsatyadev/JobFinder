package io.github.raghavsatyadev.jobfinder.ui.pairing

import io.github.raghavsatyadev.jobfinder.ui.platform.DoctorCheck
import io.github.raghavsatyadev.jobfinder.ui.platform.DoctorCheckKind
import io.github.raghavsatyadev.jobfinder.ui.platform.DoctorCheckState
import io.github.raghavsatyadev.jobfinder.ui.platform.DoctorProblem
import io.github.raghavsatyadev.jobfinder.ui.platform.FoundComputer
import io.github.raghavsatyadev.jobfinder.ui.platform.SavedComputer

/** Shared fixture data for pairing and connection doctor Compose Previews. */
internal object PairingPreviewData {
  val foundComputers =
    listOf(
      FoundComputer("id-1", "DESK-PC", "192.168.1.20:47821", savedKey = null),
      FoundComputer("id-2", "LAPTOP", "192.168.1.41:47821", savedKey = "id-2"),
    )

  val savedComputers = listOf(SavedComputer("id-2", "LAPTOP", "192.168.1.41:47821", active = false))

  val firewallState =
    DoctorUiState(
      computer = "DESK-PC",
      checks =
        listOf(
          DoctorCheck(DoctorCheckKind.WIFI, DoctorCheckState.PASSED),
          DoctorCheck(DoctorCheckKind.SAME_NETWORK, DoctorCheckState.PASSED),
          DoctorCheck(DoctorCheckKind.FOUND, DoctorCheckState.PASSED),
          DoctorCheck(
            DoctorCheckKind.PORT,
            DoctorCheckState.FAILED,
            DoctorProblem.PORT_TIMEOUT,
          ),
          DoctorCheck(DoctorCheckKind.APP, DoctorCheckState.SKIPPED),
          DoctorCheck(DoctorCheckKind.TOKEN, DoctorCheckState.SKIPPED),
        ),
    )
}
