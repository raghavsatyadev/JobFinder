@file:OptIn(
  ExperimentalMaterial3ExpressiveApi::class,
  ExperimentalMaterial3Api::class,
  ExperimentalLayoutApi::class,
)

package io.github.raghavsatyadev.jobfinder.ui.filters

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.common_collapsed
import io.github.raghavsatyadev.jobfinder.resources.common_error_generic
import io.github.raghavsatyadev.jobfinder.resources.common_expanded
import io.github.raghavsatyadev.jobfinder.resources.filters_companies_intro
import io.github.raghavsatyadev.jobfinder.resources.filters_companies_title
import io.github.raghavsatyadev.jobfinder.resources.filters_intro
import io.github.raghavsatyadev.jobfinder.resources.filters_prompt_row_hint
import io.github.raghavsatyadev.jobfinder.resources.filters_prompt_title
import io.github.raghavsatyadev.jobfinder.resources.filters_saved
import io.github.raghavsatyadev.jobfinder.resources.filters_title
import io.github.raghavsatyadev.jobfinder.resources.ic_expand_more_filled
import io.github.raghavsatyadev.jobfinder.resources.offline_saved_later
import io.github.raghavsatyadev.jobfinder.resources.settings_section_prompts
import io.github.raghavsatyadev.jobfinder.shared.repository.AiPromptsRepository
import io.github.raghavsatyadev.jobfinder.ui.components.ErrorState
import io.github.raghavsatyadev.jobfinder.ui.components.LoadingState
import io.github.raghavsatyadev.jobfinder.ui.components.LocalComputerOffline
import io.github.raghavsatyadev.jobfinder.ui.components.OfflineNote
import io.github.raghavsatyadev.jobfinder.ui.components.aboveBarOrImePadding
import io.github.raghavsatyadev.jobfinder.ui.components.paddingAbove
import io.github.raghavsatyadev.jobfinder.ui.components.screenInsets
import io.github.raghavsatyadev.jobfinder.ui.components.scrollBottom
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import io.github.raghavsatyadev.jobfinder.ui.theme.animationsEnabled
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.getKoin
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** Koin bindings of the AI filters feature. */
val aiFiltersUiModule = module {
  viewModelOf(::AiFiltersViewModel)
  viewModelOf(::AiPromptsViewModel)
}

/** The advanced-matching prompt, the company blacklist and the AI instructions. */
@Composable
fun AiFiltersScreen() {
  val viewModel = koinViewModel<AiFiltersViewModel>()
  val state by viewModel.state.collectAsStateWithLifecycle()
  val snackbar = remember { SnackbarHostState() }
  LaunchedEffect(viewModel) {
    viewModel.effects.collect { effect ->
      val message =
        when (effect) {
          AiFiltersEffect.Saved -> getString(Res.string.filters_saved)
          is AiFiltersEffect.Failed -> effect.message ?: getString(Res.string.common_error_generic)
        }
      snackbar.showSnackbar(message)
    }
  }
  AiFiltersContent(
    state,
    viewModel::onEvent,
    snackbar,
    prompts =
      if (getKoin().getOrNull<AiPromptsRepository>() != null) ({ AiPromptsSection() }) else null,
  )
}

/** The AI filters screen for [state]; stateless, so previews and screenshots can show any state. */
@Composable
fun AiFiltersContent(
  state: AiFiltersUiState,
  onEvent: (AiFiltersEvent) -> Unit,
  snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
  /** The AI instructions; `null` leaves them out. */
  prompts: (@Composable () -> Unit)? = null,
) {
  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          // On a wide window the title starts where the centred 820 dp form's text starts: the
          // title slot begins 16 dp in and ends 4 dp short, so an 800 dp centred box lines up.
          Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            Text(
              stringResource(Res.string.filters_title),
              modifier = Modifier.widthIn(max = 800.dp).fillMaxWidth(),
            )
          }
        }
      )
    },
    snackbarHost = { SnackbarHost(snackbarHostState) },
    contentWindowInsets = screenInsets(),
    bottomBar = {
      // Only once there is something to save; offline the save waits on the phone.
      val motion = MaterialTheme.motionScheme
      AnimatedVisibility(
        visible = state.dirty,
        enter =
          expandVertically(motion.defaultSpatialSpec(), expandFrom = Alignment.Bottom) +
            fadeIn(motion.defaultEffectsSpec()),
        exit = fadeOut(motion.fastEffectsSpec()) + shrinkVertically(motion.fastSpatialSpec()),
        // Floats above the tab bar (or the keyboard when open) without double-counting either.
        modifier = Modifier.aboveBarOrImePadding(),
      ) {
        SaveBar(state, onEvent)
      }
    },
  ) { padding ->
    Box(Modifier.fillMaxSize().paddingAbove(padding).imePadding()) {
      when {
        state.saved == null && state.loadFailed ->
          ErrorState(
            message = state.loadErrorMessage ?: stringResource(Res.string.common_error_generic),
            onRetry = { onEvent(AiFiltersEvent.Retry) },
          )
        state.saved == null -> LoadingState()
        else -> Form(state, onEvent, prompts)
      }
    }
  }
}

