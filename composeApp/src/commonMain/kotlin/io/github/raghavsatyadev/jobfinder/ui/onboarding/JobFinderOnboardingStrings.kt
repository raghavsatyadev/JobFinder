package io.github.raghavsatyadev.jobfinder.ui.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.onboarding_action_go_pairing
import io.github.raghavsatyadev.jobfinder.resources.onboarding_action_open_matches
import io.github.raghavsatyadev.jobfinder.resources.onboarding_action_retry
import io.github.raghavsatyadev.jobfinder.resources.onboarding_check_ai_checking
import io.github.raghavsatyadev.jobfinder.resources.onboarding_check_ai_install
import io.github.raghavsatyadev.jobfinder.resources.onboarding_check_ai_online
import io.github.raghavsatyadev.jobfinder.resources.onboarding_check_ai_ready
import io.github.raghavsatyadev.jobfinder.resources.onboarding_check_ai_start
import io.github.raghavsatyadev.jobfinder.resources.onboarding_check_ai_title
import io.github.raghavsatyadev.jobfinder.resources.onboarding_check_ai_too_big
import io.github.raghavsatyadev.jobfinder.resources.onboarding_check_ai_working
import io.github.raghavsatyadev.jobfinder.resources.onboarding_check_model_after_ollama
import io.github.raghavsatyadev.jobfinder.resources.onboarding_check_model_checking
import io.github.raghavsatyadev.jobfinder.resources.onboarding_check_model_download
import io.github.raghavsatyadev.jobfinder.resources.onboarding_check_model_downloading
import io.github.raghavsatyadev.jobfinder.resources.onboarding_check_model_missing
import io.github.raghavsatyadev.jobfinder.resources.onboarding_check_model_preparing
import io.github.raghavsatyadev.jobfinder.resources.onboarding_check_model_ready
import io.github.raghavsatyadev.jobfinder.resources.onboarding_check_model_size
import io.github.raghavsatyadev.jobfinder.resources.onboarding_check_model_title
import io.github.raghavsatyadev.jobfinder.resources.onboarding_check_model_waiting
import io.github.raghavsatyadev.jobfinder.resources.onboarding_check_server_checking
import io.github.raghavsatyadev.jobfinder.resources.onboarding_check_server_fix_network
import io.github.raghavsatyadev.jobfinder.resources.onboarding_check_server_listening
import io.github.raghavsatyadev.jobfinder.resources.onboarding_check_server_network_blocked
import io.github.raghavsatyadev.jobfinder.resources.onboarding_check_server_not_running
import io.github.raghavsatyadev.jobfinder.resources.onboarding_check_server_ready
import io.github.raghavsatyadev.jobfinder.resources.onboarding_check_server_title
import io.github.raghavsatyadev.jobfinder.resources.onboarding_checks_done_body
import io.github.raghavsatyadev.jobfinder.resources.onboarding_checks_done_title
import io.github.raghavsatyadev.jobfinder.resources.onboarding_checks_subtitle
import io.github.raghavsatyadev.jobfinder.resources.onboarding_checks_title
import io.github.raghavsatyadev.jobfinder.resources.onboarding_desktop_feature_ats_desc
import io.github.raghavsatyadev.jobfinder.resources.onboarding_desktop_feature_ats_title
import io.github.raghavsatyadev.jobfinder.resources.onboarding_desktop_feature_search_desc
import io.github.raghavsatyadev.jobfinder.resources.onboarding_desktop_feature_search_title
import io.github.raghavsatyadev.jobfinder.resources.onboarding_desktop_feature_sync_desc
import io.github.raghavsatyadev.jobfinder.resources.onboarding_desktop_feature_sync_title
import io.github.raghavsatyadev.jobfinder.resources.onboarding_desktop_not_ready_subtitle
import io.github.raghavsatyadev.jobfinder.resources.onboarding_desktop_not_ready_title
import io.github.raghavsatyadev.jobfinder.resources.onboarding_desktop_pair_subtitle
import io.github.raghavsatyadev.jobfinder.resources.onboarding_desktop_pair_title
import io.github.raghavsatyadev.jobfinder.resources.onboarding_desktop_ready_title
import io.github.raghavsatyadev.jobfinder.resources.onboarding_desktop_tour_subtitle
import io.github.raghavsatyadev.jobfinder.resources.onboarding_desktop_tour_title
import io.github.raghavsatyadev.jobfinder.resources.onboarding_eyebrow_optional
import io.github.raghavsatyadev.jobfinder.resources.onboarding_eyebrow_ready
import io.github.raghavsatyadev.jobfinder.resources.onboarding_eyebrow_welcome
import io.github.raghavsatyadev.jobfinder.resources.onboarding_notif_action
import io.github.raghavsatyadev.jobfinder.resources.onboarding_notif_denied
import io.github.raghavsatyadev.jobfinder.resources.onboarding_notif_granted
import io.github.raghavsatyadev.jobfinder.resources.onboarding_notif_not_now
import io.github.raghavsatyadev.jobfinder.resources.onboarding_notif_reason_batches_desc
import io.github.raghavsatyadev.jobfinder.resources.onboarding_notif_reason_batches_title
import io.github.raghavsatyadev.jobfinder.resources.onboarding_notif_reason_control_desc
import io.github.raghavsatyadev.jobfinder.resources.onboarding_notif_reason_control_title
import io.github.raghavsatyadev.jobfinder.resources.onboarding_notif_settings
import io.github.raghavsatyadev.jobfinder.resources.onboarding_notif_subtitle
import io.github.raghavsatyadev.jobfinder.resources.onboarding_notif_title
import io.github.raghavsatyadev.jobfinder.resources.onboarding_phone_connect_subtitle
import io.github.raghavsatyadev.jobfinder.resources.onboarding_phone_connect_title
import io.github.raghavsatyadev.jobfinder.resources.onboarding_phone_feature_ats_desc
import io.github.raghavsatyadev.jobfinder.resources.onboarding_phone_feature_ats_title
import io.github.raghavsatyadev.jobfinder.resources.onboarding_phone_feature_feed_desc
import io.github.raghavsatyadev.jobfinder.resources.onboarding_phone_feature_feed_title
import io.github.raghavsatyadev.jobfinder.resources.onboarding_phone_feature_sync_desc
import io.github.raghavsatyadev.jobfinder.resources.onboarding_phone_feature_sync_title
import io.github.raghavsatyadev.jobfinder.resources.onboarding_phone_ready_title
import io.github.raghavsatyadev.jobfinder.resources.onboarding_phone_ready_unpaired_subtitle
import io.github.raghavsatyadev.jobfinder.resources.onboarding_phone_ready_unpaired_title
import io.github.raghavsatyadev.jobfinder.resources.onboarding_phone_tour_subtitle
import io.github.raghavsatyadev.jobfinder.resources.onboarding_phone_tour_title
import io.github.raghavsatyadev.jobfinder.resources.onboarding_ready_subtitle
import io.github.raghavsatyadev.jobfinder.resources.onboarding_resume_subtitle
import io.github.raghavsatyadev.jobfinder.resources.onboarding_resume_title
import io.github.raghavsatyadev.jobfinder.resources.onboarding_summary_ai
import io.github.raghavsatyadev.jobfinder.resources.onboarding_summary_ai_not_ready
import io.github.raghavsatyadev.jobfinder.resources.onboarding_summary_ai_ready
import io.github.raghavsatyadev.jobfinder.resources.onboarding_summary_ai_working
import io.github.raghavsatyadev.jobfinder.resources.onboarding_summary_computer
import io.github.raghavsatyadev.jobfinder.resources.onboarding_summary_computer_none
import io.github.raghavsatyadev.jobfinder.resources.onboarding_summary_notifications
import io.github.raghavsatyadev.jobfinder.resources.onboarding_summary_notifications_off
import io.github.raghavsatyadev.jobfinder.resources.onboarding_summary_notifications_on
import io.github.raghavsatyadev.jobfinder.resources.onboarding_summary_phone
import io.github.raghavsatyadev.jobfinder.resources.onboarding_summary_phone_paired
import io.github.raghavsatyadev.jobfinder.resources.onboarding_summary_phone_unpaired
import io.github.raghavsatyadev.jobfinder.resources.onboarding_summary_resume
import io.github.raghavsatyadev.jobfinder.resources.onboarding_summary_resume_none
import io.github.raghavsatyadev.jobfinder.resources.onboarding_summary_resume_value
import io.github.raghavsatyadev.jobfinder.resources.pairing_error_address
import io.github.raghavsatyadev.jobfinder.resources.pairing_error_busy
import io.github.raghavsatyadev.jobfinder.resources.pairing_error_code
import io.github.raghavsatyadev.jobfinder.resources.pairing_error_denied
import io.github.raghavsatyadev.jobfinder.resources.pairing_error_expired
import io.github.raghavsatyadev.jobfinder.resources.pairing_error_unreachable
import io.github.raghavsatyadev.jobfinder.ui.platform.PairingError
import io.github.raghavsatyadev.jobfinder.ui.platform.SetupProblem
import io.github.raghavsatyadev.jobfinder.ui.setup.text
import org.jetbrains.compose.resources.stringResource

