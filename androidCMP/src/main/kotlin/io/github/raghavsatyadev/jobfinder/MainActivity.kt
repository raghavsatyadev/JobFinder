package io.github.raghavsatyadev.jobfinder

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.ReportDrawnWhen
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import io.github.raghavsatyadev.appkit.lan.LocalNetworkAccess
import io.github.raghavsatyadev.jobfinder.ui.navigation.TopLevel
import io.github.raghavsatyadev.jobfinder.ui.onboarding.setupGuideConnectStepShown
import io.github.raghavsatyadev.jobfinder.ui.onboarding.setupGuideShowing
import io.github.raghavsatyadev.jobfinder.ui.platform.PhonePairing
import io.github.raghavsatyadev.jobfinder.ui.theme.savedDarkTheme
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.koin.android.ext.android.getKoin
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {
  /** Not bound in sample mode, where there is no computer to pair with. */
  private val pairing: PhonePairing? by lazy { getKoin().getOrNull() }
  private val filePicker: AndroidFilePicker? by lazy { getKoin().getOrNull() }
  private val navigationChannel = Channel<TopLevel>(Channel.CONFLATED)
  private val navigation = navigationChannel.receiveAsFlow()
  private val localNetwork: LocalNetworkAccess by inject()
  private val notifications: AndroidNotificationPermission by inject()
  private val launchNotificationPrompt: () -> Unit = {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
  }
  private val notificationPermission =
    registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      notifications.onPermissionResult(granted)
    }
  private val localNetworkPermission =
    registerForActivityResult(ActivityResultContracts.RequestPermission()) {
      localNetwork.onAnswered()
    }

  override fun onCreate(savedInstanceState: Bundle?) {
    // Before super.onCreate: swaps Theme.JobFinder.Starting for the app theme once the first frame
    // is ready, and plays the animated brand icon on Android 12+.
    installSplashScreen()
    enableEdgeToEdge()
    super.onCreate(savedInstanceState)
    if (savedInstanceState == null) handle(intent)
    filePicker?.attach(this)
    notifications.attach(launchNotificationPrompt)
    setContent {
      // Tells the system (and macrobenchmarks) when the first screen is drawn: TTFD / fully drawn.
      var firstContentLoaded by remember { mutableStateOf(false) }
      ReportDrawnWhen { firstContentLoaded }
      // Test tags become resource ids, so Maestro flows and macrobenchmarks can find job cards.
      Box(Modifier.semantics { testTagsAsResourceId = true }) {
        App(navigation = navigation, onFirstContentLoaded = { firstContentLoaded = true })
      }
      // Status and navigation bar icons follow the app's saved light/dark choice.
      val dark = savedDarkTheme()
      LaunchedEffect(dark) {
        val bars = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark }
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
      }
    }
    pairing?.let(::watchPairing)
  }

  private fun watchPairing(pairing: PhonePairing) {
    // On the pairing screen, ask for the local network before looking for computers. During the
    // setup guide, wait for the connect step, which explains why.
    lifecycleScope.launch {
      repeatOnLifecycle(Lifecycle.State.STARTED) {
        combine(
            pairing.address,
            pairing.adding,
            setupGuideShowing(),
            setupGuideConnectStepShown(),
          ) { address, adding, onboarding, connectStep ->
            (address == null || adding) && (!onboarding || connectStep)
          }
          .first { it }
        askForLocalNetwork()
      }
    }
    // Once paired outside onboarding, ask to show new-job notifications.
    lifecycleScope.launch {
      repeatOnLifecycle(Lifecycle.State.STARTED) {
        combine(pairing.address, setupGuideShowing()) { address, onboarding ->
            address != null && !onboarding
          }
          .first { it }
        askForNotifications()
      }
    }
  }

  override fun onResume() {
    super.onResume()
    notifications.refresh()
  }

  override fun onDestroy() {
    filePicker?.detach(this)
    notifications.detach(launchNotificationPrompt)
    super.onDestroy()
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    handle(intent)
  }

  private fun handle(intent: Intent) {
    if (intent.action == ACTION_OPEN_JOBS) navigationChannel.trySend(TopLevel.Jobs)
    // Any app can send this link to a debug build, so it never replaces an existing pairing.
    val pairing = pairing ?: return
    debugPairingCode(intent)
      ?.takeIf { pairing.address.value == null }
      ?.let { code -> lifecycleScope.launch { pairing.pair(code) } }
  }

  private fun askForLocalNetwork() {
    if (!localNetwork.needed || localNetwork.granted() || askedLocalNetwork) {
      localNetwork.onAnswered()
      return
    }
    askedLocalNetwork = true
    localNetworkPermission.launch(LocalNetworkAccess.PERMISSION)
  }

  private fun askForNotifications() {
    if (
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        !asked &&
        ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
          PackageManager.PERMISSION_GRANTED
    ) {
      asked = true
      notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
  }

  companion object {
    /** Opens the jobs list (the new-jobs notification). */
    const val ACTION_OPEN_JOBS = "io.github.raghavsatyadev.jobfinder.OPEN_JOBS"

    /** Asked once per process; Android stops showing the prompt after two refusals anyway. */
    private var asked = false
    private var askedLocalNetwork = false
  }
}
