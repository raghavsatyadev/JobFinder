@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.jobfinder.ui.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ai_address
import io.github.raghavsatyadev.jobfinder.resources.ai_address_hint
import io.github.raghavsatyadev.jobfinder.resources.ai_failed
import io.github.raghavsatyadev.jobfinder.resources.ai_hint
import io.github.raghavsatyadev.jobfinder.resources.ai_key
import io.github.raghavsatyadev.jobfinder.resources.ai_key_missing
import io.github.raghavsatyadev.jobfinder.resources.ai_key_optional
import io.github.raghavsatyadev.jobfinder.resources.ai_key_remove
import io.github.raghavsatyadev.jobfinder.resources.ai_key_saved
import io.github.raghavsatyadev.jobfinder.resources.ai_keys_unavailable
import io.github.raghavsatyadev.jobfinder.resources.ai_model
import io.github.raghavsatyadev.jobfinder.resources.ai_model_blank
import io.github.raghavsatyadev.jobfinder.resources.ai_online_warning
import io.github.raghavsatyadev.jobfinder.resources.ai_provider_anthropic
import io.github.raghavsatyadev.jobfinder.resources.ai_provider_custom
import io.github.raghavsatyadev.jobfinder.resources.ai_provider_gemini
import io.github.raghavsatyadev.jobfinder.resources.ai_provider_groq
import io.github.raghavsatyadev.jobfinder.resources.ai_provider_huggingface
import io.github.raghavsatyadev.jobfinder.resources.ai_provider_nvidia
import io.github.raghavsatyadev.jobfinder.resources.ai_provider_ollama
import io.github.raghavsatyadev.jobfinder.resources.ai_provider_ollama_hint
import io.github.raghavsatyadev.jobfinder.resources.ai_provider_openai
import io.github.raghavsatyadev.jobfinder.resources.ai_provider_openrouter
import io.github.raghavsatyadev.jobfinder.resources.ai_save
import io.github.raghavsatyadev.jobfinder.resources.ai_save_failed
import io.github.raghavsatyadev.jobfinder.resources.ai_saved
import io.github.raghavsatyadev.jobfinder.resources.ai_test
import io.github.raghavsatyadev.jobfinder.resources.ai_test_ok
import io.github.raghavsatyadev.jobfinder.resources.ai_testing
import io.github.raghavsatyadev.jobfinder.resources.ic_check_circle_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_error_outline_filled
import io.github.raghavsatyadev.jobfinder.shared.model.AiProvider
import io.github.raghavsatyadev.jobfinder.shared.model.AiSettings
import io.github.raghavsatyadev.jobfinder.ui.components.WavyProgress
import io.github.raghavsatyadev.jobfinder.ui.platform.FastGpuEngine
import io.github.raghavsatyadev.jobfinder.ui.platform.LocalModels
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.getKoin
import org.koin.compose.viewmodel.koinViewModel

/** The AI model section of Settings, from its ViewModel. */
@Composable
fun AiModelSettings() {
  val viewModel = koinViewModel<AiModelViewModel>()
  val state by viewModel.state.collectAsStateWithLifecycle()
  val koin = getKoin()
  val hasLocalModels = koin.getOrNull<LocalModels>() != null
  val hasFastGpu = koin.getOrNull<FastGpuEngine>() != null
  AiModelContent(
    state,
    viewModel::onEvent,
    local =
      if (hasLocalModels || hasFastGpu) {
        {
          Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            if (hasFastGpu) {
              val fastGpu = koinViewModel<FastGpuViewModel>()
              val fastGpuState by fastGpu.state.collectAsStateWithLifecycle()
              FastGpuSection(
                state = fastGpuState,
                onEvent = { event ->
                  fastGpu.onEvent(event) { viewModel.onEvent(AiUiEvent.Reload) }
                },
              )
            }
            if (hasLocalModels) {
              val models = koinViewModel<LocalModelsViewModel>()
              val modelsState by models.state.collectAsStateWithLifecycle()
              LocalModelsSection(modelsState, state.model, models::onEvent) {
                viewModel.onEvent(AiUiEvent.SetModel(it))
              }
            }
          }
        }
      } else null,
  )
}