/** Resolved string resources passed into the pure step graph builders. */
@Immutable
internal data class JobFinderOnboardingStrings(
  val eyebrowWelcome: String,
  val eyebrowOptional: String,
  val eyebrowReady: String,
  val actionOpenMatches: String,
  val actionGoPairing: String,
  val actionRetry: String,
  val readySubtitle: String,
  val desktopTourTitle: String,
  val desktopTourSubtitle: String,
  val desktopFeatureSearchTitle: String,
  val desktopFeatureSearchDesc: String,
  val desktopFeatureAtsTitle: String,
  val desktopFeatureAtsDesc: String,
  val desktopFeatureSyncTitle: String,
  val desktopFeatureSyncDesc: String,
  val resumeTitle: String,
  val resumeSubtitle: String,
  val checksTitle: String,
  val checksSubtitle: String,
  val checkServerTitle: String,
  val checkServerChecking: String,
  val checkServerListening: (String) -> String,
  val checkServerReady: String,
  val checkServerNetworkBlocked: String,
  val checkServerNotRunning: String,
  val checkServerFixNetwork: String,
  val checkAiTitle: String,
  val checkAiChecking: String,
  val checkAiWorking: String,
  val checkAiReady: String,
  val checkAiOnline: String,
  val checkAiInstall: String,
  val checkAiStart: String,
  val checkModelTitle: String,
  val checkModelChecking: String,
  val checkModelDownloading: (String, String) -> String,
  val checkModelPreparing: String,
  val checkModelReady: String,
  val checkModelMissing: String,
  val checkModelDownload: String,
  val checkModelSize: (String) -> String,
  val checkModelAfterOllama: (String) -> String,
  val checkModelWaiting: String,
  val checkAiTooBig: String,
  val checksDoneTitle: String,
  val checksDoneBody: String,
  val desktopPairTitle: String,
  val desktopPairSubtitle: String,
  val desktopReadyTitle: String,
  val desktopNotReadyTitle: String,
  val desktopNotReadySubtitle: String,
  val summaryResume: String,
  val summaryResumeValue: (String, Int) -> String,
  val summaryResumeNone: String,
  val summaryAi: String,
  val summaryAiReady: String,
  val summaryAiNotReady: String,
  val summaryAiWorking: String,
  val summaryPhone: String,
  val summaryPhonePaired: String,
  val summaryPhoneUnpaired: String,
  val phoneTourTitle: String,
  val phoneTourSubtitle: String,
  val phoneFeatureFeedTitle: String,
  val phoneFeatureFeedDesc: String,
  val phoneFeatureAtsTitle: String,
  val phoneFeatureAtsDesc: String,
  val phoneFeatureSyncTitle: String,
  val phoneFeatureSyncDesc: String,
  val phoneConnectTitle: String,
  val phoneConnectSubtitle: String,
  val notifTitle: String,
  val notifSubtitle: String,
  val notifAction: String,
  val notifGranted: String,
  val notifNotNow: String,
  val notifDenied: String,
  val notifSettings: String,
  val notifReasonBatchesTitle: String,
  val notifReasonBatchesDesc: String,
  val notifReasonControlTitle: String,
  val notifReasonControlDesc: String,
  val phoneReadyTitle: String,
  val phoneReadyUnpairedTitle: String,
  val phoneReadyUnpairedSubtitle: String,
  val summaryComputer: String,
  val summaryComputerNone: String,
  val summaryNotifications: String,
  val summaryNotificationsOn: String,
  val summaryNotificationsOff: String,
  val problemMessages: Map<SetupProblem, String> = emptyMap(),
)

