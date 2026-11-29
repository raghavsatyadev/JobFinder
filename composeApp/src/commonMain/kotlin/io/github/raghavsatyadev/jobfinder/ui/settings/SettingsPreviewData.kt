package io.github.raghavsatyadev.jobfinder.ui.settings

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import io.github.raghavsatyadev.jobfinder.shared.model.AiKey
import io.github.raghavsatyadev.jobfinder.shared.model.AiKeyUsage
import io.github.raghavsatyadev.jobfinder.shared.model.AiProvider
import io.github.raghavsatyadev.jobfinder.shared.model.AiRoute
import io.github.raghavsatyadev.jobfinder.shared.model.AiRouting
import io.github.raghavsatyadev.jobfinder.shared.model.AiTask
import io.github.raghavsatyadev.jobfinder.shared.model.DetailLayout
import io.github.raghavsatyadev.jobfinder.shared.model.DetailSection
import io.github.raghavsatyadev.jobfinder.shared.model.FormAnswer
import io.github.raghavsatyadev.jobfinder.shared.model.ModelCheck
import io.github.raghavsatyadev.jobfinder.shared.model.ModelCheckMiss
import io.github.raghavsatyadev.jobfinder.shared.model.ModelCheckState
import io.github.raghavsatyadev.jobfinder.shared.model.ScannerSettings
import io.github.raghavsatyadev.jobfinder.shared.model.ServerSettings
import io.github.raghavsatyadev.jobfinder.ui.fake.SampleData
import io.github.raghavsatyadev.jobfinder.ui.platform.AiKeysState
import io.github.raghavsatyadev.jobfinder.ui.platform.LocalModel
import io.github.raghavsatyadev.jobfinder.ui.platform.PairingInfo
import io.github.raghavsatyadev.jobfinder.ui.platform.PcProfile
import io.github.raghavsatyadev.jobfinder.ui.platform.SavedComputer
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost

/** Shared fixtures and section host wrappers for Settings Compose Previews. */
internal object SettingsPreviewData {
  val pairing =
    PairingInfo(
      baseUrl = "http://192.168.1.20:47821",
      pairingCode =
        "{\"url\":\"http://192.168.1.20:47821\",\"token\":\"q8Zt3nV1xY0aB7cD9eF2gH4jK6mN8pR1\",\"version\":1}",
    )

  val computers =
    listOf(
      SavedComputer("id-1", "DESK-PC", "192.168.1.20:47821", active = true),
      SavedComputer("id-2", "LAPTOP", "192.168.1.41:47821", active = false),
    )

  val settingsState =
    SettingsUiState(
      loading = false,
      scanner = ScannerSettings(),
      desktop = true,
      pairing = pairing,
      portInput = ServerSettings.DEFAULT_PORT.toString(),
      savedPort = ServerSettings.DEFAULT_PORT,
    )

  val layout =
    DetailLayout(
      order =
        listOf(
          DetailSection.DESCRIPTION,
          DetailSection.ATS,
          DetailSection.LABELS,
          DetailSection.COMPANY,
          DetailSection.GHOST,
          DetailSection.TIPS,
          DetailSection.NOTES,
        ),
      hidden = setOf(DetailSection.GHOST, DetailSection.TIPS),
    )

  val answers =
    listOf(
      FormAnswer(
        id = 1,
        jobId = 7L,
        site = "boards.greenhouse.io",
        url = "https://boards.greenhouse.io/acme/jobs/123",
        label = "First Name",
        inputType = "text",
        questionKey = "first_name",
        value = "Raghav",
        createdAt = SampleData.NOW,
        updatedAt = SampleData.NOW,
        jobTitle = "Senior Android Engineer",
        companyName = "Acme Robotics",
      ),
      FormAnswer(
        id = 2,
        jobId = null,
        site = "naukri.com",
        url = "https://naukri.com/job/456",
        label = "Notice period (days)",
        inputType = "text",
        questionKey = "notice_period",
        value = "60 days, negotiable",
        createdAt = SampleData.NOW,
        updatedAt = SampleData.NOW,
      ),
    )

  val check =
    ModelCheck(
      model = "jobfinder-qwen3-8b-q4_k_m",
      state = ModelCheckState.PARTIAL,
      percent = 85,
      agreed = 12,
      checks = 14,
      failedAnswers = 1,
      misses =
        listOf(
          ModelCheckMiss(
            ModelCheckMiss.Kind.MATCHING,
            "Senior Android Engineer",
            "Air Arabia",
            "kept",
            "excluded",
          )
        ),
      secondsPerJob = 0.4,
      secondsPerReview = 22.0,
      memoryGb = 7.3,
      gpuMemoryGb = 7.3,
      checkedAt = 0,
    )

  val models =
    listOf(
      LocalModel("jobfinder-qwen:latest", 22_500_000_000),
      LocalModel("jobfinder-qwen3-8b-q4_k_m:latest", 5_030_000_000, check),
    )

  val profile = PcProfile(15.9, "NVIDIA GeForce RTX 4060", 8.6, 212.0)

  val groq =
    AiKey(
      id = "g",
      provider = AiProvider.GROQ,
      requestsPerMinute = 30,
      requestsPerDay = 1000,
      tokensPerDay = 200_000,
      expiresAt = SampleData.NOW + 5 * AiKey.DAY_MS,
    )

  val keysState =
    OnlineKeysUiState(
      loading = false,
      pool =
        AiKeysState(
          keys = listOf(groq),
          usage = listOf(AiKeyUsage("g", 87, 151_500)),
          routing =
            AiRouting(
              mapOf(AiTask.ATS to listOf(AiRoute("g", "openai/gpt-oss-120b"), AiRoute.LOCAL))
            ),
          now = SampleData.NOW,
        ),
      notice = KeyNotice.Added(groq),
    )

  @Composable
  fun SectionHost(
    section: SettingsSection,
    darkTheme: Boolean = false,
    offline: Boolean = false,
    content: @Composable () -> Unit,
  ) {
    PreviewHost(darkTheme = darkTheme, offline = offline) {
      SettingsContent(
        state = SettingsUiState(loading = false, scanner = ScannerSettings(), desktop = true),
        onEvent = {},
        snackbar = remember { SnackbarHostState() },
        resume = if (section == SettingsSection.RESUME) content else null,
        backup = if (section == SettingsSection.BACKUP) content else null,
        layout = if (section == SettingsSection.LAYOUT) content else null,
        ai = if (section == SettingsSection.AI) content else null,
        answers = if (section == SettingsSection.FORM_ANSWERS) content else null,
        agents = if (section == SettingsSection.AGENTS) content else null,
        section = section,
        onBack = {},
      )
    }
  }
}
