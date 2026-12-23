@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.jobfinder.ui.onboarding

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.raghavsatyadev.appkit.onboarding.OnboardingAnswers
import io.github.raghavsatyadev.appkit.onboarding.OnboardingFlowScaffold
import io.github.raghavsatyadev.appkit.onboarding.OnboardingFlowState
import io.github.raghavsatyadev.appkit.onboarding.OnboardingSummary
import io.github.raghavsatyadev.appkit.onboarding.rememberOnboardingFlowState
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ic_description_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_devices_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_notifications_active_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_radar_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_security_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_work_filled
import io.github.raghavsatyadev.jobfinder.shared.repository.AtsRepository
import io.github.raghavsatyadev.jobfinder.ui.jobs.JobsClock
import io.github.raghavsatyadev.jobfinder.ui.platform.ConnectionDoctor
import io.github.raghavsatyadev.jobfinder.ui.platform.DesktopFeatures
import io.github.raghavsatyadev.jobfinder.ui.platform.DoctorCheck
import io.github.raghavsatyadev.jobfinder.ui.platform.FilePicker
import io.github.raghavsatyadev.jobfinder.ui.platform.FoundComputer
import io.github.raghavsatyadev.jobfinder.ui.platform.LocalModels
import io.github.raghavsatyadev.jobfinder.ui.platform.ModelTier
import io.github.raghavsatyadev.jobfinder.ui.platform.NotificationPermission
import io.github.raghavsatyadev.jobfinder.ui.platform.PairingInfo
import io.github.raghavsatyadev.jobfinder.ui.platform.PhonePairing
import io.github.raghavsatyadev.jobfinder.ui.platform.SetupAssistant
import io.github.raghavsatyadev.jobfinder.ui.platform.SetupStep
import io.github.raghavsatyadev.jobfinder.ui.platform.SetupStepKind
import io.github.raghavsatyadev.jobfinder.ui.platform.SetupStepState
import io.github.raghavsatyadev.jobfinder.ui.sample.SampleMode
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import io.github.raghavsatyadev.jobfinder.ui.theme.ThemeToggleButton
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.getKoin

/**
 * Stateful onboarding screen wired to JobFinder's live platform services (Desktop resume/AI/server
 * checks + QR link, Phone LAN/QR discovery + live connection check + notifications).
 */
