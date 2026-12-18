package io.github.raghavsatyadev.jobfinder.ui.onboarding

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import io.github.raghavsatyadev.appkit.onboarding.OnboardingMedia
import io.github.raghavsatyadev.appkit.onboarding.OnboardingSetupItem
import io.github.raghavsatyadev.appkit.onboarding.OnboardingSetupStatus
import io.github.raghavsatyadev.appkit.onboarding.OnboardingStep
import io.github.raghavsatyadev.appkit.onboarding.OnboardingSummaryHighlight
import io.github.raghavsatyadev.appkit.onboarding.SparkFocusGraphic
import io.github.raghavsatyadev.jobfinder.ui.platform.FoundComputer

/** Live platform & setup state observed during JobFinder's setup guide. */
@Immutable
data class JobFinderOnboardingLiveState(
  val isPhone: Boolean = false,
  val isDesktop: Boolean = true,
  val pairedComputerLabel: String? = null,
  val pairedAddress: String? = null,
  val foundComputers: List<FoundComputer> = emptyList(),
  val pairingBusy: Boolean = false,
  val approvalCode: String? = null,
  val pairingError: String? = null,
  val desktopServerUrl: String? = null,
  val desktopSetupDoneCount: Int = 0,
  val desktopSetupTotalCount: Int = 0,
  val resumeFileName: String? = null,
  val resumeWords: Int = 0,
  val resumeUploading: Boolean = false,
  val resumeError: String? = null,
  val canPickResume: Boolean = true,
  val canStartSampleMode: Boolean = false,
  val targetRole: String = "",
  val targetLocation: String = "",
  val workModeId: String = JobFinderOnboardingKeys.WORK_MODE_ANY,
) {
  val isPaired: Boolean
    get() = !pairedAddress.isNullOrBlank()

  val hasMatchProfile: Boolean
    get() = targetRole.isNotBlank() || workModeId != JobFinderOnboardingKeys.WORK_MODE_ANY
}

/** Resolved Material icons passed into the pure step graph builder. */
@Immutable
internal data class JobFinderOnboardingIcons(
  val radar: ImageVector,
  val devices: ImageVector,
  val computer: ImageVector,
  val wifi: ImageVector,
  val qrScan: ImageVector,
  val link: ImageVector,
  val resume: ImageVector,
  val work: ImageVector,
  val sparkle: ImageVector,
)

/** Callbacks invoked from in-flow setup items inside onboarding. */
internal data class JobFinderOnboardingActions(
  val onPairDiscovered: (FoundComputer) -> Unit = {},
  val onScanQr: () -> Unit = {},
  val onOpenManualUrl: () -> Unit = {},
  val onStartSampleMode: () -> Unit = {},
  val onCheckDesktopServer: () -> Unit = {},
  val onOpenDesktopSetupAssistant: () -> Unit = {},
  val onPickResume: () -> Unit = {},
  val onOpenMatchProfile: () -> Unit = {},
)

/**
 * Pure step list for JobFinder. Nothing here asks the user to pick a feature: the first step
 * explains all of them, and the device decides the setup step (a phone pairs, a computer checks its
 * server).
 */
internal fun buildJobFinderOnboardingSteps(
  live: JobFinderOnboardingLiveState,
  icons: JobFinderOnboardingIcons,
  actions: JobFinderOnboardingActions,
): List<OnboardingStep> = buildList {
  add(tourStep(live))
  if (live.isPhone) add(phonePairingStep(live, icons, actions))
  if (live.isDesktop) add(desktopServerStep(live, icons, actions))
  add(matchProfileStep(live, icons, actions))
  add(readyStep(live, icons))
}

