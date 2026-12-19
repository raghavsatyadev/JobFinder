package io.github.raghavsatyadev.jobfinder.ui.onboarding

import io.github.raghavsatyadev.appkit.onboarding.OnboardingFeature
import io.github.raghavsatyadev.appkit.onboarding.OnboardingSetupStatus
import io.github.raghavsatyadev.appkit.onboarding.OnboardingStep
import io.github.raghavsatyadev.appkit.onboarding.OnboardingSummaryHighlight
import io.github.raghavsatyadev.appkit.onboarding.OnboardingTask
import io.github.raghavsatyadev.jobfinder.ui.platform.SetupProblem
import io.github.raghavsatyadev.jobfinder.ui.platform.SetupStepKind
import io.github.raghavsatyadev.jobfinder.ui.platform.SetupStepState
import io.github.raghavsatyadev.jobfinder.ui.setup.gigabytes

internal fun buildDesktopOnboardingSteps(
  live: JobFinderOnboardingLiveState,
  icons: JobFinderOnboardingIcons,
  actions: JobFinderOnboardingActions,
  strings: JobFinderOnboardingStrings,
): List<OnboardingStep> =
  listOf(
    desktopTourStep(icons, strings),
    desktopResumeStep(live, actions, strings),
    desktopChecksStep(live, actions, strings),
    desktopPhoneLinkStep(live, actions, strings),
    desktopReadyStep(live, icons, strings),
  )

private fun desktopTourStep(
  icons: JobFinderOnboardingIcons,
  strings: JobFinderOnboardingStrings,
): OnboardingStep.WalkthroughStep =
  OnboardingStep.WalkthroughStep(
    id = JobFinderOnboardingKeys.STEP_TOUR,
    eyebrow = strings.eyebrowWelcome,
    title = strings.desktopTourTitle,
    subtitle = strings.desktopTourSubtitle,
    features =
      listOf(
        OnboardingFeature(
          title = strings.desktopFeatureSearchTitle,
          description = strings.desktopFeatureSearchDesc,
          icon = icons.radar,
        ),
        OnboardingFeature(
          title = strings.desktopFeatureAtsTitle,
          description = strings.desktopFeatureAtsDesc,
          icon = icons.resume,
        ),
        OnboardingFeature(
          title = strings.desktopFeatureSyncTitle,
          description = strings.desktopFeatureSyncDesc,
          icon = icons.devices,
        ),
      ),
  )

private fun desktopResumeStep(
  live: JobFinderOnboardingLiveState,
  actions: JobFinderOnboardingActions,
  strings: JobFinderOnboardingStrings,
): OnboardingStep.CustomStep =
  OnboardingStep.CustomStep(
    id = JobFinderOnboardingKeys.STEP_RESUME,
    eyebrow = strings.eyebrowOptional,
    title = strings.resumeTitle,
    subtitle = strings.resumeSubtitle,
  ) {
    ResumeImportStepBody(live = live, actions = actions)
  }

private fun desktopChecksStep(
  live: JobFinderOnboardingLiveState,
  actions: JobFinderOnboardingActions,
  strings: JobFinderOnboardingStrings,
): OnboardingStep.TaskStep =
  OnboardingStep.TaskStep(
    id = JobFinderOnboardingKeys.STEP_DESKTOP_SERVER,
    title = strings.checksTitle,
    subtitle = strings.checksSubtitle,
    required = false,
    onEnter = actions.onCheckDesktopServer,
    tasks =
      listOf(
        buildServerTask(live, actions, strings),
        buildOllamaTask(live, actions, strings),
        buildModelTask(live, actions, strings),
      ),
    completedTitle = strings.checksDoneTitle,
    completedMessage = strings.checksDoneBody,
  )

