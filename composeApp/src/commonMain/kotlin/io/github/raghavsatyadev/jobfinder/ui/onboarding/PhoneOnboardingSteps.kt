package io.github.raghavsatyadev.jobfinder.ui.onboarding

import androidx.compose.runtime.LaunchedEffect
import io.github.raghavsatyadev.appkit.onboarding.OnboardingFeature
import io.github.raghavsatyadev.appkit.onboarding.OnboardingStep
import io.github.raghavsatyadev.appkit.onboarding.OnboardingSummaryHighlight

internal fun buildPhoneOnboardingSteps(
  live: JobFinderOnboardingLiveState,
  icons: JobFinderOnboardingIcons,
  actions: JobFinderOnboardingActions,
  strings: JobFinderOnboardingStrings,
): List<OnboardingStep> =
  listOf(
    phoneTourStep(icons, strings),
    phoneConnectStep(live, actions, strings),
    phoneNotificationStep(live, icons, actions, strings),
    phoneReadyStep(live, icons, strings),
  )

private fun phoneTourStep(
  icons: JobFinderOnboardingIcons,
  strings: JobFinderOnboardingStrings,
): OnboardingStep.WalkthroughStep =
  OnboardingStep.WalkthroughStep(
    id = JobFinderOnboardingKeys.STEP_TOUR,
    eyebrow = strings.eyebrowWelcome,
    title = strings.phoneTourTitle,
    subtitle = strings.phoneTourSubtitle,
    features =
      listOf(
        OnboardingFeature(
          title = strings.phoneFeatureFeedTitle,
          description = strings.phoneFeatureFeedDesc,
          icon = icons.work,
        ),
        OnboardingFeature(
          title = strings.phoneFeatureAtsTitle,
          description = strings.phoneFeatureAtsDesc,
          icon = icons.resume,
        ),
        OnboardingFeature(
          title = strings.phoneFeatureSyncTitle,
          description = strings.phoneFeatureSyncDesc,
          icon = icons.devices,
        ),
      ),
  )

private fun phoneConnectStep(
  live: JobFinderOnboardingLiveState,
  actions: JobFinderOnboardingActions,
  strings: JobFinderOnboardingStrings,
): OnboardingStep.CustomStep =
  OnboardingStep.CustomStep(
    id = JobFinderOnboardingKeys.STEP_PHONE_PAIR,
    title = strings.phoneConnectTitle,
    subtitle = strings.phoneConnectSubtitle,
  ) {
    LaunchedEffect(Unit) { markConnectStepShown() }
    PhoneConnectStepBody(
      live = live,
      answers = answers,
      onUpdateAnswers = ::updateAnswers,
      actions = actions,
    )
  }

private fun phoneNotificationStep(
  live: JobFinderOnboardingLiveState,
  icons: JobFinderOnboardingIcons,
  actions: JobFinderOnboardingActions,
  strings: JobFinderOnboardingStrings,
): OnboardingStep.PermissionStep =
  OnboardingStep.PermissionStep(
    id = JobFinderOnboardingKeys.STEP_NOTIFICATIONS,
    eyebrow = strings.eyebrowOptional,
    title = strings.notifTitle,
    subtitle = strings.notifSubtitle,
    granted = live.notificationsGranted,
    actionLabel = strings.notifAction,
    onRequest = actions.onRequestNotifications,
    required = false,
    grantedLabel = strings.notifGranted,
    notNowLabel = strings.notifNotNow,
    deniedMessage =
      if (!live.notificationsGranted && live.notificationsPermanentlyDenied) strings.notifDenied
      else null,
    settingsLabel = strings.notifSettings,
    onOpenSettings = actions.onOpenNotificationSettings,
    reasons =
      listOf(
        OnboardingFeature(
          title = strings.notifReasonBatchesTitle,
          description = strings.notifReasonBatchesDesc,
          icon = icons.notifications,
        ),
        OnboardingFeature(
          title = strings.notifReasonControlTitle,
          description = strings.notifReasonControlDesc,
          icon = icons.shield,
        ),
      ),
  )

private fun phoneReadyStep(
  live: JobFinderOnboardingLiveState,
  icons: JobFinderOnboardingIcons,
  strings: JobFinderOnboardingStrings,
): OnboardingStep.ReadyStep {
  val isPaired = live.isPaired
  val hasJobs = isPaired || live.sampleModeActive
  val computerValue =
    if (isPaired) live.pairedComputerLabel ?: live.pairedAddress ?: strings.summaryComputerNone
    else strings.summaryComputerNone
  val notifValue =
    if (live.notificationsGranted) strings.summaryNotificationsOn
    else strings.summaryNotificationsOff

  return OnboardingStep.ReadyStep(
    id = JobFinderOnboardingKeys.STEP_READY,
    eyebrow = strings.eyebrowReady,
    title = if (hasJobs) strings.phoneReadyTitle else strings.phoneReadyUnpairedTitle,
    subtitle = if (hasJobs) strings.readySubtitle else strings.phoneReadyUnpairedSubtitle,
    primaryActionLabel = if (hasJobs) strings.actionOpenMatches else strings.actionGoPairing,
    summaryItems =
      listOf(
        OnboardingSummaryHighlight(
          strings.summaryComputer,
          computerValue,
          icons.devices.takeIf { isPaired },
        ),
        OnboardingSummaryHighlight(
          strings.summaryNotifications,
          notifValue,
          icons.notifications.takeIf { live.notificationsGranted },
        ),
      ),
  )
}