private fun tourStep(live: JobFinderOnboardingLiveState): OnboardingStep.WalkthroughStep =
  OnboardingStep.WalkthroughStep(
    id = JobFinderOnboardingKeys.STEP_TOUR,
    eyebrow = "Welcome to JobFinder",
    title = "Your best job matches, every day",
    subtitle = "Everything below is included. Next, a short setup for this device.",
    media = OnboardingMedia.Graphic { ResumeMatchRadarGraphic(it) },
    highlights =
      listOf(
        "Today's top matched jobs come first. Star favorites and apply fast.",
        "Open any role to see its ATS fit, cover letter and apply links.",
        if (live.isDesktop) "This computer finds new jobs. Pair your phone to read them anywhere."
        else "Your computer finds new jobs and keeps this device in sync over Wi-Fi.",
      ),
  )

private fun phonePairingStep(
  live: JobFinderOnboardingLiveState,
  icons: JobFinderOnboardingIcons,
  actions: JobFinderOnboardingActions,
): OnboardingStep.SetupStep {
  val firstFound = live.foundComputers.firstOrNull()
  val lanStatus =
    when {
      live.isPaired -> OnboardingSetupStatus.Completed
      live.pairingBusy -> OnboardingSetupStatus.InProgress
      !live.pairingError.isNullOrBlank() -> OnboardingSetupStatus.NeedsAttention(live.pairingError)
      else -> OnboardingSetupStatus.Pending
    }
  val lanSubtitle =
    when {
      live.isPaired -> "Connected to ${live.pairedComputerLabel ?: live.pairedAddress}."
      !live.approvalCode.isNullOrBlank() ->
        "Approve code ${live.approvalCode} on your desktop to finish pairing."
      firstFound != null -> "Found ${firstFound.name} (${firstFound.address}) on your Wi-Fi."
      else -> "Open JobFinder on your computer on the same Wi-Fi to discover it automatically."
    }

  val items = buildList {
    add(
      OnboardingSetupItem(
        id = "lan_discover",
        title = "Pair via Wi-Fi LAN",
        subtitle = lanSubtitle,
        actionLabel =
          if (firstFound != null) "Pair with ${firstFound.name}" else "Enter Server URL",
        status = lanStatus,
        required = false,
        icon = icons.wifi,
        onAction = {
          if (firstFound != null) actions.onPairDiscovered(firstFound)
          else actions.onOpenManualUrl()
        },
      )
    )
    add(
      OnboardingSetupItem(
        id = "qr_scan",
        title = "Scan Desktop QR Code",
        subtitle = "Open Settings → Phone pairing on your desktop and scan its QR code.",
        actionLabel = "Scan QR Code",
        status =
          when {
            live.isPaired -> OnboardingSetupStatus.Completed
            live.pairingBusy -> OnboardingSetupStatus.InProgress
            else -> OnboardingSetupStatus.Pending
          },
        icon = icons.qrScan,
        onAction = actions.onScanQr,
      )
    )
    add(
      OnboardingSetupItem(
        id = "manual_url",
        title = "Enter Server URL or Code",
        subtitle = "Type your desktop's LAN IP:port or paste a pairing JSON code.",
        actionLabel = "Enter address",
        status =
          if (live.isPaired) OnboardingSetupStatus.Completed else OnboardingSetupStatus.Pending,
        icon = icons.link,
        onAction = actions.onOpenManualUrl,
      )
    )
    if (live.canStartSampleMode && !live.isPaired) {
      add(
        OnboardingSetupItem(
          id = "sample_mode",
          title = "Explore with Sample Jobs",
          subtitle = "Not near your desktop right now? Preview the full feed with realistic jobs.",
          actionLabel = "Try sample jobs",
          status = OnboardingSetupStatus.Pending,
          icon = icons.sparkle,
          onAction = actions.onStartSampleMode,
        )
      )
    }
  }

  return OnboardingStep.SetupStep(
    id = JobFinderOnboardingKeys.STEP_PHONE_PAIR,
    eyebrow = "Phone ↔ Desktop Sync",
    title = "Connect to your Desktop Server",
    subtitle =
      "Pair once over local Wi-Fi so your phone stays synced with live scrapes & ATS scores.",
    media = OnboardingMedia.Graphic { DesktopPhoneSyncGraphic(it) },
    items = items,
  )
}