@Composable
internal fun rememberOnboardingStrings(): JobFinderOnboardingStrings {
  val problemMessages = SetupProblem.entries.associateWith { stringResource(it.text) }
  val serverListeningPattern =
    stringResource(Res.string.onboarding_check_server_listening, "__URL__")
  val modelDownloadingPattern =
    stringResource(Res.string.onboarding_check_model_downloading, "__DONE__", "__TOTAL__")
  val modelSizePattern = stringResource(Res.string.onboarding_check_model_size, "__TOTAL__")
  val modelAfterOllamaPattern =
    stringResource(Res.string.onboarding_check_model_after_ollama, "__TOTAL__")
  val resumeTemplate =
    stringResource(Res.string.onboarding_summary_resume_value, "__NAME__", 987654321)

  return JobFinderOnboardingStrings(
    eyebrowWelcome = stringResource(Res.string.onboarding_eyebrow_welcome),
    eyebrowOptional = stringResource(Res.string.onboarding_eyebrow_optional),
    eyebrowReady = stringResource(Res.string.onboarding_eyebrow_ready),
    actionOpenMatches = stringResource(Res.string.onboarding_action_open_matches),
    actionGoPairing = stringResource(Res.string.onboarding_action_go_pairing),
    actionRetry = stringResource(Res.string.onboarding_action_retry),
    readySubtitle = stringResource(Res.string.onboarding_ready_subtitle),
    desktopTourTitle = stringResource(Res.string.onboarding_desktop_tour_title),
    desktopTourSubtitle = stringResource(Res.string.onboarding_desktop_tour_subtitle),
    desktopFeatureSearchTitle = stringResource(Res.string.onboarding_desktop_feature_search_title),
    desktopFeatureSearchDesc = stringResource(Res.string.onboarding_desktop_feature_search_desc),
    desktopFeatureAtsTitle = stringResource(Res.string.onboarding_desktop_feature_ats_title),
    desktopFeatureAtsDesc = stringResource(Res.string.onboarding_desktop_feature_ats_desc),
    desktopFeatureSyncTitle = stringResource(Res.string.onboarding_desktop_feature_sync_title),
    desktopFeatureSyncDesc = stringResource(Res.string.onboarding_desktop_feature_sync_desc),
    resumeTitle = stringResource(Res.string.onboarding_resume_title),
    resumeSubtitle = stringResource(Res.string.onboarding_resume_subtitle),
    checksTitle = stringResource(Res.string.onboarding_checks_title),
    checksSubtitle = stringResource(Res.string.onboarding_checks_subtitle),
    checkServerTitle = stringResource(Res.string.onboarding_check_server_title),
    checkServerChecking = stringResource(Res.string.onboarding_check_server_checking),
    checkServerListening = { url -> serverListeningPattern.replace("__URL__", url) },
    checkServerReady = stringResource(Res.string.onboarding_check_server_ready),
    checkServerNetworkBlocked = stringResource(Res.string.onboarding_check_server_network_blocked),
    checkServerNotRunning = stringResource(Res.string.onboarding_check_server_not_running),
    checkServerFixNetwork = stringResource(Res.string.onboarding_check_server_fix_network),
    checkAiTitle = stringResource(Res.string.onboarding_check_ai_title),
    checkAiChecking = stringResource(Res.string.onboarding_check_ai_checking),
    checkAiWorking = stringResource(Res.string.onboarding_check_ai_working),
    checkAiReady = stringResource(Res.string.onboarding_check_ai_ready),
    checkAiOnline = stringResource(Res.string.onboarding_check_ai_online),
    checkAiInstall = stringResource(Res.string.onboarding_check_ai_install),
    checkAiStart = stringResource(Res.string.onboarding_check_ai_start),
    checkModelTitle = stringResource(Res.string.onboarding_check_model_title),
    checkModelChecking = stringResource(Res.string.onboarding_check_model_checking),
    checkModelDownloading = { done, total ->
      modelDownloadingPattern.replace("__DONE__", done).replace("__TOTAL__", total)
    },
    checkModelPreparing = stringResource(Res.string.onboarding_check_model_preparing),
    checkModelReady = stringResource(Res.string.onboarding_check_model_ready),
    checkModelMissing = stringResource(Res.string.onboarding_check_model_missing),
    checkModelDownload = stringResource(Res.string.onboarding_check_model_download),
    checkModelSize = { total -> modelSizePattern.replace("__TOTAL__", total) },
    checkModelAfterOllama = { total -> modelAfterOllamaPattern.replace("__TOTAL__", total) },
    checkModelWaiting = stringResource(Res.string.onboarding_check_model_waiting),
    checkAiTooBig = stringResource(Res.string.onboarding_check_ai_too_big),
    checksDoneTitle = stringResource(Res.string.onboarding_checks_done_title),
    checksDoneBody = stringResource(Res.string.onboarding_checks_done_body),
    desktopPairTitle = stringResource(Res.string.onboarding_desktop_pair_title),
    desktopPairSubtitle = stringResource(Res.string.onboarding_desktop_pair_subtitle),
    desktopReadyTitle = stringResource(Res.string.onboarding_desktop_ready_title),
    desktopNotReadyTitle = stringResource(Res.string.onboarding_desktop_not_ready_title),
    desktopNotReadySubtitle = stringResource(Res.string.onboarding_desktop_not_ready_subtitle),
    summaryResume = stringResource(Res.string.onboarding_summary_resume),
    summaryResumeValue = { name, words ->
      resumeTemplate.replace("987654321", words.toString()).replace("__NAME__", name)
    },
    summaryResumeNone = stringResource(Res.string.onboarding_summary_resume_none),
    summaryAi = stringResource(Res.string.onboarding_summary_ai),
    summaryAiReady = stringResource(Res.string.onboarding_summary_ai_ready),
    summaryAiNotReady = stringResource(Res.string.onboarding_summary_ai_not_ready),
    summaryAiWorking = stringResource(Res.string.onboarding_summary_ai_working),
    summaryPhone = stringResource(Res.string.onboarding_summary_phone),
    summaryPhonePaired = stringResource(Res.string.onboarding_summary_phone_paired),
    summaryPhoneUnpaired = stringResource(Res.string.onboarding_summary_phone_unpaired),
    phoneTourTitle = stringResource(Res.string.onboarding_phone_tour_title),
    phoneTourSubtitle = stringResource(Res.string.onboarding_phone_tour_subtitle),
    phoneFeatureFeedTitle = stringResource(Res.string.onboarding_phone_feature_feed_title),
    phoneFeatureFeedDesc = stringResource(Res.string.onboarding_phone_feature_feed_desc),
    phoneFeatureAtsTitle = stringResource(Res.string.onboarding_phone_feature_ats_title),
    phoneFeatureAtsDesc = stringResource(Res.string.onboarding_phone_feature_ats_desc),
    phoneFeatureSyncTitle = stringResource(Res.string.onboarding_phone_feature_sync_title),
    phoneFeatureSyncDesc = stringResource(Res.string.onboarding_phone_feature_sync_desc),
    phoneConnectTitle = stringResource(Res.string.onboarding_phone_connect_title),
    phoneConnectSubtitle = stringResource(Res.string.onboarding_phone_connect_subtitle),
    notifTitle = stringResource(Res.string.onboarding_notif_title),
    notifSubtitle = stringResource(Res.string.onboarding_notif_subtitle),
    notifAction = stringResource(Res.string.onboarding_notif_action),
    notifGranted = stringResource(Res.string.onboarding_notif_granted),
    notifNotNow = stringResource(Res.string.onboarding_notif_not_now),
    notifDenied = stringResource(Res.string.onboarding_notif_denied),
    notifSettings = stringResource(Res.string.onboarding_notif_settings),
    notifReasonBatchesTitle = stringResource(Res.string.onboarding_notif_reason_batches_title),
    notifReasonBatchesDesc = stringResource(Res.string.onboarding_notif_reason_batches_desc),
    notifReasonControlTitle = stringResource(Res.string.onboarding_notif_reason_control_title),
    notifReasonControlDesc = stringResource(Res.string.onboarding_notif_reason_control_desc),
    phoneReadyTitle = stringResource(Res.string.onboarding_phone_ready_title),
    phoneReadyUnpairedTitle = stringResource(Res.string.onboarding_phone_ready_unpaired_title),
    phoneReadyUnpairedSubtitle =
      stringResource(Res.string.onboarding_phone_ready_unpaired_subtitle),
    summaryComputer = stringResource(Res.string.onboarding_summary_computer),
    summaryComputerNone = stringResource(Res.string.onboarding_summary_computer_none),
    summaryNotifications = stringResource(Res.string.onboarding_summary_notifications),
    summaryNotificationsOn = stringResource(Res.string.onboarding_summary_notifications_on),
    summaryNotificationsOff = stringResource(Res.string.onboarding_summary_notifications_off),
    problemMessages = problemMessages,
  )
}

internal val PairingError.messageResource
  get() =
    when (this) {
      PairingError.NOT_A_PAIRING_CODE -> Res.string.pairing_error_code
      PairingError.NOT_A_LAN_ADDRESS -> Res.string.pairing_error_address
      PairingError.DESKTOP_DID_NOT_ANSWER -> Res.string.pairing_error_unreachable
      PairingError.DENIED -> Res.string.pairing_error_denied
      PairingError.EXPIRED -> Res.string.pairing_error_expired
      PairingError.BUSY -> Res.string.pairing_error_busy
    }
