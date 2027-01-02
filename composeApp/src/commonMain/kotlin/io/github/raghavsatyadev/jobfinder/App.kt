package io.github.raghavsatyadev.jobfinder

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import io.github.raghavsatyadev.appkit.diagnostics.ui.DiagnosticsHost
import io.github.raghavsatyadev.appkit.theme.ThemeRevealHost
import io.github.raghavsatyadev.appkit.updater.AppUpdates
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.common_loading
import io.github.raghavsatyadev.jobfinder.ui.components.LocalComputerOffline
import io.github.raghavsatyadev.jobfinder.ui.components.WavyProgress
import io.github.raghavsatyadev.jobfinder.ui.navigation.AppShell
import io.github.raghavsatyadev.jobfinder.ui.navigation.TopLevel
import io.github.raghavsatyadev.jobfinder.ui.onboarding.JobFinderOnboardingScreen
import io.github.raghavsatyadev.jobfinder.ui.onboarding.OnboardingStore
import io.github.raghavsatyadev.jobfinder.ui.pairing.ConnectionBanner
import io.github.raghavsatyadev.jobfinder.ui.pairing.ConnectionDoctorDialog
import io.github.raghavsatyadev.jobfinder.ui.pairing.PairingScreen
import io.github.raghavsatyadev.jobfinder.ui.platform.AiProblems
import io.github.raghavsatyadev.jobfinder.ui.platform.ConnectionDoctor
import io.github.raghavsatyadev.jobfinder.ui.platform.PhoneCopy
import io.github.raghavsatyadev.jobfinder.ui.platform.PhonePairing
import io.github.raghavsatyadev.jobfinder.ui.platform.SetupAssistant
import io.github.raghavsatyadev.jobfinder.ui.sample.SampleMode
import io.github.raghavsatyadev.jobfinder.ui.sample.SampleModeBanner
import io.github.raghavsatyadev.jobfinder.ui.settings.AiProblemsWarning
import io.github.raghavsatyadev.jobfinder.ui.setup.SetupDialog
import io.github.raghavsatyadev.jobfinder.ui.theme.AppTheme
import io.github.raghavsatyadev.jobfinder.ui.theme.savedDarkTheme
import io.github.raghavsatyadev.jobfinder.ui.update.AppUpdatePrompt
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.merge
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.getKoin

/**
 * The whole UI, the same on desktop and Android. Koin must be started first. [navigation] switches
 * to a top-level destination from outside the UI (a click on a notification). On Android the
 * pairing screen shows instead until the phone is paired with a computer, or while adding one. On
 * desktop the setup assistant shows over the app while it is open. In sample mode a banner says so.
 */
@Composable
fun App(navigation: Flow<TopLevel> = emptyFlow(), onFirstContentLoaded: () -> Unit = {}) {
  val koin = getKoin()
  val pairing = remember(koin) { koin.getOrNull<PhonePairing>() }
  val doctor = remember(koin) { koin.getOrNull<ConnectionDoctor>() }
  val copy = remember(koin) { koin.getOrNull<PhoneCopy>() }
  val setup = remember(koin) { koin.getOrNull<SetupAssistant>() }
  // Bound only in builds that update themselves from GitHub (never the Play Store build).
  val updates = remember(koin) { koin.getOrNull<AppUpdates>() }
  val dark = savedDarkTheme()
  val showOnboarding by OnboardingStore.showOnboarding.collectAsStateWithLifecycle()
  val onboardingSummary by OnboardingStore.summary.collectAsStateWithLifecycle()
  // Android reports this to the system as "fully drawn" (ReportDrawnWhen in MainActivity).
  LaunchedEffect(Unit) {
    withFrameNanos {}
    onFirstContentLoaded()
  }
  ThemeRevealHost(themeKey = io.github.raghavsatyadev.appkit.theme.AppThemeMode.of(dark)) {
    AppTheme(darkTheme = dark) {
      if (showOnboarding) {
        // Re-running the setup guide from Settings returns to Settings on Step-1 system Back.
        if (LocalNavigationEventDispatcherOwner.current != null) {
          NavigationBackHandler(
            state = rememberNavigationEventState(NavigationEventInfo.None),
            isBackEnabled = onboardingSummary.hasCompletedOnboarding,
            onBackCompleted = { OnboardingStore.dismissReplay() },
          )
        }
        JobFinderOnboardingScreen(
          onFinished = { OnboardingStore.complete(it) },
          onSkip = { OnboardingStore.dismissReplay() },
        )
      } else if (pairing == null) {
        // "Open settings" in the AI warning switches tabs the way a notification does.
        val local = remember { MutableSharedFlow<TopLevel>(extraBufferCapacity = 1) }
        val tabs = remember(navigation) { merge(navigation, local) }
        val sample = remember(koin) { koin.getOrNull<SampleMode>()?.takeIf { it.active } }
        if (sample == null) {
          AppShell(navigation = tabs)
        } else {
          Column {
            SampleModeBanner(sample)
            Box(Modifier.consumeWindowInsets(WindowInsets.statusBars)) {
              AppShell(navigation = tabs)
            }
          }
        }
        val aiProblems = remember(koin) { koin.getOrNull<AiProblems>() }
        if (aiProblems != null) {
          AiProblemsWarning(aiProblems) { local.tryEmit(TopLevel.Settings) }
        }
        if (setup != null) {
          val setupVisible by setup.visible.collectAsStateWithLifecycle()
          if (setupVisible) SetupDialog()
        }
      } else {
        val address by pairing.address.collectAsStateWithLifecycle()
        val adding by pairing.adding.collectAsStateWithLifecycle()
        val screensHolder = viewModel { ComputerScreensHolder() }
        LaunchedEffect(address) { if (address == null) screensHolder.clearAll() }
        // Back on the pairing screen opened to add a computer returns to the app.
        NavigationBackHandler(
          state = rememberNavigationEventState(NavigationEventInfo.None),
          isBackEnabled = adding,
          onBackCompleted = { pairing.showPairingScreen(false) },
        )
        AnimatedContent(address != null && !adding, label = "pairing") { paired ->
          if (paired) PairedApp(pairing, doctor, copy, screensHolder, navigation)
          else PairingScreen()
        }
      }
      if (updates != null) AppUpdatePrompt(updates)
      DiagnosticsHost()
    }
  }
}