private val PROVIDERS: List<Pair<AiProvider, StringResource>> =
  listOf(
    AiProvider.OLLAMA to Res.string.ai_provider_ollama,
    AiProvider.OPENAI to Res.string.ai_provider_openai,
    AiProvider.ANTHROPIC to Res.string.ai_provider_anthropic,
    AiProvider.GEMINI to Res.string.ai_provider_gemini,
    AiProvider.OPENROUTER to Res.string.ai_provider_openrouter,
    AiProvider.NVIDIA to Res.string.ai_provider_nvidia,
    AiProvider.GROQ to Res.string.ai_provider_groq,
    AiProvider.HUGGINGFACE to Res.string.ai_provider_huggingface,
    AiProvider.CUSTOM to Res.string.ai_provider_custom,
  )

/** The provider's name as shown in Settings. */
internal fun providerName(provider: AiProvider): StringResource =
  PROVIDERS.first { it.first == provider }.second

@Composable
fun AiModelContent(
  state: AiUiState,
  onEvent: (AiUiEvent) -> Unit,
  /** The models on this computer, shown with the local provider; `null` leaves it out. */
  local: (@Composable () -> Unit)? = null,
) {
  val busy = state.testing || state.saving || state.loading
  Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
    Column(
      Modifier.widthIn(max = 820.dp).fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        stringResource(Res.string.ai_hint),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        PROVIDERS.forEachIndexed { index, (provider, label) ->
          val enabled = !provider.online || state.keysAvailable
          val selected = state.provider == provider
          ProviderRow(
            provider = provider,
            label = label,
            selected = selected,
            enabled = enabled && !busy,
            radioEnabled = enabled,
            index = index,
            count = PROVIDERS.size,
            onClick = { onEvent(AiUiEvent.SetProvider(provider)) },
          )
        }
      }
      if (!state.keysAvailable) {
        Text(
          stringResource(Res.string.ai_keys_unavailable),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      if (state.provider.online) {
        Surface(
          color = MaterialTheme.colorScheme.tertiaryContainer,
          contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
          shape = MaterialTheme.shapes.medium,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            stringResource(Res.string.ai_online_warning),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
          )
        }
      }
      OutlinedTextField(
        value = state.model,
        onValueChange = { onEvent(AiUiEvent.SetModel(it)) },
        label = { Text(stringResource(Res.string.ai_model)) },
        textStyle =
          MaterialTheme.typography.bodyLarge.copy(
            fontFamily = FontFamily.Monospace,
            fontFeatureSettings = "tnum",
          ),
        singleLine = true,
        enabled = !busy,
        modifier = Modifier.fillMaxWidth(),
      )
      if (state.provider == AiProvider.CUSTOM) {
        OutlinedTextField(
          value = state.baseUrl,
          onValueChange = { onEvent(AiUiEvent.SetBaseUrl(it)) },
          label = { Text(stringResource(Res.string.ai_address)) },
          supportingText = { Text(stringResource(Res.string.ai_address_hint)) },
          textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = FontFamily.Monospace),
          singleLine = true,
          enabled = !busy,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
          modifier = Modifier.fillMaxWidth(),
        )
      }
      if (state.provider.online) {
        OutlinedTextField(
          value = state.key,
          onValueChange = { onEvent(AiUiEvent.SetKey(it)) },
          label = {
            Text(
              stringResource(
                if (state.provider.needsKey) Res.string.ai_key else Res.string.ai_key_optional
              )
            )
          },
          supportingText =
            if (state.keySaved) {
              { Text(stringResource(Res.string.ai_key_saved)) }
            } else null,
          singleLine = true,
          enabled = !busy,
          visualTransformation = PasswordVisualTransformation(),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
          modifier = Modifier.fillMaxWidth(),
        )
      }
      if (state.testing || state.saving) {
        if (state.testing) {
          Text(stringResource(Res.string.ai_testing), style = MaterialTheme.typography.bodyMedium)
        }
        WavyProgress()
      }
      state.notice?.let { Notice(it, state.draft().model) }
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Button(
          onClick = { onEvent(AiUiEvent.Save) },
          enabled = !busy && state.changed,
          shapes = ButtonDefaults.shapes(),
        ) {
          Text(stringResource(Res.string.ai_save))
        }
        OutlinedButton(
          onClick = { onEvent(AiUiEvent.Test) },
          enabled = !busy,
          shapes = ButtonDefaults.shapes(),
        ) {
          Text(stringResource(Res.string.ai_test))
        }
        if (state.provider.online && state.keySaved) {
          FilledTonalButton(
            onClick = { onEvent(AiUiEvent.RemoveKey) },
            enabled = !busy,
            shapes = ButtonDefaults.shapes(),
            colors =
              ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
              ),
          ) {
            Text(stringResource(Res.string.ai_key_remove))
          }
        }
      }
      if (state.provider == AiProvider.OLLAMA) local?.invoke()
    }
  }
}