@Composable
fun JobFinderOnboardingScreen(
  onFinished: (OnboardingSummary) -> Unit,
  onSkip: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val koin = getKoin()
  val pairing = remember(koin) { koin.getOrNull<PhonePairing>() }
  val doctor = remember(koin) { koin.getOrNull<ConnectionDoctor>() }
  val notifications = remember(koin) { koin.getOrNull<NotificationPermission>() }
  val desktop = remember(koin) { koin.getOrNull<DesktopFeatures>() }
  val setupAssistant = remember(koin) { koin.getOrNull<SetupAssistant>() }
  val models = remember(koin) { koin.getOrNull<LocalModels>() }
  val ats = remember(koin) { koin.getOrNull<AtsRepository>() }
  val filePicker = remember(koin) { koin.getOrNull<FilePicker>() }
  val sampleMode = remember(koin) { koin.getOrNull<SampleMode>() }
  val clock = remember(koin) { koin.getOrNull<JobsClock>() }
  val savedSummary by OnboardingStore.summary.collectAsStateWithLifecycle()
  val session = viewModel { OnboardingSessionViewModel(pairing, ats, filePicker) }
  val sessionState by session.state.collectAsStateWithLifecycle()
  var started by rememberSaveable { mutableStateOf(false) }
  LaunchedEffect(Unit) {
    if (!started) {
      started = true
      session.onScreenEntered()
    }
  }

  val pairedAddress by
    (pairing?.address ?: remember { MutableStateFlow(null) }).collectAsStateWithLifecycle()
  val phoneConnected by
    (pairing?.connected ?: remember { MutableStateFlow(false) }).collectAsStateWithLifecycle()
  val savedComputers by
    (pairing?.computers ?: remember { MutableStateFlow(emptyList()) }).collectAsStateWithLifecycle()
  var foundComputers by remember { mutableStateOf<List<FoundComputer>>(emptyList()) }

  var connectionChecks by remember { mutableStateOf<List<DoctorCheck>>(emptyList()) }
  var checkingConnection by remember { mutableStateOf(false) }
  var checkTrigger by remember { mutableIntStateOf(0) }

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

  LaunchedEffect(doctor, pairedAddress, checkTrigger) {
    if (doctor == null || pairedAddress == null) {
      connectionChecks = emptyList()
      checkingConnection = false
      return@LaunchedEffect
    }
    checkingConnection = true
    try {
      doctor.run().collect { connectionChecks = it }
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {
      // Doctor checks report failures inside DoctorCheck entries.
    } finally {
      checkingConnection = false
    }
  }

  val notificationsGranted by
    (notifications?.granted ?: remember { MutableStateFlow(false) }).collectAsStateWithLifecycle()
  val notificationsDenied by
    (notifications?.permanentlyDenied ?: remember { MutableStateFlow(false) })
      .collectAsStateWithLifecycle()

  val desktopPairing by
    (desktop?.pairing ?: remember { MutableStateFlow(null) }).collectAsStateWithLifecycle()
  val setupSteps by
    (setupAssistant?.steps ?: remember { MutableStateFlow(emptyList()) })
      .collectAsStateWithLifecycle()

  val modelTooBig by
    produceState(false, models) {
      value =
        try {
          when (models?.profile()?.tier) {
            ModelTier.MEDIUM,
            ModelTier.SMALL,
            ModelTier.ONLINE -> true
            else -> false
          }
        } catch (e: CancellationException) {
          throw e
        } catch (_: Exception) {
          false
        }
    }

  LaunchedEffect(pairedAddress) { session.refreshResumeIfNeeded(pairedAddress) }

  // Not "has pairing": in sample mode the phone has no pairing either.
  val isDesktop = desktop != null
  val isPhone = !isDesktop

  val liveState =
    JobFinderOnboardingLiveState(
      isPhone = isPhone,
      isDesktop = isDesktop,
      pairedComputerLabel = savedComputers.firstOrNull { it.active }?.label,
      pairedAddress = pairedAddress,
      phoneConnected = phoneConnected,
      foundComputers = foundComputers,
      pairingBusy = sessionState.pairingBusy,
      approvalCode = sessionState.approvalCode,
      pairingError = sessionState.pairingError,
      connectionChecks = connectionChecks,
      checkingConnection = checkingConnection,
      notificationsGranted = notificationsGranted,
      notificationsPermanentlyDenied = notificationsDenied,
      desktopPairing = desktopPairing,
      setupSteps = setupSteps,
      modelBytes = setupAssistant?.modelBytes,
      modelTooBig = modelTooBig,
      resumeInfo = sessionState.resumeInfo,
      resumeUploading = sessionState.resumeUploading,
      resumeError = sessionState.resumeError,
      canPickResume = filePicker != null && ats != null && (!isPhone || pairedAddress != null),
      canStartSampleMode = sampleMode != null && !sampleMode.active,
      sampleModeActive = sampleMode?.active == true,
      nowMillis = clock?.now() ?: 0L,
    )

  val actions =
    JobFinderOnboardingActions(
      onPairDiscovered = session::pairDiscovered,
      onScanQr = session::scanQr,
      onPairAddress = session::pairWithInput,
      onCancelPairing = session::cancelPairing,
      onCheckPhoneConnection = { checkTrigger++ },
      onOpenWifiSettings = { doctor?.openWifiSettings() },
      onStartSampleMode = {
        session.cancelPairing()
        session.clearErrors()
        OnboardingStore.skip()
        onSkip()
        sampleMode?.start()
      },
      onExitSampleMode = {
        onSkip()
        sampleMode?.exit()
      },
      onRequestNotifications = { notifications?.request() },
      onOpenNotificationSettings = { notifications?.openSettings() },
      onCheckDesktopServer = { setupAssistant?.check() },
      onActDesktopStep = { kind -> setupAssistant?.act(kind) },
      onFixDesktopNetworkAndFirewall = {
        setupAssistant?.fix(setOf(SetupStepKind.NETWORK, SetupStepKind.FIREWALL))
      },
      onPickResume = session::pickAndUploadResume,
      onRemoveResume = session::removeResume,
    )

  JobFinderOnboardingContent(
    liveState = liveState,
    initialAnswers = savedSummary.answers,
    actions = actions,
    onComplete = { finalAnswers, stepIds ->
      session.cancelPairing()
      session.clearErrors()
      onFinished(
        OnboardingSummary(
          hasCompletedOnboarding = true,
          completedStepIds = stepIds,
          answers = finalAnswers.withoutSecrets(),
        )
      )
    },
    onSkip = {
      session.cancelPairing()
      session.clearErrors()
      onSkip()
    },
    modifier = modifier,
  )
}

/** Stateless JobFinder onboarding scaffold, for [JobFinderOnboardingScreen] and previews. */
@Composable
internal fun JobFinderOnboardingContent(
  liveState: JobFinderOnboardingLiveState,
  initialAnswers: OnboardingAnswers = OnboardingAnswers(),
  actions: JobFinderOnboardingActions = JobFinderOnboardingActions(),
  onComplete: (OnboardingAnswers, List<String>) -> Unit = { _, _ -> },
  onSkip: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val icons =
    JobFinderOnboardingIcons(
      radar = vectorResource(Res.drawable.ic_radar_filled),
      devices = vectorResource(Res.drawable.ic_devices_filled),
      resume = vectorResource(Res.drawable.ic_description_filled),
      work = vectorResource(Res.drawable.ic_work_filled),
      notifications = vectorResource(Res.drawable.ic_notifications_active_filled),
      shield = vectorResource(Res.drawable.ic_security_filled),
    )

  val strings = rememberOnboardingStrings()
  lateinit var flowState: OnboardingFlowState
  flowState =
    rememberOnboardingFlowState(
      initialAnswers = initialAnswers,
      onComplete = { answers -> onComplete(answers, flowState.steps.map { it.id }) },
    ) {
      buildJobFinderOnboardingSteps(
        live = liveState,
        icons = icons,
        actions = actions,
        strings = strings,
      )
    }

  OnboardingFlowScaffold(
    state = flowState,
    onSkip = onSkip,
    topBarTrailing = { ThemeToggleButton() },
    modifier = modifier,
  )
}

@Preview(name = "Onboarding Phone Light", widthDp = 412, heightDp = 880, showBackground = true)
@Composable
private fun JobFinderOnboardingPhoneLightPreview() {
  PreviewHost(darkTheme = false) {
    JobFinderOnboardingContent(
      liveState = JobFinderOnboardingLiveState(isPhone = true, isDesktop = false),
      onSkip = {},
    )
  }
}

@Preview(
  name = "Onboarding Phone Dark",
  widthDp = 412,
  heightDp = 880,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun JobFinderOnboardingPhoneDarkPreview() {
  PreviewHost(darkTheme = true) {
    JobFinderOnboardingContent(
      liveState =
        JobFinderOnboardingLiveState(
          isPhone = true,
          isDesktop = false,
          pairedComputerLabel = "WORKSTATION",
          pairedAddress = "192.168.1.20:47821",
          phoneConnected = true,
          notificationsGranted = true,
        ),
      onSkip = {},
    )
  }
}

@Preview(name = "Onboarding Desktop Light", widthDp = 960, heightDp = 640, showBackground = true)
@Composable
private fun JobFinderOnboardingDesktopLightPreview() {
  PreviewHost(darkTheme = false) {
    JobFinderOnboardingContent(
      liveState =
        JobFinderOnboardingLiveState(
          isPhone = false,
          isDesktop = true,
          desktopPairing =
            PairingInfo("http://192.168.1.20:47821", """{"url":"http://192.168.1.20:47821"}"""),
          setupSteps = SetupStepKind.entries.map { SetupStep(it, SetupStepState.DONE) },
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
          desktopPairing =
            PairingInfo("http://192.168.1.20:47821", """{"url":"http://192.168.1.20:47821"}"""),
          setupSteps = SetupStepKind.entries.map { SetupStep(it, SetupStepState.DONE) },
        ),
      onSkip = {},
    )
  }
}
