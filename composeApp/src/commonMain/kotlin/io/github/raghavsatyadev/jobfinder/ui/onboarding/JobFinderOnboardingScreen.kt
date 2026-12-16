@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.jobfinder.ui.onboarding

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.raghavsatyadev.appkit.onboarding.OnboardingAnswers
import io.github.raghavsatyadev.appkit.onboarding.OnboardingFlowScaffold
import io.github.raghavsatyadev.appkit.onboarding.OnboardingSummary
import io.github.raghavsatyadev.appkit.onboarding.rememberOnboardingFlowState
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ic_auto_awesome_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_computer_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_description_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_devices_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_link_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_qr_code_scanner_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_radar_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_wifi_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_work_filled
import io.github.raghavsatyadev.jobfinder.shared.model.WorkMode
import io.github.raghavsatyadev.jobfinder.shared.repository.AtsRepository
import io.github.raghavsatyadev.jobfinder.ui.jobs.JobFilterStore
import io.github.raghavsatyadev.jobfinder.ui.platform.DesktopFeatures
import io.github.raghavsatyadev.jobfinder.ui.platform.FilePicker
import io.github.raghavsatyadev.jobfinder.ui.platform.FoundComputer
import io.github.raghavsatyadev.jobfinder.ui.platform.PairingError
import io.github.raghavsatyadev.jobfinder.ui.platform.PhonePairing
import io.github.raghavsatyadev.jobfinder.ui.platform.SetupAssistant
import io.github.raghavsatyadev.jobfinder.ui.platform.SetupStepState
import io.github.raghavsatyadev.jobfinder.ui.sample.SampleMode
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import io.github.raghavsatyadev.jobfinder.ui.theme.ThemeToggleButton
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.getKoin

/**
 * Stateful adaptive onboarding screen wired to JobFinder's live platform services (Phone LAN/QR
 * pairing, Desktop server & SetupAssistant, Resume upload, and JobFilterStore).
 */