private fun desktopServerStep(
  live: JobFinderOnboardingLiveState,
  icons: JobFinderOnboardingIcons,
  actions: JobFinderOnboardingActions,
): OnboardingStep.SetupStep {
  val serverReady = !live.desktopServerUrl.isNullOrBlank()
  val setupReady =
    live.desktopSetupTotalCount > 0 && live.desktopSetupDoneCount >= live.desktopSetupTotalCount

  val items =
    listOf(
      OnboardingSetupItem(
        id = "desktop_lan",
        title = "Local Server & LAN Port",
        subtitle =
          if (serverReady) "Listening at ${live.desktopServerUrl} for phone sync."
          else "Check local network & port so auto-scraping and phone pairing stay reachable.",
        actionLabel = "Verify server",
        status =
          if (serverReady) OnboardingSetupStatus.Completed else OnboardingSetupStatus.Pending,
        icon = icons.wifi,
        onAction = actions.onCheckDesktopServer,
      ),
      OnboardingSetupItem(
        id = "desktop_assistant",
        title = "Auto-Scraper & AI Engine",
        subtitle =
          if (live.desktopSetupTotalCount > 0)
            "${live.desktopSetupDoneCount} of ${live.desktopSetupTotalCount} desktop checks ready (AI model, firewall, sign-ins)."
          else "Configure Ollama / online AI keys, firewall access, and browser sign-ins.",
        actionLabel = "Open desktop checker",
        status = if (setupReady) OnboardingSetupStatus.Completed else OnboardingSetupStatus.Pending,
        icon = icons.computer,
        onAction = actions.onOpenDesktopSetupAssistant,
      ),
      OnboardingSetupItem(
        id = "desktop_keywords",
        title = "Primary Role & Work Mode",
        subtitle =
          if (live.hasMatchProfile) formatProfileSummary(live)
          else "Set target keywords, location, and Remote/Hybrid preference for your home feed.",
        actionLabel = if (live.hasMatchProfile) "Edit preferences" else "Set keywords",
        status =
          if (live.hasMatchProfile) OnboardingSetupStatus.Completed
          else OnboardingSetupStatus.Pending,
        icon = icons.work,
        onAction = actions.onOpenMatchProfile,
      ),
    )

  return OnboardingStep.SetupStep(
    id = JobFinderOnboardingKeys.STEP_DESKTOP_SERVER,
    eyebrow = "Desktop Server Setup",
    title = "Server & Auto-Scraper Ready",
    subtitle = "Verify your local server and search preferences right inside onboarding.",
    media = OnboardingMedia.Graphic { DesktopPhoneSyncGraphic(it) },
    items = items,
  )
}

