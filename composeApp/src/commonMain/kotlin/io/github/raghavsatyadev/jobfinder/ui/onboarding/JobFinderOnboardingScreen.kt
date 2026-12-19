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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import io.github.raghavsatyadev.jobfinder.resources.onboarding_phone_scan_error
import io.github.raghavsatyadev.jobfinder.resources.onboarding_resume_upload_error
import io.github.raghavsatyadev.jobfinder.shared.api.ApiFailure
import io.github.raghavsatyadev.jobfinder.shared.model.ResumeInfo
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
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
  val scope = rememberCoroutineScope()

  val pairedAddress by
    (pairing?.address ?: remember { MutableStateFlow(null) }).collectAsStateWithLifecycle()
  val phoneConnected by
    (pairing?.connected ?: remember { MutableStateFlow(false) }).collectAsStateWithLifecycle()
  val savedComputers by
    (pairing?.computers ?: remember { MutableStateFlow(emptyList()) }).collectAsStateWithLifecycle()
  var foundComputers by remember { mutableStateOf<List<FoundComputer>>(emptyList()) }
  var pairingBusy by remember { mutableStateOf(false) }
  var approvalCode by remember { mutableStateOf<String?>(null) }
  var pairingError by remember { mutableStateOf<String?>(null) }
  var pairingJob by remember { mutableStateOf<Job?>(null) }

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

  var resumeInfo by remember { mutableStateOf<ResumeInfo?>(null) }
  var resumeUploading by remember { mutableStateOf(false) }
  var resumeError by remember { mutableStateOf<String?>(null) }

  LaunchedEffect(ats, pairedAddress) {
    if (ats == null) return@LaunchedEffect
    try {
      resumeInfo = ats.getResume()
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {
      // Offline phone before pairing: ignore silently.
    }
  }

  fun pairWithInput(raw: String) {
    val phone = pairing ?: return
    if (pairingBusy || raw.isBlank()) return
    pairingJob?.cancel()
    pairingJob = scope.launch {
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
          io.github.raghavsatyadev.jobfinder.ui.platform.PairingError.DESKTOP_DID_NOT_ANSWER
        }
      pairingBusy = false
      approvalCode = null
      if (error != null) {
        pairingError = getString(error.messageResource)
      }
    }
  }

  val isPhone = pairing != null
  val isDesktop = desktop != null

  val liveState =
    JobFinderOnboardingLiveState(
      isPhone = isPhone,
      isDesktop = isDesktop,
      pairedComputerLabel = savedComputers.firstOrNull { it.active }?.label,
      pairedAddress = pairedAddress,
      phoneConnected = phoneConnected,
      foundComputers = foundComputers,
      pairingBusy = pairingBusy,
      approvalCode = approvalCode,
      pairingError = pairingError,
      connectionChecks = connectionChecks,
      checkingConnection = checkingConnection,
      notificationsGranted = notificationsGranted,
      notificationsPermanentlyDenied = notificationsDenied,
      desktopPairing = desktopPairing,
      setupSteps = setupSteps,
      modelBytes = setupAssistant?.modelBytes,
      modelTooBig = modelTooBig,
      resumeInfo = resumeInfo,
      resumeUploading = resumeUploading,
      resumeError = resumeError,
      canPickResume = filePicker != null && ats != null && (!isPhone || pairedAddress != null),
      canStartSampleMode = sampleMode != null && !sampleMode.active,
      nowMillis = clock?.now() ?: 0L,
    )

  val actions =
    JobFinderOnboardingActions(
      onPairDiscovered = { computer ->
        val phone = pairing ?: return@JobFinderOnboardingActions
        pairingError = null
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
          pairingError = null
          val scanned =
            try {
              phone.scanCode()
            } catch (e: CancellationException) {
              throw e
            } catch (_: Exception) {
              pairingError = getString(Res.string.onboarding_phone_scan_error)
              null
            }
          if (!scanned.isNullOrBlank()) pairWithInput(scanned)
        }
      },
      onPairAddress = ::pairWithInput,
      onCancelPairing = {
        pairingJob?.cancel()
        pairingBusy = false
        approvalCode = null
        pairingError = null
      },
      onCheckPhoneConnection = { checkTrigger++ },
      onOpenWifiSettings = { doctor?.openWifiSettings() },
      onStartSampleMode = {
        OnboardingStore.skip()
        onSkip()
        sampleMode?.start()
      },
      onRequestNotifications = { notifications?.request() },
      onOpenNotificationSettings = { notifications?.openSettings() },
      onCheckDesktopServer = { setupAssistant?.check() },
      onActDesktopStep = { kind -> setupAssistant?.act(kind) },
      onFixDesktopNetworkAndFirewall = {
        setupAssistant?.fix(setOf(SetupStepKind.NETWORK, SetupStepKind.FIREWALL))
      },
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
            resumeInfo = repo.uploadResume(picked.name, picked.bytes)
          } catch (e: CancellationException) {
            throw e
          } catch (e: Exception) {
            resumeError =
              (e as? ApiFailure)?.message ?: getString(Res.string.onboarding_resume_upload_error)
          } finally {
            resumeUploading = false
          }
        }
      },
      onRemoveResume = {
        val repo = ats ?: return@JobFinderOnboardingActions
        if (resumeUploading) return@JobFinderOnboardingActions
        scope.launch {
          resumeError = null
          try {
            repo.deleteResume()
            resumeInfo = null
          } catch (e: CancellationException) {
            throw e
          } catch (e: Exception) {
            resumeError = (e as? ApiFailure)?.message
          }
        }
      },
    )

  JobFinderOnboardingContent(
    liveState = liveState,
    initialAnswers = savedSummary.answers,
    actions = actions,
    onComplete = { finalAnswers, stepIds ->
      onFinished(
        OnboardingSummary(
          hasCompletedOnboarding = true,
          completedStepIds = stepIds,
          answers = finalAnswers.withoutSecrets(),
        )
      )
    },
    onSkip = onSkip,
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
