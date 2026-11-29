package io.github.raghavsatyadev.jobfinder.ui.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.jobfinder.shared.model.AiKey
import io.github.raghavsatyadev.jobfinder.shared.model.AiKeyUsage
import io.github.raghavsatyadev.jobfinder.shared.model.AiProblem
import io.github.raghavsatyadev.jobfinder.shared.model.AiProblemKind
import io.github.raghavsatyadev.jobfinder.shared.model.AiProvider
import io.github.raghavsatyadev.jobfinder.shared.model.AiRoute
import io.github.raghavsatyadev.jobfinder.shared.model.AiRouting
import io.github.raghavsatyadev.jobfinder.shared.model.AiSettings
import io.github.raghavsatyadev.jobfinder.shared.model.AiTask
import io.github.raghavsatyadev.jobfinder.shared.model.ModelCheck
import io.github.raghavsatyadev.jobfinder.shared.model.ModelCheckMiss
import io.github.raghavsatyadev.jobfinder.shared.model.ModelCheckState
import io.github.raghavsatyadev.jobfinder.shared.model.OpenCodeChoice
import io.github.raghavsatyadev.jobfinder.shared.model.ScannerSettings
import io.github.raghavsatyadev.jobfinder.ui.fake.SampleData
import io.github.raghavsatyadev.jobfinder.ui.platform.AiKeysState
import io.github.raghavsatyadev.jobfinder.ui.platform.HfQuant
import io.github.raghavsatyadev.jobfinder.ui.platform.HfRepo
import io.github.raghavsatyadev.jobfinder.ui.platform.LocalModel
import io.github.raghavsatyadev.jobfinder.ui.platform.OpenCodeStatus
import io.github.raghavsatyadev.jobfinder.ui.platform.PcProfile
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost

private val PREVIEW_CHECK =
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

private val PREVIEW_MODELS =
  listOf(
    LocalModel("jobfinder-qwen:latest", 22_500_000_000),
    LocalModel("jobfinder-qwen3-8b-q4_k_m:latest", 5_030_000_000, PREVIEW_CHECK),
  )

private val PREVIEW_GROQ =
  AiKey(
    id = "g",
    provider = AiProvider.GROQ,
    requestsPerMinute = 30,
    requestsPerDay = 1000,
    tokensPerDay = 200_000,
    expiresAt = SampleData.NOW + 5 * AiKey.DAY_MS,
  )

private val PREVIEW_KEYS_STATE =
  OnlineKeysUiState(
    loading = false,
    pool =
      AiKeysState(
        keys = listOf(PREVIEW_GROQ),
        usage = listOf(AiKeyUsage("g", 87, 151_500)),
        routing =
          AiRouting(
            mapOf(AiTask.ATS to listOf(AiRoute("g", "openai/gpt-oss-120b"), AiRoute.LOCAL))
          ),
        now = SampleData.NOW,
      ),
    notice = KeyNotice.Added(PREVIEW_GROQ),
  )

@Preview(name = "AI Settings Light", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun AiModelLocalLightPreview() {
  PreviewHost(darkTheme = false) {
    SettingsContent(
      state = SettingsUiState(loading = false, scanner = ScannerSettings(), desktop = true),
      onEvent = {},
      snackbar = remember { SnackbarHostState() },
      ai = {
        AiModelContent(
          state = AiUiState(loading = false),
          onEvent = {},
          local = {
            LocalModelsSection(
              LocalModelsUiState(
                loading = false,
                profile = PcProfile(15.9, "NVIDIA GeForce RTX 4060", 8.6, 212.0),
                models = PREVIEW_MODELS,
                result = PREVIEW_CHECK,
              ),
              active = "jobfinder-qwen:latest",
              onEvent = {},
              onUse = {},
            )
          },
        )
      },
      keys = { OnlineKeysContent(PREVIEW_KEYS_STATE, onEvent = {}) },
      section = SettingsSection.AI,
      onBack = {},
    )
  }
}

@Preview(
  name = "AI Settings Dark",
  widthDp = 412,
  heightDp = 915,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun AiModelLocalDarkPreview() {
  PreviewHost(darkTheme = true) {
    SettingsContent(
      state = SettingsUiState(loading = false, scanner = ScannerSettings(), desktop = true),
      onEvent = {},
      snackbar = remember { SnackbarHostState() },
      ai = { AiModelContent(AiUiState(loading = false), onEvent = {}) },
      keys = { OnlineKeysContent(PREVIEW_KEYS_STATE, onEvent = {}) },
      section = SettingsSection.AI,
      onBack = {},
    )
  }
}

@Preview(name = "AI Online", widthDp = 480, showBackground = true)
@Composable
private fun AiModelOnlinePreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    AiModelContent(
      AiUiState(
        loading = false,
        saved = AiSettings(AiProvider.ANTHROPIC, "claude-haiku-5-5"),
        provider = AiProvider.ANTHROPIC,
        model = "claude-haiku-5-5",
        keysSaved = setOf(AiProvider.ANTHROPIC),
        notice = AiNotice.Works,
      ),
      onEvent = {},
    )
  }
}