private fun matchProfileStep(
  live: JobFinderOnboardingLiveState,
  icons: JobFinderOnboardingIcons,
  actions: JobFinderOnboardingActions,
): OnboardingStep.SetupStep {
  val resumeStatus =
    when {
      live.resumeUploading -> OnboardingSetupStatus.InProgress
      !live.resumeError.isNullOrBlank() -> OnboardingSetupStatus.NeedsAttention(live.resumeError)
      !live.resumeFileName.isNullOrBlank() -> OnboardingSetupStatus.Completed
      else -> OnboardingSetupStatus.Pending
    }
  val resumeSubtitle =
    when {
      live.resumeUploading -> "Reading and indexing your resume…"
      !live.resumeFileName.isNullOrBlank() ->
        "${live.resumeFileName} (${live.resumeWords} words) ready for ATS scoring."
      else -> "Upload a PDF, DOCX, or TXT resume so every job gets an instant ATS fit score."
    }

  val items = buildList {
    if (live.canPickResume) {
      add(
        OnboardingSetupItem(
          id = "resume_upload",
          title = "Upload Your Resume",
          subtitle = resumeSubtitle,
          actionLabel = if (live.resumeFileName != null) "Replace resume" else "Choose resume file",
          status = resumeStatus,
          icon = icons.resume,
          onAction = actions.onPickResume,
        )
      )
    }
    add(
      OnboardingSetupItem(
        id = "target_role",
        title = "Target Role, Location & Work Mode",
        subtitle =
          if (live.hasMatchProfile) formatProfileSummary(live)
          else "Pick your target role and Remote/Hybrid preference to tailor your first feed.",
        actionLabel = if (live.hasMatchProfile) "Edit target role" else "Set target role",
        status =
          if (live.hasMatchProfile) OnboardingSetupStatus.Completed
          else OnboardingSetupStatus.Pending,
        icon = icons.work,
        onAction = actions.onOpenMatchProfile,
      )
    )
  }

  return OnboardingStep.SetupStep(
    id = JobFinderOnboardingKeys.STEP_MATCH_PROFILE,
    eyebrow = "Match Profile",
    title = "Personalize Your Matches",
    subtitle =
      if (live.canPickResume) {
        "Add your resume or target role so your very first Home screen is already relevant."
      } else {
        "Set your target role now. You can add your resume after pairing."
      },
    media = OnboardingMedia.Graphic { ResumeMatchRadarGraphic(it) },
    items = items,
  )
}

private fun readyStep(
  live: JobFinderOnboardingLiveState,
  icons: JobFinderOnboardingIcons,
): OnboardingStep.ReadyStep {
  // The guide ends on the pairing screen for a phone with no computer yet, so say so.
  val needsPairing = live.isPhone && !live.isPaired
  val serverValue =
    when {
      live.isPaired -> "Connected to ${live.pairedComputerLabel ?: live.pairedAddress}"
      !live.desktopServerUrl.isNullOrBlank() -> "Desktop server active (${live.desktopServerUrl})"
      needsPairing -> "Pair next, or explore with sample jobs"
      else -> "Ready on this device"
    }
  val profileValue =
    if (live.hasMatchProfile) formatProfileSummary(live)
    else "All matched roles (customizable anytime)"
  val resumeValue =
    if (!live.resumeFileName.isNullOrBlank()) live.resumeFileName
    else "Upload anytime in Settings → Resume"

  return OnboardingStep.ReadyStep(
    id = JobFinderOnboardingKeys.STEP_READY,
    eyebrow = if (needsPairing) "One Step Left" else "All Set",
    title = if (needsPairing) "Pair to See Your Matches" else "Your Top Matches Are Ready",
    subtitle = "You can re-run this setup guide anytime from Settings → Re-run Setup Guide.",
    media = OnboardingMedia.Graphic { SparkFocusGraphic(it) },
    primaryActionLabel = if (needsPairing) "Pair with computer" else "Open Top Matches",
    summaryItems =
      listOf(
        OnboardingSummaryHighlight("Server & Sync", serverValue, icons.devices),
        OnboardingSummaryHighlight("Target Focus", profileValue, icons.work),
        OnboardingSummaryHighlight("Resume Match", resumeValue, icons.resume),
      ),
  )
}

internal fun formatWorkModeLabel(workModeId: String): String =
  when (workModeId) {
    JobFinderOnboardingKeys.WORK_MODE_REMOTE -> "Remote"
    JobFinderOnboardingKeys.WORK_MODE_HYBRID -> "Hybrid"
    JobFinderOnboardingKeys.WORK_MODE_ONSITE -> "On-site"
    else -> "Any work mode"
  }

internal fun formatProfileSummary(live: JobFinderOnboardingLiveState): String {
  val parts = buildList {
    if (live.targetRole.isNotBlank()) add(live.targetRole)
    if (live.targetLocation.isNotBlank()) add(live.targetLocation)
    if (live.workModeId != JobFinderOnboardingKeys.WORK_MODE_ANY || isEmpty()) {
      add(formatWorkModeLabel(live.workModeId))
    }
  }
  return parts.joinToString(" • ")
}
