package io.github.raghavsatyadev.jobfinder.ui.onboarding

import com.russhwolf.settings.Settings
import io.github.raghavsatyadev.appkit.onboarding.OnboardingPreferences
import io.github.raghavsatyadev.appkit.onboarding.OnboardingSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Step and answer keys shared across JobFinder's setup guide. */
object JobFinderOnboardingKeys {
  const val STEP_TOUR = "tour"
  const val STEP_RESUME = "resume"
  const val STEP_PHONE_PAIR = "phone_pair"
  const val STEP_NOTIFICATIONS = "notifications"
  const val STEP_DESKTOP_SERVER = "desktop_server"
  const val STEP_DESKTOP_PHONE_LINK = "desktop_phone_link"
  const val STEP_READY = "ready"

  const val TEXT_SERVER_ADDRESS = "server_address"
  const val FLAG_SWITCH_COMPUTER = "switch_computer"
  const val TEXT_COPIED_TARGET = "copied_target"
}

/**
 * Uses [store] for setup-guide persistence instead of the no-arg default. On Android, pass a
 * `SharedPreferencesSettings(..., commit = true)` so writes survive an immediate process restart.
 */
fun useOnboardingSettings(store: Settings) {
  OnboardingStore.useSettings(store)
}

/**
 * Marks a setup guide that was never finished as done. A function, so app modules can call it
 * without AppKit's onboarding types on their classpath.
 */
fun closeUnfinishedSetupGuide() {
  if (!OnboardingStore.summary.value.hasCompletedOnboarding) OnboardingStore.skip()
}

/**
 * Exposes setup-guide visibility without exposing [OnboardingStore]'s AppKit supertypes to app
 * modules.
 */
fun setupGuideShowing(): StateFlow<Boolean> = OnboardingStore.showOnboarding

private val connectStepShown = MutableStateFlow(false)

/**
 * True once the guide has shown its connect step, which explains why the local network is needed.
 */
fun setupGuideConnectStepShown(): StateFlow<Boolean> = connectStepShown.asStateFlow()

internal fun markConnectStepShown() {
  connectStepShown.value = true
}

/**
 * Persists JobFinder's onboarding completion locally on this device via Multiplatform Settings, and
 * drives first-launch & Settings replay.
 */
object OnboardingStore : OnboardingPreferences {
  private const val KEY_COMPLETED = "onboarding.completed"
  private const val KEY_STEPS = "onboarding.completedSteps"

  private var settingsOverride: Settings? = null
  private val defaultSettings: Settings? by lazy {
    try {
      Settings()
    } catch (_: Exception) {
      null
    }
  }
  private val settings: Settings?
    get() = settingsOverride ?: defaultSettings

  private val _summary by lazy { MutableStateFlow(loadSummary()) }
  val summary: StateFlow<OnboardingSummary>
    get() = _summary.asStateFlow()

  private val _showOnboarding by lazy { MutableStateFlow(!_summary.value.hasCompletedOnboarding) }
  val showOnboarding: StateFlow<Boolean>
    get() = _showOnboarding.asStateFlow()

  internal fun useSettings(store: Settings) {
    settingsOverride = store
    val loaded = loadSummary()
    _summary.value = loaded
    _showOnboarding.value = !loaded.hasCompletedOnboarding
  }

  override suspend fun readSummary(): OnboardingSummary = _summary.value

  override suspend fun saveSummary(summary: OnboardingSummary) {
    persist(summary)
    _summary.value = summary
    _showOnboarding.value = !summary.hasCompletedOnboarding
  }

  override suspend fun resetOnboarding() {
    settings?.putBoolean(KEY_COMPLETED, false)
    _summary.value = _summary.value.copy(hasCompletedOnboarding = false)
    _showOnboarding.value = true
  }

  fun complete(summary: OnboardingSummary) {
    val done = summary.copy(hasCompletedOnboarding = true)
    persist(done)
    _summary.value = done
    _showOnboarding.value = false
  }

  fun skip() {
    val done = _summary.value.copy(hasCompletedOnboarding = true)
    persist(done)
    _summary.value = done
    _showOnboarding.value = false
  }

  /** Re-opens the setup guide from Settings ("Re-run Setup Guide"). */
  fun requestReplay() {
    _showOnboarding.value = true
  }

  /** Closes a replayed onboarding session without losing previously saved answers. */
  fun dismissReplay() {
    if (!_summary.value.hasCompletedOnboarding) {
      skip()
    } else {
      _showOnboarding.value = false
    }
  }

  private fun loadSummary(): OnboardingSummary {
    val store = settings ?: return OnboardingSummary(hasCompletedOnboarding = true)
    val completed = store.getBoolean(KEY_COMPLETED, false)
    val steps = store.getStringOrNull(KEY_STEPS)?.split(",")?.filter { it.isNotBlank() }.orEmpty()

    return OnboardingSummary(
      hasCompletedOnboarding = completed,
      completedStepIds = steps,
    )
  }

  private fun persist(summary: OnboardingSummary) {
    val store = settings ?: return
    store.putBoolean(KEY_COMPLETED, summary.hasCompletedOnboarding)
    store.putString(KEY_STEPS, summary.completedStepIds.joinToString(","))
  }
}
