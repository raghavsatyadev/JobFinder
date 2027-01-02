@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.jobfinder.ui.filters

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.energy.EnergyBadge
import io.github.raghavsatyadev.appkit.energy.EnergyButton
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.appkit.energy.EnergySecondaryButton
import io.github.raghavsatyadev.appkit.energy.EnergyTextField
import io.github.raghavsatyadev.appkit.energy.GlassPanel
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.common_collapsed
import io.github.raghavsatyadev.jobfinder.resources.common_expanded
import io.github.raghavsatyadev.jobfinder.resources.ic_expand_more_filled
import io.github.raghavsatyadev.jobfinder.resources.prompt_ats_review_hint
import io.github.raghavsatyadev.jobfinder.resources.prompt_ats_review_title
import io.github.raghavsatyadev.jobfinder.resources.prompt_default_title
import io.github.raghavsatyadev.jobfinder.resources.prompt_discard
import io.github.raghavsatyadev.jobfinder.resources.prompt_edited
import io.github.raghavsatyadev.jobfinder.resources.prompt_field
import io.github.raghavsatyadev.jobfinder.resources.prompt_ghost_match_hint
import io.github.raghavsatyadev.jobfinder.resources.prompt_ghost_match_title
import io.github.raghavsatyadev.jobfinder.resources.prompt_hide_default
import io.github.raghavsatyadev.jobfinder.resources.prompt_improve_hint
import io.github.raghavsatyadev.jobfinder.resources.prompt_improve_title
import io.github.raghavsatyadev.jobfinder.resources.prompt_interview_prep_hint
import io.github.raghavsatyadev.jobfinder.resources.prompt_interview_prep_title
import io.github.raghavsatyadev.jobfinder.resources.prompt_matching_hint
import io.github.raghavsatyadev.jobfinder.resources.prompt_matching_title
import io.github.raghavsatyadev.jobfinder.resources.prompt_parse_description_hint
import io.github.raghavsatyadev.jobfinder.resources.prompt_parse_description_title
import io.github.raghavsatyadev.jobfinder.resources.prompt_parse_list_hint
import io.github.raghavsatyadev.jobfinder.resources.prompt_parse_list_title
import io.github.raghavsatyadev.jobfinder.resources.prompt_reset
import io.github.raghavsatyadev.jobfinder.resources.prompt_save
import io.github.raghavsatyadev.jobfinder.resources.prompt_save_failed
import io.github.raghavsatyadev.jobfinder.resources.prompt_show_default
import io.github.raghavsatyadev.jobfinder.resources.prompt_tips_hint
import io.github.raghavsatyadev.jobfinder.resources.prompt_tips_title
import io.github.raghavsatyadev.jobfinder.resources.prompt_try
import io.github.raghavsatyadev.jobfinder.resources.prompt_try_ats
import io.github.raghavsatyadev.jobfinder.resources.prompt_try_excluded
import io.github.raghavsatyadev.jobfinder.resources.prompt_try_failed
import io.github.raghavsatyadev.jobfinder.resources.prompt_try_job
import io.github.raghavsatyadev.jobfinder.resources.prompt_try_kept
import io.github.raghavsatyadev.jobfinder.resources.prompt_try_not_saved
import io.github.raghavsatyadev.jobfinder.resources.prompt_trying
import io.github.raghavsatyadev.jobfinder.resources.prompt_warn_empty
import io.github.raghavsatyadev.jobfinder.resources.prompt_warn_format
import io.github.raghavsatyadev.jobfinder.resources.prompt_warn_missing
import io.github.raghavsatyadev.jobfinder.resources.prompt_warn_parsing
import io.github.raghavsatyadev.jobfinder.resources.prompt_warn_results
import io.github.raghavsatyadev.jobfinder.shared.model.AiPrompt
import io.github.raghavsatyadev.jobfinder.shared.model.PromptId
import io.github.raghavsatyadev.jobfinder.shared.model.PromptTrial
import io.github.raghavsatyadev.jobfinder.shared.model.PromptWarning
import io.github.raghavsatyadev.jobfinder.shared.model.tryable
import io.github.raghavsatyadev.jobfinder.ui.components.LocalComputerOffline
import io.github.raghavsatyadev.jobfinder.ui.components.WavyProgress
import io.github.raghavsatyadev.jobfinder.ui.theme.animationsEnabled
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
internal fun PromptItem(
  prompt: AiPrompt,
  index: Int,
  count: Int,
  state: AiPromptsUiState,
  onEvent: (AiPromptsEvent) -> Unit,
) {
  val open = state.open == prompt.id
  val interaction = remember { MutableInteractionSource() }
  val hovered by interaction.collectIsHoveredAsState()
  val motion = MaterialTheme.motionScheme
  val colors = MaterialTheme.colorScheme
  val expandedState =
    stringResource(if (open) Res.string.common_expanded else Res.string.common_collapsed)
  GlassPanel(
    shape = MaterialTheme.shapes.large,
    hue = if (open) EnergyHue.Violet else null,
    glow = { if (hovered || open) 0.24f else 0f },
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
            onEvent(AiPromptsEvent.Toggle(prompt.id))
          }
          .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Column(Modifier.weight(1f)) {
          Text(stringResource(prompt.id.title), style = MaterialTheme.typography.titleSmall)
          Text(
            stringResource(prompt.id.hint),
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
          )
        }
        if (prompt.edited) {
          EnergyBadge(hue = EnergyHue.Gold) { Text(stringResource(Res.string.prompt_edited)) }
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
        PromptEditor(prompt, state, onEvent)
      }
    }
  }
}

