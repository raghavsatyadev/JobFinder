@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package io.github.raghavsatyadev.jobfinder.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ic_add_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_delete_filled
import io.github.raghavsatyadev.jobfinder.resources.models_add
import io.github.raghavsatyadev.jobfinder.resources.models_none
import io.github.raghavsatyadev.jobfinder.resources.models_ollama_off
import io.github.raghavsatyadev.jobfinder.resources.models_remove
import io.github.raghavsatyadev.jobfinder.resources.models_remove_text
import io.github.raghavsatyadev.jobfinder.resources.models_remove_title
import io.github.raghavsatyadev.jobfinder.resources.models_title
import io.github.raghavsatyadev.jobfinder.ui.components.ConfirmDialog
import io.github.raghavsatyadev.jobfinder.ui.platform.HfQuant
import io.github.raghavsatyadev.jobfinder.ui.platform.HfRepo
import io.github.raghavsatyadev.jobfinder.ui.platform.ModelSource
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

/**
 * The local models part of Settings -> AI model: the PC's tier, the models Ollama has with their
 * last check, adding one and the result of a check. [active] is the model in the Model field;
 * [onUse] puts another one there.
 */
@Composable
fun LocalModelsSection(
  state: LocalModelsUiState,
  active: String,
  onEvent: (LocalModelsEvent) -> Unit,
  onUse: (String) -> Unit,
) {
  Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
    Column(
      Modifier.widthIn(max = 820.dp).fillMaxWidth().padding(top = 4.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        stringResource(Res.string.models_title),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
      )
      state.profile?.let { Profile(it, state, onEvent) }
      if (!state.ollamaRunning) {
        Surface(
          color = MaterialTheme.colorScheme.errorContainer,
          contentColor = MaterialTheme.colorScheme.onErrorContainer,
          shape = MaterialTheme.shapes.medium,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            stringResource(Res.string.models_ollama_off),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
          )
        }
      } else if (!state.loading && state.models.isEmpty()) {
        Text(stringResource(Res.string.models_none), style = MaterialTheme.typography.bodyMedium)
      }
      if (state.models.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
          state.models.forEachIndexed { index, model ->
            ModelRow(
              model = model,
              index = index,
              count = state.models.size,
              inUse = sameModel(model.name, active),
              busy = state.busy,
              onEvent = onEvent,
              onUse = onUse,
            )
          }
        }
      }
      Progress(state, onEvent)
      state.result?.let { Result(it, onEvent, onUse) }
      OutlinedButton(
        onClick = { onEvent(LocalModelsEvent.OpenAdd) },
        enabled = state.ollamaRunning && !state.busy,
        shapes = ButtonDefaults.shapes(),
      ) {
        Icon(
          vectorResource(Res.drawable.ic_add_filled),
          contentDescription = null,
          Modifier.size(ButtonDefaults.IconSize),
        )
        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
        Text(stringResource(Res.string.models_add))
      }
    }
  }
  state.add?.let { AddDialog(it, onEvent) }
  state.confirmDownload?.let { DownloadDialog(it, onEvent) }
  state.confirmRemove?.let { model ->
    ConfirmDialog(
      icon = vectorResource(Res.drawable.ic_delete_filled),
      title = stringResource(Res.string.models_remove_title, model),
      text = stringResource(Res.string.models_remove_text),
      confirmLabel = stringResource(Res.string.models_remove),
      onConfirm = { onEvent(LocalModelsEvent.ConfirmRemove) },
      onDismiss = { onEvent(LocalModelsEvent.DismissRemove) },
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
          profile = SettingsPreviewData.profile,
          models = SettingsPreviewData.models,
          result = SettingsPreviewData.check,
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

@Preview(name = "Local Models Desktop", widthDp = 1280, heightDp = 800, showBackground = true)
@Composable
private fun LocalModelsDesktopPreview() {
  PreviewHost(darkTheme = true) {
    Box(Modifier.padding(16.dp)) {
      LocalModelsSection(
        LocalModelsUiState(
          loading = false,
          profile = SettingsPreviewData.profile,
          models = SettingsPreviewData.models,
          result = SettingsPreviewData.check,
        ),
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
        models = SettingsPreviewData.models.take(1),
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

/** `jobfinder-qwen` and `jobfinder-qwen:latest` are the same model. */
internal fun sameModel(a: String, b: String) =
  a.trim().removeSuffix(":latest") == b.trim().removeSuffix(":latest")

/** The name the app registers [source] as; the same rule as the desktop's `ModelNames`. */
internal fun suggestedName(source: ModelSource): String =
  when (source) {
    is ModelSource.HuggingFace ->
      "jobfinder-" +
        (source.repo.substringAfterLast('/').removeSuffix("-GGUF") + "-" + source.quant).lowercase()
    is ModelSource.Library -> "jobfinder-" + source.name.lowercase()
    is ModelSource.Link -> ""
  }