@Composable
fun JobFinderOnboardingScreen(
  onFinished: (OnboardingSummary) -> Unit,
  onSkip: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val koin = getKoin()
  val pairing = remember(koin) { koin.getOrNull<PhonePairing>() }
  val desktop = remember(koin) { koin.getOrNull<DesktopFeatures>() }
  val setupAssistant = remember(koin) { koin.getOrNull<SetupAssistant>() }
  val ats = remember(koin) { koin.getOrNull<AtsRepository>() }
  val filePicker = remember(koin) { koin.getOrNull<FilePicker>() }
  val filterStore = remember(koin) { koin.getOrNull<JobFilterStore>() }
  val sampleMode = remember(koin) { koin.getOrNull<SampleMode>() }
  val savedSummary by OnboardingStore.summary.collectAsStateWithLifecycle()
  val scope = rememberCoroutineScope()

  // Live phone pairing state
  val pairedAddress by
    (pairing?.address ?: remember { MutableStateFlow(null) }).collectAsStateWithLifecycle()
  val savedComputers by
    (pairing?.computers ?: remember { MutableStateFlow(emptyList()) }).collectAsStateWithLifecycle()
  var foundComputers by remember { mutableStateOf<List<FoundComputer>>(emptyList()) }
  var pairingBusy by remember { mutableStateOf(false) }
  var approvalCode by remember { mutableStateOf<String?>(null) }
  var pairingError by remember { mutableStateOf<String?>(null) }

  LaunchedEffect(pairing) {
    if (pairing == null) return@LaunchedEffect
    try {
      pairing.discover().collect { foundComputers = it }
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {
      foundComputers = emptyList()
    }
  }

  // Live desktop server & setup state
  val desktopPairing by
    (desktop?.pairing ?: remember { MutableStateFlow(null) }).collectAsStateWithLifecycle()
  val setupSteps by
    (setupAssistant?.steps ?: remember { MutableStateFlow(emptyList()) })
      .collectAsStateWithLifecycle()

  // Live resume state
  var resumeFileName by remember { mutableStateOf<String?>(null) }
  var resumeWords by remember { mutableStateOf(0) }
  var resumeUploading by remember { mutableStateOf(false) }
  var resumeError by remember { mutableStateOf<String?>(null) }

  LaunchedEffect(ats, pairedAddress) {
    if (ats == null) return@LaunchedEffect
    try {
      val info = ats.getResume()
      resumeFileName = info?.fileName
      resumeWords = info?.words ?: 0
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {
      // Offline phone before pairing: ignore silently.
    }
  }

  // Editable match profile state
  var targetRole by
    remember(savedSummary) {
      mutableStateOf(savedSummary.answers.text(JobFinderOnboardingKeys.TEXT_ROLE).orEmpty())
    }
  var targetLocation by
    remember(savedSummary) {
      mutableStateOf(savedSummary.answers.text(JobFinderOnboardingKeys.TEXT_LOCATION).orEmpty())
    }
  var workModeId by
    remember(savedSummary) {
      mutableStateOf(
        savedSummary.answers.selectedOption(JobFinderOnboardingKeys.OPTION_WORK_MODE)
          ?: JobFinderOnboardingKeys.WORK_MODE_ANY
      )
    }

  var showProfileDialog by remember { mutableStateOf(false) }
  var showManualUrlDialog by remember { mutableStateOf(false) }

  fun applyWorkModeFilter(modeId: String) {
    val store = filterStore ?: return
    val current = store.load()
    val workModes =
      when (modeId) {
        JobFinderOnboardingKeys.WORK_MODE_REMOTE -> listOf(WorkMode.REMOTE)
        JobFinderOnboardingKeys.WORK_MODE_HYBRID -> listOf(WorkMode.HYBRID)
        JobFinderOnboardingKeys.WORK_MODE_ONSITE -> listOf(WorkMode.ONSITE)
        else -> emptyList()
      }
    store.save(current.copy(workModes = workModes))
  }

  fun pairWithInput(raw: String) {
    val phone = pairing ?: return
    if (pairingBusy || raw.isBlank()) return
    scope.launch {
      pairingBusy = true
      pairingError = null
      approvalCode = null
      val error =
        try {
          if (raw.trimStart().startsWith("{")) {
            phone.pair(raw.trim())
          } else {
            phone.requestApproval(raw.trim()) { code -> approvalCode = code }
          }
        } catch (e: CancellationException) {
          throw e
        } catch (_: Exception) {
          PairingError.DESKTOP_DID_NOT_ANSWER
        }
      pairingBusy = false
      approvalCode = null
      if (error == null) {
        showManualUrlDialog = false
      } else {
        pairingError = pairingErrorMessage(error)
      }
    }
  }

  val isPhone = pairing != null
  val isDesktop = desktop != null
  val defaultGoal =
    savedSummary.primaryGoalId
      ?: when {
        isPhone -> JobFinderOnboardingKeys.GOAL_PHONE_DESKTOP
        isDesktop -> JobFinderOnboardingKeys.GOAL_DESKTOP_SERVER
        else -> JobFinderOnboardingKeys.GOAL_DISCOVER
      }

  val initialAnswers =
    remember(savedSummary, defaultGoal) {
      savedSummary.answers.withOption(JobFinderOnboardingKeys.STEP_GOAL, defaultGoal)
    }

  val liveState =
    JobFinderOnboardingLiveState(
      isPhone = isPhone,
      isDesktop = isDesktop,
      pairedComputerLabel = savedComputers.firstOrNull { it.active }?.label,
      pairedAddress = pairedAddress,
      foundComputers = foundComputers,
      pairingBusy = pairingBusy,
      approvalCode = approvalCode,
      pairingError = pairingError,
      desktopServerUrl = desktopPairing?.baseUrl,
      desktopSetupDoneCount = setupSteps.count { it.state == SetupStepState.DONE },
      desktopSetupTotalCount = setupSteps.size,
      resumeFileName = resumeFileName,
      resumeWords = resumeWords,
      resumeUploading = resumeUploading,
      resumeError = resumeError,
      // An unpaired phone has no computer to read the resume, so the upload could only fail.
      canPickResume = filePicker != null && ats != null && (!isPhone || pairedAddress != null),
      canStartSampleMode = sampleMode != null && !sampleMode.active,
      targetRole = targetRole,
      targetLocation = targetLocation,
      workModeId = workModeId,
    )

  val actions =
    JobFinderOnboardingActions(
      onPairDiscovered = { computer ->
        val phone = pairing ?: return@JobFinderOnboardingActions
        if (computer.savedKey != null) {
          phone.select(computer.savedKey)
        } else {
          pairWithInput(computer.address)
        }
      },
      onScanQr = {
        val phone = pairing ?: return@JobFinderOnboardingActions
        if (pairingBusy) return@JobFinderOnboardingActions
        scope.launch {
          val scanned =
            try {
              phone.scanCode()
            } catch (e: CancellationException) {
              throw e
            } catch (_: Exception) {
              pairingError = "Could not open QR scanner."
              null
            }
          if (!scanned.isNullOrBlank()) pairWithInput(scanned)
        }
      },
      onOpenManualUrl = {
        pairingError = null
        showManualUrlDialog = true
      },
      onStartSampleMode = {
        // start() restarts the process and never returns, so the guide is closed first.
        OnboardingStore.skip()
        onSkip()
        sampleMode?.start()
      },
      onCheckDesktopServer = { setupAssistant?.check() },
      onOpenDesktopSetupAssistant = { setupAssistant?.show(true) },
      onPickResume = {
        val picker = filePicker ?: return@JobFinderOnboardingActions
        val repo = ats ?: return@JobFinderOnboardingActions
        if (resumeUploading) return@JobFinderOnboardingActions
        scope.launch {
          val picked =
            try {
              picker.pickResume()
            } catch (e: CancellationException) {
              throw e
            } catch (_: Exception) {
              null
            } ?: return@launch
          resumeUploading = true
          resumeError = null
          try {
            val info = repo.uploadResume(picked.name, picked.bytes)
            resumeFileName = info.fileName
            resumeWords = info.words
          } catch (e: CancellationException) {
            throw e
          } catch (_: Exception) {
            resumeError = "Could not upload resume. Check that the desktop app is connected."
          } finally {
            resumeUploading = false
          }
        }
      },
      onOpenMatchProfile = { showProfileDialog = true },
    )

  JobFinderOnboardingContent(
    liveState = liveState,
    initialAnswers = initialAnswers,
    actions = actions,
    onComplete = { finalAnswers ->
      val enriched =
        finalAnswers
          .withText(JobFinderOnboardingKeys.TEXT_ROLE, targetRole)
          .withText(JobFinderOnboardingKeys.TEXT_LOCATION, targetLocation)
          .withOption(JobFinderOnboardingKeys.OPTION_WORK_MODE, workModeId)
      applyWorkModeFilter(workModeId)
      val summary =
        OnboardingSummary(
          hasCompletedOnboarding = true,
          primaryGoalId = enriched.selectedOption(JobFinderOnboardingKeys.STEP_GOAL),
          completedStepIds =
            listOf(
              JobFinderOnboardingKeys.STEP_GOAL,
              JobFinderOnboardingKeys.STEP_MATCH_PROFILE,
              JobFinderOnboardingKeys.STEP_READY,
            ),
          answers = enriched,
        )
      onFinished(summary)
    },
    onSkip = onSkip,
    modifier = modifier,
  )

  if (showProfileDialog) {
    MatchProfileDialog(
      initialRole = targetRole,
      initialLocation = targetLocation,
      initialWorkMode = workModeId,
      onSave = { role, location, mode ->
        targetRole = role
        targetLocation = location
        workModeId = mode
        applyWorkModeFilter(mode)
        showProfileDialog = false
      },
      onDismiss = { showProfileDialog = false },
    )
  }

  if (showManualUrlDialog) {
    ManualServerUrlDialog(
      initialValue = liveState.foundComputers.firstOrNull()?.address.orEmpty(),
      busy = pairingBusy,
      errorText = pairingError,
      onConnect = ::pairWithInput,
      onDismiss = { showManualUrlDialog = false },
    )
  }
}

/**
 * Stateless JobFinder adaptive onboarding scaffold, for [JobFinderOnboardingScreen] and previews.
 */
@Composable
internal fun JobFinderOnboardingContent(
  liveState: JobFinderOnboardingLiveState,
  initialAnswers: OnboardingAnswers = OnboardingAnswers(),
  actions: JobFinderOnboardingActions = JobFinderOnboardingActions(),
  onComplete: (OnboardingAnswers) -> Unit = {},
  onSkip: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val icons =
    JobFinderOnboardingIcons(
      radar = vectorResource(Res.drawable.ic_radar_filled),
      devices = vectorResource(Res.drawable.ic_devices_filled),
      computer = vectorResource(Res.drawable.ic_computer_filled),
      wifi = vectorResource(Res.drawable.ic_wifi_filled),
      qrScan = vectorResource(Res.drawable.ic_qr_code_scanner_filled),
      link = vectorResource(Res.drawable.ic_link_filled),
      resume = vectorResource(Res.drawable.ic_description_filled),
      work = vectorResource(Res.drawable.ic_work_filled),
      sparkle = vectorResource(Res.drawable.ic_auto_awesome_filled),
    )

  val flowState =
    rememberOnboardingFlowState(initialAnswers = initialAnswers, onComplete = onComplete) { answers
      ->
      buildJobFinderOnboardingSteps(
        answers = answers,
        live = liveState,
        icons = icons,
        actions = actions,
      )
    }

  OnboardingFlowScaffold(
    state = flowState,
    onSkip = onSkip,
    topBarTrailing = { ThemeToggleButton() },
    modifier = modifier,
  )
}

private fun pairingErrorMessage(error: PairingError): String =
  when (error) {
    PairingError.NOT_A_PAIRING_CODE ->
      "That does not look like a JobFinder address or pairing code."
    PairingError.NOT_A_LAN_ADDRESS -> "Use a local Wi-Fi address (such as 192.168.x.x:47821)."
    PairingError.DESKTOP_DID_NOT_ANSWER ->
      "Desktop did not answer. Check that JobFinder is open on the same Wi-Fi."
    PairingError.DENIED -> "Pairing request was denied on the computer."
    PairingError.EXPIRED -> "Pairing code expired. Try again."
    PairingError.BUSY -> "The desktop is already pairing with another phone."
  }

@Preview(name = "Onboarding Phone Light", widthDp = 412, heightDp = 880, showBackground = true)
@Composable
private fun JobFinderOnboardingPhoneLightPreview() {
  PreviewHost(darkTheme = false) {
    JobFinderOnboardingContent(
      liveState = JobFinderOnboardingLiveState(isPhone = true, isDesktop = false),
      initialAnswers =
        OnboardingAnswers()
          .withOption(
            JobFinderOnboardingKeys.STEP_GOAL,
            JobFinderOnboardingKeys.GOAL_PHONE_DESKTOP,
          ),
      onSkip = {},
    )
  }
}

@Preview(
  name = "Onboarding Desktop Dark",
  widthDp = 960,
  heightDp = 640,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun JobFinderOnboardingDesktopDarkPreview() {
  PreviewHost(darkTheme = true) {
    JobFinderOnboardingContent(
      liveState =
        JobFinderOnboardingLiveState(
          isPhone = false,
          isDesktop = true,
          desktopServerUrl = "http://192.168.1.20:47821",
          desktopSetupDoneCount = 6,
          desktopSetupTotalCount = 9,
          targetRole = "Senior Kotlin Engineer",
          workModeId = JobFinderOnboardingKeys.WORK_MODE_REMOTE,
        ),
      initialAnswers =
        OnboardingAnswers()
          .withOption(
            JobFinderOnboardingKeys.STEP_GOAL,
            JobFinderOnboardingKeys.GOAL_DESKTOP_SERVER,
          ),
      onSkip = {},
    )
  }
}