/**
 * The app on a paired phone: a one-line banner when the computer can't be reached, a thin bar on
 * top while the phone reads from it, and the doctor.
 */
@Composable
private fun PairedApp(
  pairing: PhonePairing,
  doctor: ConnectionDoctor?,
  copy: PhoneCopy?,
  screensHolder: ComputerScreensHolder,
  navigation: Flow<TopLevel>,
) {
  val connected by pairing.connected.collectAsStateWithLifecycle()
  val computers by pairing.computers.collectAsStateWithLifecycle()
  val doctorVisible by
    (doctor?.visible ?: remember { MutableStateFlow(false) }).collectAsStateWithLifecycle()
  // The event stream takes a moment to open; only then is "not connected" news.
  var unreachable by remember { mutableStateOf(false) }
  LaunchedEffect(connected) {
    unreachable = false
    if (!connected) {
      delay(BANNER_DELAY_MS)
      unreachable = true
    }
  }
  val showBanner = unreachable && doctor != null
  Column {
    AnimatedVisibility(showBanner) {
      ConnectionBanner(
        computer = computers.firstOrNull { it.active }?.label.orEmpty(),
        onFix = { doctor?.show(true) },
      )
    }
    val activeComputerKey = computers.firstOrNull { it.active }?.key
    val screens = screensHolder.ownerFor(activeComputerKey)
    LaunchedEffect(activeComputerKey) { screensHolder.retireAllExcept(activeComputerKey) }
    Box(if (showBanner) Modifier.consumeWindowInsets(WindowInsets.statusBars) else Modifier) {
      // Each computer gets fresh screens: no list or setting from the one before stays on show.
      key(activeComputerKey) {
        CompositionLocalProvider(
          LocalViewModelStoreOwner provides screens,
          LocalComputerOffline provides unreachable,
        ) {
          AppShell(navigation = navigation)
        }
      }
      if (copy != null) {
        CopyBusyBar(
          copy,
          Modifier.align(Alignment.TopCenter).windowInsetsPadding(WindowInsets.statusBars),
        )
      }
    }
  }
  if (doctorVisible) ConnectionDoctorDialog()
}

/**
 * A thin bar while the phone reads from the computer; the screens below already show the phone's
 * copy. Shows only once a read takes [BUSY_BAR_DELAY_MS], so quick ones do not flash it.
 */
@Composable
private fun CopyBusyBar(copy: PhoneCopy, modifier: Modifier = Modifier) {
  val busy by copy.busy.collectAsStateWithLifecycle()
  var visible by remember { mutableStateOf(false) }
  LaunchedEffect(busy) {
    if (busy) delay(BUSY_BAR_DELAY_MS)
    visible = busy
  }
  AnimatedVisibility(visible, modifier.fillMaxWidth(), enter = fadeIn(), exit = fadeOut()) {
    val description = stringResource(Res.string.common_loading)
    WavyProgress(
      progress = null,
      modifier =
        Modifier.fillMaxWidth().height(4.dp).semantics { contentDescription = description },
    )
  }
}

/** The view models of one computer's screens. */
private class ComputerScreens : ViewModelStoreOwner {
  override val viewModelStore = ViewModelStore()
}

/** Keeps the active computer's [ViewModelStore] across configuration changes (rotation, theme). */
private class ComputerScreensHolder : ViewModel() {
  private val stores = mutableMapOf<String?, ComputerScreens>()

  fun ownerFor(key: String?): ViewModelStoreOwner = stores.getOrPut(key) { ComputerScreens() }

  fun retireAllExcept(key: String?) {
    val iterator = stores.entries.iterator()
    while (iterator.hasNext()) {
      val (storedKey, screens) = iterator.next()
      if (storedKey != key) {
        iterator.remove()
        screens.viewModelStore.clear()
      }
    }
  }

  fun clearAll() {
    val all = stores.values.toList()
    stores.clear()
    all.forEach { it.viewModelStore.clear() }
  }

  override fun onCleared() {
    clearAll()
  }
}

private const val BANNER_DELAY_MS = 6_000L
private const val BUSY_BAR_DELAY_MS = 300L