@Composable
internal fun PromptEditor(
  prompt: AiPrompt,
  state: AiPromptsUiState,
  onEvent: (AiPromptsEvent) -> Unit,
) {
  val saving = state.saving == prompt.id
  Column(
    Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    EnergyTextField(
      value = state.text(prompt),
      onValueChange = { onEvent(AiPromptsEvent.Edit(prompt.id, it.take(AiPrompt.MAX_LENGTH))) },
      label = stringResource(Res.string.prompt_field),
      enabled = !saving,
      singleLine = false,
      minLines = 6,
      maxLines = 16,
      hue = EnergyHue.Violet,
      textStyle = MaterialTheme.typography.bodyMedium,
      modifier = Modifier.fillMaxWidth(),
    )
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      if (state.changed(prompt)) {
        EnergyButton(
          onClick = { onEvent(AiPromptsEvent.Save(prompt.id)) },
          enabled = !saving,
          hue = EnergyHue.Violet,
        ) {
          Text(stringResource(Res.string.prompt_save))
        }
        EnergySecondaryButton(
          onClick = { onEvent(AiPromptsEvent.Discard(prompt.id)) },
          enabled = !saving,
        ) {
          Text(stringResource(Res.string.prompt_discard))
        }
      }
      if (prompt.edited) {
        EnergySecondaryButton(
          onClick = { onEvent(AiPromptsEvent.Reset(prompt.id)) },
          enabled = !saving,
        ) {
          Text(stringResource(Res.string.prompt_reset))
        }
      }
      if (prompt.id.tryable) {
        EnergySecondaryButton(
          onClick = { onEvent(AiPromptsEvent.TryIt(prompt.id)) },
          enabled = !saving && state.trying == null && !LocalComputerOffline.current,
          hue = EnergyHue.Violet,
        ) {
          Text(stringResource(Res.string.prompt_try))
        }
      }
      if (prompt.edited || state.changed(prompt)) {
        EnergySecondaryButton(onClick = { onEvent(AiPromptsEvent.ToggleDefault(prompt.id)) }) {
          Text(
            stringResource(
              if (prompt.id in state.showingDefault) Res.string.prompt_hide_default
              else Res.string.prompt_show_default
            )
          )
        }
      }
    }
    if (saving) WavyProgress(hue = EnergyHue.Violet)
    if (state.trying == prompt.id) {
      Text(
        stringResource(Res.string.prompt_trying),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      WavyProgress(hue = EnergyHue.Violet)
    }
    state.tryFailed
      ?.takeIf { it.first == prompt.id }
      ?.let { (_, reason) ->
        Text(
          stringResource(Res.string.prompt_try_failed, reason),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.error,
        )
      }
    state.trials[prompt.id]?.let { TrialResult(it) }
    state.message
      ?.takeIf { it.first == prompt.id }
      ?.let { (_, message) ->
        Text(
          stringResource(message),
          style = MaterialTheme.typography.bodyMedium,
          color =
            if (message == Res.string.prompt_save_failed) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    if (prompt.id in state.showingDefault) {
      GlassPanel(shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            stringResource(Res.string.prompt_default_title),
            style = MaterialTheme.typography.labelLarge,
          )
          SelectionContainer {
            Text(prompt.defaultText, style = MaterialTheme.typography.bodySmall)
          }
        }
      }
    }
  }
}