@Preview(name = "AI Failed", widthDp = 480, showBackground = true)
@Composable
private fun AiModelFailedPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    AiModelContent(
      AiUiState(
        loading = false,
        provider = AiProvider.CUSTOM,
        model = "qwen3-8b",
        baseUrl = "http://localhost:1234/v1",
        notice = AiNotice.Failed("Connection refused"),
      ),
      onEvent = {},
    )
  }
}

@Preview(name = "Local Models Light", widthDp = 480, showBackground = true)
@Composable
private fun LocalModelsLightPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    Box(Modifier.padding(16.dp)) {
      LocalModelsSection(
        LocalModelsUiState(
          loading = false,
          profile = PcProfile(15.9, "NVIDIA GeForce RTX 4060", 8.6, 212.0),
          models = PREVIEW_MODELS,
          result = PREVIEW_CHECK,
        ),
        active = "jobfinder-qwen:latest",
        onEvent = {},
        onUse = {},
      )
    }
  }
}

@Preview(
  name = "Local Models Dark",
  widthDp = 480,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun LocalModelsDarkPreview() {
  PreviewHost(darkTheme = true, fillMaxSize = false) {
    Box(Modifier.padding(16.dp)) {
      LocalModelsSection(
        LocalModelsUiState(loading = false, ollamaRunning = false),
        active = "jobfinder-qwen:latest",
        onEvent = {},
        onUse = {},
      )
    }
  }
}

@Preview(name = "Local Models Add", widthDp = 480, heightDp = 720, showBackground = true)
@Composable
private fun LocalModelsAddDialogPreview() {
  PreviewHost(darkTheme = false) {
    LocalModelsSection(
      LocalModelsUiState(
        loading = false,
        models = PREVIEW_MODELS.take(1),
        add =
          AddModelState(
            tab = AddTab.HUGGING_FACE,
            hfQuery = "qwen3 8b",
            hfResults = listOf(HfRepo("unsloth/Qwen3-8B-GGUF", 412_000, 90)),
            hfRepo = "unsloth/Qwen3-8B-GGUF",
            quants = listOf(HfQuant("Q4_K_M", 5_030_000_000)),
            quant = "Q4_K_M",
          ),
      ),
      active = "jobfinder-qwen:latest",
      onEvent = {},
      onUse = {},
    )
  }
}

@Preview(name = "Online Keys Empty", widthDp = 480, showBackground = true)
@Composable
private fun OnlineKeysEmptyLightPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    Column(Modifier.verticalScroll(rememberScrollState())) {
      OnlineKeysContent(OnlineKeysUiState(loading = false, draft = "gsk_example"), onEvent = {})
    }
  }
}

@Preview(name = "Online Keys OpenCode", widthDp = 480, showBackground = true)
@Composable
private fun OnlineKeysOpenCodePreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    Column(Modifier.verticalScroll(rememberScrollState())) {
      OnlineKeysContent(
        OnlineKeysUiState(
          loading = false,
          pool =
            AiKeysState(
              routing = AiRouting(openCode = OpenCodeChoice(enabled = true)),
              now = SampleData.NOW,
              openCode = OpenCodeStatus(installed = true, version = "opencode v2.0.31"),
            ),
        ),
        onEvent = {},
      )
    }
  }
}

@Preview(name = "AI Problems Light", widthDp = 412, heightDp = 480, showBackground = true)
@Composable
private fun AiProblemsWarningLightPreview() {
  PreviewHost(darkTheme = false) {
    AiProblemsWarningDialog(
      problems =
        listOf(
          AiProblem(
            routeId = "g",
            name = "Groq",
            kind = AiProblemKind.KEY_EXPIRED,
            pausedUntil = SampleData.NOW + 4 * 3_600_000L,
          )
        ),
      now = SampleData.NOW,
      onOpenSettings = {},
      onMute = {},
      onDismiss = {},
    )
  }
}

@Preview(
  name = "AI Problems Dark",
  widthDp = 412,
  heightDp = 480,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun AiProblemsWarningDarkPreview() {
  PreviewHost(darkTheme = true) {
    AiProblemsWarningDialog(
      problems =
        listOf(
          AiProblem(
            routeId = "g",
            name = "Groq",
            kind = AiProblemKind.FAILING,
            detail = "429 Too Many Requests",
            failures = 3,
            pausedUntil = SampleData.NOW + 2 * 3_600_000L,
          )
        ),
      now = SampleData.NOW,
      onOpenSettings = {},
      onMute = {},
      onDismiss = {},
    )
  }
}
