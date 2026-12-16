package io.github.raghavsatyadev.jobfinder.ui.onboarding

import com.russhwolf.settings.Settings
import io.github.raghavsatyadev.appkit.onboarding.OnboardingAnswers
import io.github.raghavsatyadev.appkit.onboarding.OnboardingPreferences
import io.github.raghavsatyadev.appkit.onboarding.OnboardingSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Step and answer keys shared across JobFinder's adaptive onboarding journey. */
object JobFinderOnboardingKeys {
  const val STEP_GOAL = "goal"
  const val STEP_PHONE_PAIR = "phone_pair"
  const val STEP_DESKTOP_SERVER = "desktop_server"
  const val STEP_DISCOVER_TOUR = "discover_tour"
  const val STEP_MATCH_PROFILE = "match_profile"
  const val STEP_READY = "ready"

  const val GOAL_DISCOVER = "discover_device"
  const val GOAL_PHONE_DESKTOP = "phone_desktop"
  const val GOAL_DESKTOP_SERVER = "desktop_server"

  const val TEXT_ROLE = "target_role"
  const val TEXT_LOCATION = "target_location"
  const val OPTION_WORK_MODE = "work_mode"

  const val WORK_MODE_ANY = "any"
  const val WORK_MODE_REMOTE = "remote"
  const val WORK_MODE_HYBRID = "hybrid"
  const val WORK_MODE_ONSITE = "onsite"
}

/**
 * Marks a setup guide that was never finished as done. A function, so app modules can call it
 * without AppKit's onboarding types on their classpath.
 */
fun closeUnfinishedSetupGuide() {
  if (!OnboardingStore.summary.value.hasCompletedOnboarding) OnboardingStore.skip()
}

/**
 * Persists JobFinder's onboarding completion, chosen device/role path, and initial match profile
 * locally on this device via Multiplatform Settings, and drives first-launch & Settings replay.
 */
object OnboardingStore : OnboardingPreferences {
  private const val KEY_COMPLETED = "onboarding.completed"
  private const val KEY_GOAL = "onboarding.goal"
  private const val KEY_ROLE = "onboarding.targetRole"
  private const val KEY_LOCATION = "onboarding.targetLocation"
  private const val KEY_WORK_MODE = "onboarding.workMode"
  private const val KEY_STEPS = "onboarding.completedSteps"

  private val settings: Settings? by lazy {
    try {
      Settings()
    } catch (_: Exception) {
      null
    }
  }

  private val _summary by lazy { MutableStateFlow(loadSummary()) }
  val summary: StateFlow<OnboardingSummary>
    get() = _summary.asStateFlow()

  private val _showOnboarding by lazy { MutableStateFlow(!_summary.value.hasCompletedOnboarding) }
  val showOnboarding: StateFlow<Boolean>
    get() = _showOnboarding.asStateFlow()

  val targetRole: String
    get() = _summary.value.answers.text(JobFinderOnboardingKeys.TEXT_ROLE).orEmpty()

  val targetLocation: String
    get() = _summary.value.answers.text(JobFinderOnboardingKeys.TEXT_LOCATION).orEmpty()

  val workModeId: String
    get() =
      _summary.value.answers.selectedOption(JobFinderOnboardingKeys.OPTION_WORK_MODE)
        ?: JobFinderOnboardingKeys.WORK_MODE_ANY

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

  /** Re-opens the adaptive onboarding journey from Settings ("Re-run Setup Guide"). */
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
    val goal = store.getStringOrNull(KEY_GOAL)
    val role = store.getStringOrNull(KEY_ROLE).orEmpty()
    val location = store.getStringOrNull(KEY_LOCATION).orEmpty()
    val workMode = store.getStringOrNull(KEY_WORK_MODE) ?: JobFinderOnboardingKeys.WORK_MODE_ANY
    val steps = store.getStringOrNull(KEY_STEPS)?.split(",")?.filter { it.isNotBlank() }.orEmpty()

    var answers = OnboardingAnswers()
    if (!goal.isNullOrBlank()) {
      answers = answers.withOption(JobFinderOnboardingKeys.STEP_GOAL, goal)
    }
    if (role.isNotBlank()) {
      answers = answers.withText(JobFinderOnboardingKeys.TEXT_ROLE, role)
    }
    if (location.isNotBlank()) {
      answers = answers.withText(JobFinderOnboardingKeys.TEXT_LOCATION, location)
    }
    answers = answers.withOption(JobFinderOnboardingKeys.OPTION_WORK_MODE, workMode)

    return OnboardingSummary(
      hasCompletedOnboarding = completed,
      primaryGoalId = goal,
      completedStepIds = steps,
      answers = answers,
    )
  }

  private fun persist(summary: OnboardingSummary) {
    val store = settings ?: return
    store.putBoolean(KEY_COMPLETED, summary.hasCompletedOnboarding)
    val goal =
      summary.primaryGoalId ?: summary.answers.selectedOption(JobFinderOnboardingKeys.STEP_GOAL)
    if (!goal.isNullOrBlank()) store.putString(KEY_GOAL, goal)
    val role = summary.answers.text(JobFinderOnboardingKeys.TEXT_ROLE).orEmpty()
    store.putString(KEY_ROLE, role)
    val location = summary.answers.text(JobFinderOnboardingKeys.TEXT_LOCATION).orEmpty()
    store.putString(KEY_LOCATION, location)
    val workMode =
      summary.answers.selectedOption(JobFinderOnboardingKeys.OPTION_WORK_MODE)
        ?: JobFinderOnboardingKeys.WORK_MODE_ANY
    store.putString(KEY_WORK_MODE, workMode)
    store.putString(KEY_STEPS, summary.completedStepIds.joinToString(","))
  }
}