@Preview(name = "Light", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun AiFiltersLightPreview() {
  PreviewHost(darkTheme = false) {
    AiFiltersContent(
      state = AiFiltersPreviewData.loaded(),
      onEvent = {},
      prompts = { AiPromptsContent(AiFiltersPreviewData.promptsState(), onEvent = {}) },
    )
  }
}

@Preview(
  name = "Dark",
  widthDp = 412,
  heightDp = 915,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun AiFiltersDarkPreview() {
  PreviewHost(darkTheme = true) {
    AiFiltersContent(
      state = AiFiltersPreviewData.loaded(),
      onEvent = {},
      prompts = { AiPromptsContent(AiFiltersPreviewData.promptsState(), onEvent = {}) },
    )
  }
}

@Preview(name = "Edited", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun AiFiltersEditedPreview() {
  PreviewHost(darkTheme = false) {
    AiFiltersContent(state = AiFiltersPreviewData.edited(), onEvent = {})
  }
}

@Preview(name = "Empty", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun AiFiltersEmptyPreview() {
  PreviewHost(darkTheme = false) {
    AiFiltersContent(state = AiFiltersPreviewData.empty(), onEvent = {})
  }
}

@Preview(name = "Loading", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun AiFiltersLoadingPreview() {
  PreviewHost(darkTheme = false) {
    AiFiltersContent(state = AiFiltersPreviewData.loading(), onEvent = {})
  }
}

@Preview(name = "Error", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun AiFiltersErrorPreview() {
  PreviewHost(darkTheme = false) {
    AiFiltersContent(state = AiFiltersPreviewData.error(), onEvent = {})
  }
}

@Preview(name = "Offline", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun AiFiltersOfflinePreview() {
  PreviewHost(darkTheme = false, offline = true) {
    AiFiltersContent(state = AiFiltersPreviewData.loaded(), onEvent = {})
  }
}

@Composable
private fun Form(
  state: AiFiltersUiState,
  onEvent: (AiFiltersEvent) -> Unit,
  prompts: (@Composable () -> Unit)?,
) {
  Box(
    Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      Modifier.widthIn(max = 820.dp)
        .fillMaxWidth()
        .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 16.dp + scrollBottom())
        // The save bar floats over the end of the form while it shows.
        .padding(bottom = if (state.dirty) saveBarSpace() else 0.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      if (LocalComputerOffline.current) {
        OfflineNote(text = stringResource(Res.string.offline_saved_later))
      }
      Text(
        stringResource(Res.string.filters_intro),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      // What to filter out is one of the AI's instructions: it heads them, open.
      Card(
        shape = MaterialTheme.shapes.large,
        colors =
          CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            stringResource(Res.string.settings_section_prompts),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.semantics { heading() },
          )
          FilterPromptItem(state, onEvent)
          if (prompts != null) {
            prompts()
          }
        }
      }
      Section(stringResource(Res.string.filters_companies_title)) {
        Text(
          stringResource(Res.string.filters_companies_intro),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        CompanyInput(state, onEvent)
        CompanyChips(state.companies, enabled = editable(state), onEvent = onEvent)
      }
    }
  }
}

/** "What to filter out" as a row of the AI instructions, closed like the others. */
@Composable
private fun FilterPromptItem(state: AiFiltersUiState, onEvent: (AiFiltersEvent) -> Unit) {
  var open by rememberSaveable { mutableStateOf(false) }
  val interaction = remember { MutableInteractionSource() }
  val hovered by interaction.collectIsHoveredAsState()
  val motion = MaterialTheme.motionScheme
  val colors = MaterialTheme.colorScheme
  val container by
    animateColorAsState(
      targetValue = if (hovered || open) colors.surfaceContainerHigh else colors.surfaceContainer,
      animationSpec = motion.fastEffectsSpec(),
      label = "filter prompt row",
    )
  val expandedState =
    stringResource(if (open) Res.string.common_expanded else Res.string.common_collapsed)
  Surface(
    shape = MaterialTheme.shapes.medium,
    color = container,
    modifier = Modifier.fillMaxWidth().hoverable(interaction),
  ) {
    Column {
      Row(
        Modifier.fillMaxWidth()
          .semantics { stateDescription = expandedState }
          .clickable(
            interactionSource = interaction,
            indication = LocalIndication.current,
            role = Role.Button,
          ) {
            open = !open
          }
          .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Column(Modifier.weight(1f)) {
          Text(
            stringResource(Res.string.filters_prompt_title),
            style = MaterialTheme.typography.titleSmall,
          )
          Text(
            stringResource(Res.string.filters_prompt_row_hint),
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
          )
        }
        Icon(
          vectorResource(Res.drawable.ic_expand_more_filled),
          contentDescription = null,
          modifier = Modifier.graphicsLayer { rotationZ = if (open) 180f else 0f },
        )
      }
      AnimatedVisibility(
        visible = open,
        enter =
          if (animationsEnabled())
            expandVertically(motion.defaultSpatialSpec()) + fadeIn(motion.defaultEffectsSpec())
          else fadeIn(motion.fastEffectsSpec()),
        exit = fadeOut(motion.fastEffectsSpec()),
      ) {
        Box(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)) {
          PromptField(state, onEvent)
        }
      }
    }
  }
}