/** What a try answered, for the job it ran on. */
@Composable
internal fun TrialResult(trial: PromptTrial) {
  GlassPanel(
    shape = MaterialTheme.shapes.medium,
    hue = EnergyHue.Violet,
    glow = { 0.22f },
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text(
        stringResource(Res.string.prompt_try_job, trial.title, trial.company),
        style = MaterialTheme.typography.labelLarge,
      )
      trial.excluded?.let { excluded ->
        Text(
          if (excluded) {
            stringResource(Res.string.prompt_try_excluded, trial.reason.orEmpty())
          } else {
            stringResource(Res.string.prompt_try_kept)
          },
          style = MaterialTheme.typography.bodyMedium,
        )
      }
      trial.atsMatch?.let { match ->
        Text(
          stringResource(Res.string.prompt_try_ats, match),
          style = MaterialTheme.typography.bodyMedium,
        )
      }
      trial.assessment
        ?.takeIf { it.isNotBlank() }
        ?.let {
          Text(it, style = MaterialTheme.typography.bodySmall)
        }
      trial.fixes.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
      Text(
        stringResource(Res.string.prompt_try_not_saved),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
internal fun warningText(warning: PromptWarning): String =
  when (warning) {
    PromptWarning.Empty -> stringResource(Res.string.prompt_warn_empty)
    is PromptWarning.MissingTerms ->
      stringResource(Res.string.prompt_warn_missing, warning.terms.joinToString(", "))
    PromptWarning.MentionsFormat -> stringResource(Res.string.prompt_warn_format)
    PromptWarning.DrivesParsing -> stringResource(Res.string.prompt_warn_parsing)
    PromptWarning.ResultsChange -> stringResource(Res.string.prompt_warn_results)
  }

internal val PromptId.title: StringResource
  get() =
    when (this) {
      PromptId.MATCHING -> Res.string.prompt_matching_title
      PromptId.PARSE_LIST -> Res.string.prompt_parse_list_title
      PromptId.PARSE_DESCRIPTION -> Res.string.prompt_parse_description_title
      PromptId.ATS_REVIEW -> Res.string.prompt_ats_review_title
      PromptId.GHOST_MATCH -> Res.string.prompt_ghost_match_title
      PromptId.NEGOTIATION_TIPS -> Res.string.prompt_tips_title
      PromptId.RESUME_IMPROVE -> Res.string.prompt_improve_title
      PromptId.INTERVIEW_PREP -> Res.string.prompt_interview_prep_title
    }

internal val PromptId.hint: StringResource
  get() =
    when (this) {
      PromptId.MATCHING -> Res.string.prompt_matching_hint
      PromptId.PARSE_LIST -> Res.string.prompt_parse_list_hint
      PromptId.PARSE_DESCRIPTION -> Res.string.prompt_parse_description_hint
      PromptId.ATS_REVIEW -> Res.string.prompt_ats_review_hint
      PromptId.GHOST_MATCH -> Res.string.prompt_ghost_match_hint
      PromptId.NEGOTIATION_TIPS -> Res.string.prompt_tips_hint
      PromptId.RESUME_IMPROVE -> Res.string.prompt_improve_hint
      PromptId.INTERVIEW_PREP -> Res.string.prompt_interview_prep_hint
    }