private fun buildServerTask(
  live: JobFinderOnboardingLiveState,
  actions: JobFinderOnboardingActions,
  strings: JobFinderOnboardingStrings,
): OnboardingTask {
  val server = live.setupSteps.firstOrNull { it.kind == SetupStepKind.SERVER }
  val network = live.setupSteps.firstOrNull { it.kind == SetupStepKind.NETWORK }
  val firewall = live.setupSteps.firstOrNull { it.kind == SetupStepKind.FIREWALL }
  val serverUrl = live.desktopServerUrl

  if (server == null) {
    return if (!serverUrl.isNullOrBlank()) {
      OnboardingTask(
        id = "sync_server",
        title = strings.checkServerTitle,
        detail = strings.checkServerListening(serverUrl),
        status = OnboardingSetupStatus.Completed,
      )
    } else {
      OnboardingTask(
        id = "sync_server",
        title = strings.checkServerTitle,
        detail = strings.checkServerNotRunning,
        status = OnboardingSetupStatus.NeedsAttention(strings.checkServerNotRunning),
        actionLabel = strings.actionRetry,
        onAction = actions.onCheckDesktopServer,
      )
    }
  }

  val checking =
    server.state == SetupStepState.CHECKING ||
      network?.state == SetupStepState.CHECKING ||
      firewall?.state == SetupStepState.CHECKING ||
      network?.state == SetupStepState.WORKING ||
      firewall?.state == SetupStepState.WORKING

  if (checking) {
    return OnboardingTask(
      id = "sync_server",
      title = strings.checkServerTitle,
      detail = strings.checkServerChecking,
      status = OnboardingSetupStatus.InProgress,
    )
  }

  if (server.state != SetupStepState.DONE) {
    val reason =
      server.problem?.let { strings.problemMessages[it] } ?: strings.checkServerNotRunning
    return OnboardingTask(
      id = "sync_server",
      title = strings.checkServerTitle,
      status = OnboardingSetupStatus.NeedsAttention(reason),
      actionLabel = strings.actionRetry,
      onAction = actions.onCheckDesktopServer,
    )
  }

  val lanBlocked =
    (network != null && network.state != SetupStepState.DONE) ||
      (firewall != null && firewall.state != SetupStepState.DONE)
  if (lanBlocked) {
    val problem =
      firewall?.takeIf { it.state != SetupStepState.DONE }?.problem
        ?: network?.takeIf { it.state != SetupStepState.DONE }?.problem
    val reason = problem?.let { strings.problemMessages[it] } ?: strings.checkServerNetworkBlocked
    return OnboardingTask(
      id = "sync_server",
      title = strings.checkServerTitle,
      status = OnboardingSetupStatus.NeedsAttention(reason),
      actionLabel = strings.checkServerFixNetwork,
      onAction = actions.onFixDesktopNetworkAndFirewall,
    )
  }

  return OnboardingTask(
    id = "sync_server",
    title = strings.checkServerTitle,
    detail =
      if (!serverUrl.isNullOrBlank()) strings.checkServerListening(serverUrl)
      else strings.checkServerReady,
    status = OnboardingSetupStatus.Completed,
  )
}

private fun buildOllamaTask(
  live: JobFinderOnboardingLiveState,
  actions: JobFinderOnboardingActions,
  strings: JobFinderOnboardingStrings,
): OnboardingTask {
  val ollama = live.setupSteps.firstOrNull { it.kind == SetupStepKind.OLLAMA }
  if (ollama == null) {
    return OnboardingTask(
      id = "ai_reachable",
      title = strings.checkAiTitle,
      detail = strings.checkAiChecking,
      status = OnboardingSetupStatus.Pending,
      actionLabel = strings.actionRetry,
      onAction = actions.onCheckDesktopServer,
    )
  }
  return when (ollama.state) {
    SetupStepState.DONE ->
      OnboardingTask(
        id = "ai_reachable",
        title = strings.checkAiTitle,
        detail =
          if (ollama.problem == SetupProblem.NOT_NEEDED_ONLINE) strings.checkAiOnline
          else strings.checkAiReady,
        status = OnboardingSetupStatus.Completed,
      )
    SetupStepState.CHECKING ->
      OnboardingTask(
        id = "ai_reachable",
        title = strings.checkAiTitle,
        detail = strings.checkAiChecking,
        status = OnboardingSetupStatus.InProgress,
      )
    SetupStepState.WORKING ->
      OnboardingTask(
        id = "ai_reachable",
        title = strings.checkAiTitle,
        detail = strings.checkAiWorking,
        status = OnboardingSetupStatus.InProgress,
        progress = progressFraction(ollama.doneBytes, ollama.totalBytes),
      )
    SetupStepState.TODO,
    SetupStepState.FAILED -> {
      val reason = ollama.problem?.let { strings.problemMessages[it] } ?: strings.checkAiChecking
      val label =
        when (ollama.problem) {
          SetupProblem.OLLAMA_MISSING -> strings.checkAiInstall
          SetupProblem.OLLAMA_STOPPED -> strings.checkAiStart
          else -> strings.actionRetry
        }
      OnboardingTask(
        id = "ai_reachable",
        title = strings.checkAiTitle,
        status = OnboardingSetupStatus.NeedsAttention(reason),
        actionLabel = label,
        onAction = { actions.onActDesktopStep(SetupStepKind.OLLAMA) },
      )
    }
  }
}

