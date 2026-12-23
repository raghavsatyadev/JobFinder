package io.github.raghavsatyadev.jobfinder.ui.onboarding

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import io.github.raghavsatyadev.appkit.onboarding.OnboardingStep
import io.github.raghavsatyadev.jobfinder.shared.model.ResumeInfo
import io.github.raghavsatyadev.jobfinder.ui.platform.DoctorCheck
import io.github.raghavsatyadev.jobfinder.ui.platform.FoundComputer
import io.github.raghavsatyadev.jobfinder.ui.platform.PairingInfo
import io.github.raghavsatyadev.jobfinder.ui.platform.SetupStep
import io.github.raghavsatyadev.jobfinder.ui.platform.SetupStepKind
import io.github.raghavsatyadev.jobfinder.ui.platform.SetupStepState

/** Live platform and setup state observed during JobFinder's setup guide. */
@Immutable
data class JobFinderOnboardingLiveState(
  val isPhone: Boolean = false,
  val isDesktop: Boolean = true,
  val pairedComputerLabel: String? = null,
  val pairedAddress: String? = null,
  val phoneConnected: Boolean = false,
  val foundComputers: List<FoundComputer> = emptyList(),
  val pairingBusy: Boolean = false,
  val approvalCode: String? = null,
  val pairingError: String? = null,
  val connectionChecks: List<DoctorCheck> = emptyList(),
  val checkingConnection: Boolean = false,
  val notificationsGranted: Boolean = false,
  val notificationsPermanentlyDenied: Boolean = false,
  val desktopPairing: PairingInfo? = null,
  val setupSteps: List<SetupStep> = emptyList(),
  /** About how much the AI model download is; `null` until known. */
  val modelBytes: Long? = null,
  /** The model does not fit this computer's graphics card and memory. */
  val modelTooBig: Boolean = false,
  val resumeInfo: ResumeInfo? = null,
  val resumeUploading: Boolean = false,
  val resumeError: String? = null,
  val canPickResume: Boolean = true,
  val canStartSampleMode: Boolean = false,
  /** The phone shows sample jobs, so it has no pairing until sample mode is left. */
  val sampleModeActive: Boolean = false,
  val nowMillis: Long = 0L,
) {
  val desktopServerUrl: String?
    get() = desktopPairing?.baseUrl

  val desktopPhonePaired: Boolean
    get() = setupSteps.any { it.kind == SetupStepKind.PHONE && it.state == SetupStepState.DONE }

  val isPaired: Boolean
    get() = !pairedAddress.isNullOrBlank()
}

/** Resolved Material icons passed into the pure step graph builder. */
@Immutable
internal data class JobFinderOnboardingIcons(
  val radar: ImageVector,
  val devices: ImageVector,
  val resume: ImageVector,
  val work: ImageVector,
  val notifications: ImageVector,
  val shield: ImageVector,
)

/** Callbacks invoked from in-flow onboarding steps. */
@Immutable
internal data class JobFinderOnboardingActions(
  val onPairDiscovered: (FoundComputer) -> Unit = {},
  val onScanQr: () -> Unit = {},
  val onPairAddress: (String) -> Unit = {},
  val onCancelPairing: () -> Unit = {},
  val onCheckPhoneConnection: () -> Unit = {},
  val onOpenWifiSettings: () -> Unit = {},
  val onStartSampleMode: () -> Unit = {},
  val onExitSampleMode: () -> Unit = {},
  val onRequestNotifications: () -> Unit = {},
  val onOpenNotificationSettings: () -> Unit = {},
  val onCheckDesktopServer: () -> Unit = {},
  val onActDesktopStep: (SetupStepKind) -> Unit = {},
  val onFixDesktopNetworkAndFirewall: () -> Unit = {},
  val onPickResume: () -> Unit = {},
  val onRemoveResume: () -> Unit = {},
)

/**
 * Pure step list for JobFinder. Desktop walks through finding/scoring setup; Phone connects to the
 * desktop server over Wi-Fi and requests notifications.
 */
internal fun buildJobFinderOnboardingSteps(
  live: JobFinderOnboardingLiveState,
  icons: JobFinderOnboardingIcons,
  actions: JobFinderOnboardingActions,
  strings: JobFinderOnboardingStrings,
): List<OnboardingStep> =
  if (live.isPhone) {
    buildPhoneOnboardingSteps(live = live, icons = icons, actions = actions, strings = strings)
  } else {
    buildDesktopOnboardingSteps(
      live = live,
      icons = icons,
      actions = actions,
      strings = strings,
    )
  }