@Composable
private fun ProviderRow(
  provider: AiProvider,
  label: StringResource,
  selected: Boolean,
  enabled: Boolean,
  radioEnabled: Boolean,
  index: Int,
  count: Int,
  onClick: () -> Unit,
) {
  val interaction = remember { MutableInteractionSource() }
  val hovered by interaction.collectIsHoveredAsState()
  val colors = MaterialTheme.colorScheme
  val container by
    animateColorAsState(
      targetValue =
        when {
          selected -> colors.secondaryContainer
          hovered && enabled -> colors.surfaceContainerHigh
          else -> colors.surfaceContainerLow
        },
      animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
      label = "provider row container",
    )
  Surface(
    shape = segmentedRowShape(index, count),
    color = container,
    modifier = Modifier.fillMaxWidth().hoverable(interaction),
  ) {
    Row(
      Modifier.fillMaxWidth()
        .selectable(
          selected = selected,
          interactionSource = interaction,
          indication = LocalIndication.current,
          enabled = enabled,
          role = Role.RadioButton,
          onClick = onClick,
        )
        .padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      RadioButton(selected = selected, onClick = null, enabled = radioEnabled)
      Column(Modifier.padding(start = 12.dp)) {
        Text(
          stringResource(label),
          style = MaterialTheme.typography.bodyLarge,
          color = if (selected) colors.onSecondaryContainer else colors.onSurface,
        )
        if (provider == AiProvider.OLLAMA) {
          Text(
            stringResource(Res.string.ai_provider_ollama_hint),
            style = MaterialTheme.typography.bodySmall,
            color =
              if (selected) colors.onSecondaryContainer.copy(alpha = 0.8f)
              else colors.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Preview(name = "AI Settings Light", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun AiModelLocalLightPreview() {
  SettingsPreviewData.SectionHost(SettingsSection.AI, darkTheme = false) {
    AiModelContent(
      state = AiUiState(loading = false),
      onEvent = {},
      local = {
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
      },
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
  SettingsPreviewData.SectionHost(SettingsSection.AI, darkTheme = true) {
    AiModelContent(AiUiState(loading = false), onEvent = {})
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

@Composable
private fun Notice(notice: AiNotice, model: String) {
  val good = notice == AiNotice.Saved || notice == AiNotice.Works
  val text =
    when (notice) {
      AiNotice.Saved -> stringResource(Res.string.ai_saved, model)
      AiNotice.Works -> stringResource(Res.string.ai_test_ok)
      AiNotice.KeyMissing -> stringResource(Res.string.ai_key_missing)
      AiNotice.ModelBlank -> stringResource(Res.string.ai_model_blank)
      AiNotice.SaveFailed -> stringResource(Res.string.ai_save_failed)
      is AiNotice.Failed -> stringResource(Res.string.ai_failed, notice.reason)
    }
  val color = if (good) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Icon(
      if (good) vectorResource(Res.drawable.ic_check_circle_filled)
      else vectorResource(Res.drawable.ic_error_outline_filled),
      contentDescription = null,
      tint = color,
      modifier = Modifier.size(20.dp),
    )
    Text(text, style = MaterialTheme.typography.bodyMedium, color = color)
  }
}