private fun buildModelTask(
  live: JobFinderOnboardingLiveState,
  actions: JobFinderOnboardingActions,
  strings: JobFinderOnboardingStrings,
): OnboardingTask {
  val model = live.setupSteps.firstOrNull { it.kind == SetupStepKind.MODEL }
  if (model == null) {
    return OnboardingTask(
      id = "ai_model",
      title = strings.checkModelTitle,
      detail = strings.checkModelChecking,
      status = OnboardingSetupStatus.Pending,
      actionLabel = strings.actionRetry,
      onAction = actions.onCheckDesktopServer,
    )
  }
  return when (model.state) {
    SetupStepState.DONE ->
      OnboardingTask(
        id = "ai_model",
        title = strings.checkModelTitle,
        detail =
          if (model.problem == SetupProblem.NOT_NEEDED_ONLINE) strings.checkAiOnline
          else strings.checkModelReady,
        status = OnboardingSetupStatus.Completed,
      )
    SetupStepState.CHECKING ->
      OnboardingTask(
        id = "ai_model",
        title = strings.checkModelTitle,
        detail = strings.checkModelChecking,
        status = OnboardingSetupStatus.InProgress,
      )
    SetupStepState.WORKING -> {
      val done = model.doneBytes
      val total = model.totalBytes
      val detail =
        if (done != null && total != null && total > 0) {
          strings.checkModelDownloading(gigabytes(done), gigabytes(total))
        } else {
          strings.checkModelPreparing
        }
      OnboardingTask(
        id = "ai_model",
        title = strings.checkModelTitle,
        detail = detail,
        status = OnboardingSetupStatus.InProgress,
        progress = progressFraction(done, total),
      )
    }
    SetupStepState.TODO,
    SetupStepState.FAILED -> {
      val reason = model.problem?.let { strings.problemMessages[it] } ?: strings.checkModelMissing
      val label =
        if (model.state == SetupStepState.FAILED) strings.actionRetry
        else strings.checkModelDownload
      OnboardingTask(
        id = "ai_model",
        title = strings.checkModelTitle,
        status = OnboardingSetupStatus.NeedsAttention(reason),
        actionLabel = label,
        onAction = { actions.onActDesktopStep(SetupStepKind.MODEL) },
      )
    }
  }
}

private fun progressFraction(done: Long?, total: Long?): Float? =
  if (done != null && total != null && total > 0) (done.toFloat() / total).coerceIn(0f, 1f)
  else null

private fun desktopPhoneLinkStep(
  live: JobFinderOnboardingLiveState,
  actions: JobFinderOnboardingActions,
  strings: JobFinderOnboardingStrings,
): OnboardingStep.CustomStep =
  OnboardingStep.CustomStep(
    id = JobFinderOnboardingKeys.STEP_DESKTOP_PHONE_LINK,
    eyebrow = strings.eyebrowOptional,
    title = strings.desktopPairTitle,
    subtitle = strings.desktopPairSubtitle,
  ) {
    DesktopPhoneLinkStepBody(
      live = live,
      answers = answers,
      onUpdateAnswers = ::updateAnswers,
      actions = actions,
    )
  }

/** The checks listed on the AI and phone access page; saved searches are set up elsewhere. */
private val SHOWN_CHECKS =
  setOf(
    SetupStepKind.SERVER,
    SetupStepKind.NETWORK,
    SetupStepKind.FIREWALL,
    SetupStepKind.OLLAMA,
    SetupStepKind.MODEL,
  )

private fun desktopReadyStep(
  live: JobFinderOnboardingLiveState,
  icons: JobFinderOnboardingIcons,
  strings: JobFinderOnboardingStrings,
): OnboardingStep.ReadyStep {
  val resumeValue =
    live.resumeInfo?.let { strings.summaryResumeValue(it.fileName, it.words) }
      ?: strings.summaryResumeNone
  val checks = live.setupSteps.filter { it.kind in SHOWN_CHECKS }
  val ready = checks.isNotEmpty() && checks.all { it.state == SetupStepState.DONE }
  val phoneValue =
    if (live.desktopPhonePaired) strings.summaryPhonePaired else strings.summaryPhoneUnpaired

  return OnboardingStep.ReadyStep(
    id = JobFinderOnboardingKeys.STEP_READY,
    eyebrow = strings.eyebrowReady,
    title = if (ready) strings.desktopReadyTitle else strings.desktopNotReadyTitle,
    subtitle = if (ready) strings.readySubtitle else strings.desktopNotReadySubtitle,
    primaryActionLabel = strings.actionOpenMatches,
    summaryItems =
      listOf(
        OnboardingSummaryHighlight(
          strings.summaryResume,
          resumeValue,
          icons.resume.takeIf { live.resumeInfo != null },
        ),
        OnboardingSummaryHighlight(
          strings.summaryServer,
          if (ready) strings.summaryServerReady else strings.summaryServerNotReady,
          icons.radar.takeIf { ready },
        ),
        OnboardingSummaryHighlight(
          strings.summaryPhone,
          phoneValue,
          icons.devices.takeIf { live.desktopPhonePaired },
        ),
      ),
  )
}
