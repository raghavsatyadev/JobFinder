@file:OptIn(ExperimentalLayoutApi::class)

package io.github.raghavsatyadev.jobfinder.ui.filters

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.components.IconTooltip
import io.github.raghavsatyadev.appkit.energy.EnergyButton
import io.github.raghavsatyadev.appkit.energy.EnergyChip
import io.github.raghavsatyadev.appkit.energy.EnergyGhostButton
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.appkit.energy.EnergyIconButton
import io.github.raghavsatyadev.appkit.energy.EnergyOpenRing
import io.github.raghavsatyadev.appkit.energy.EnergySectionHeader
import io.github.raghavsatyadev.appkit.energy.EnergyTextField
import io.github.raghavsatyadev.appkit.energy.GlassPanel
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.filters_companies_empty
import io.github.raghavsatyadev.jobfinder.resources.filters_company_add
import io.github.raghavsatyadev.jobfinder.resources.filters_company_error_blank
import io.github.raghavsatyadev.jobfinder.resources.filters_company_error_duplicate
import io.github.raghavsatyadev.jobfinder.resources.filters_company_label
import io.github.raghavsatyadev.jobfinder.resources.filters_company_remove
import io.github.raghavsatyadev.jobfinder.resources.filters_discard
import io.github.raghavsatyadev.jobfinder.resources.filters_prompt_counter
import io.github.raghavsatyadev.jobfinder.resources.filters_prompt_hint
import io.github.raghavsatyadev.jobfinder.resources.filters_prompt_label
import io.github.raghavsatyadev.jobfinder.resources.filters_prompt_tips
import io.github.raghavsatyadev.jobfinder.resources.filters_prompt_too_long
import io.github.raghavsatyadev.jobfinder.resources.filters_save
import io.github.raghavsatyadev.jobfinder.resources.filters_unsaved
import io.github.raghavsatyadev.jobfinder.resources.ic_add_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_block_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_close_filled
import io.github.raghavsatyadev.jobfinder.shared.model.AdvancedMatchingConfig
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
internal fun Section(title: String, content: @Composable () -> Unit) {
  GlassPanel(shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      EnergySectionHeader(title = title, hue = EnergyHue.Violet)
      content()
    }
  }
}

@Composable
internal fun PromptField(state: AiFiltersUiState, onEvent: (AiFiltersEvent) -> Unit) {
  val max = AdvancedMatchingConfig.MAX_PROMPT_LENGTH
  val counter = stringResource(Res.string.filters_prompt_counter, state.prompt.length, max)
  val helper =
    if (state.promptTooLong) stringResource(Res.string.filters_prompt_too_long, max)
    else stringResource(Res.string.filters_prompt_tips)
  EnergyTextField(
    value = state.prompt,
    onValueChange = { onEvent(AiFiltersEvent.PromptChanged(it)) },
    label = stringResource(Res.string.filters_prompt_label),
    placeholder = stringResource(Res.string.filters_prompt_hint),
    isError = state.promptTooLong,
    enabled = editable(state),
    singleLine = false,
    minLines = 5,
    maxLines = 14,
    hue = EnergyHue.Violet,
    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
    supportingText = "$helper ($counter)",
    modifier = Modifier.fillMaxWidth(),
  )
}

@Composable
internal fun CompanyInput(state: AiFiltersUiState, onEvent: (AiFiltersEvent) -> Unit) {
  val add = { onEvent(AiFiltersEvent.AddCompany) }
  Row(verticalAlignment = Alignment.Top) {
    EnergyTextField(
      value = state.companyInput,
      onValueChange = { onEvent(AiFiltersEvent.CompanyInputChanged(it)) },
      label = stringResource(Res.string.filters_company_label),
      isError = state.companyError != null,
      supportingText =
        state.companyError?.let { error ->
          when (error) {
            CompanyError.Blank -> stringResource(Res.string.filters_company_error_blank)
            is CompanyError.Duplicate ->
              stringResource(Res.string.filters_company_error_duplicate, error.existing)
          }
        },
      singleLine = true,
      enabled = editable(state),
      hue = EnergyHue.Violet,
      keyboardOptions =
        KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
      keyboardActions = KeyboardActions(onDone = { add() }),
      modifier = Modifier.weight(1f),
    )
    Spacer(Modifier.width(8.dp))
    IconTooltip(stringResource(Res.string.filters_company_add)) {
      EnergyIconButton(
        onClick = add,
        enabled = editable(state),
        hue = EnergyHue.Violet,
        modifier = Modifier.padding(top = 6.dp),
      ) {
        Icon(
          vectorResource(Res.drawable.ic_add_filled),
          contentDescription = stringResource(Res.string.filters_company_add),
        )
      }
    }
  }
}

@Composable
internal fun CompanyChips(
  companies: ImmutableList<String>,
  enabled: Boolean,
  onEvent: (AiFiltersEvent) -> Unit,
) {
  if (companies.isEmpty()) {
    Text(
      stringResource(Res.string.filters_companies_empty),
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    return
  }
  FlowRow(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    companies.forEach { company ->
      val remove = stringResource(Res.string.filters_company_remove, company)
      EnergyChip(
        selected = true,
        enabled = enabled,
        onClick = { onEvent(AiFiltersEvent.RemoveCompany(company)) },
        hue = EnergyHue.Coral,
        label = { Text(company) },
        leadingIcon = {
          Icon(
            vectorResource(Res.drawable.ic_block_filled),
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
        },
        trailingIcon = {
          Icon(
            vectorResource(Res.drawable.ic_close_filled),
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
        },
        modifier = Modifier.semantics { contentDescription = remove },
      )
    }
  }
}

/** The form takes changes but while saving; offline they are sent once the computer is back. */
internal fun editable(state: AiFiltersUiState): Boolean = !state.saving

/** Pinned under the form while it has unsaved changes: the note, discard and save. */
@Composable
internal fun SaveBar(state: AiFiltersUiState, onEvent: (AiFiltersEvent) -> Unit) {
  Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
    GlassPanel(
      hue = EnergyHue.Violet,
      glow = { 0.36f },
      shape = MaterialTheme.shapes.large,
      modifier =
        Modifier.widthIn(max = 820.dp).fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
      val noteWidth = 100.dp * LocalDensity.current.fontScale
      FlowRow(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          stringResource(Res.string.filters_unsaved),
          style = MaterialTheme.typography.bodyMedium,
          modifier =
            Modifier.weight(1f).widthIn(min = noteWidth).semantics {
              liveRegion = LiveRegionMode.Polite
            },
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
          verticalArrangement = Arrangement.spacedBy(4.dp),
          itemVerticalAlignment = Alignment.CenterVertically,
        ) {
          EnergyGhostButton(
            onClick = { onEvent(AiFiltersEvent.Discard) },
            enabled = !state.saving,
          ) {
            Text(stringResource(Res.string.filters_discard))
          }
          EnergyButton(
            onClick = { onEvent(AiFiltersEvent.Save) },
            enabled = state.canSave,
            hue = EnergyHue.Violet,
          ) {
            if (state.saving) {
              EnergyOpenRing(size = 18.dp, strokeWidth = 2.dp, hue = EnergyHue.Violet)
              Spacer(Modifier.width(8.dp))
            }
            Text(stringResource(Res.string.filters_save))
          }
        }
      }
    }
  }
}

/** The room the floating save bar takes over the end of the form. */
@Composable
internal fun saveBarSpace(): Dp = 84.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)
