@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.jobfinder.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.energy.EnergyBadge
import io.github.raghavsatyadev.appkit.energy.EnergyButton
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.appkit.energy.EnergySecondaryButton
import io.github.raghavsatyadev.appkit.energy.GlassPanel
import io.github.raghavsatyadev.appkit.energy.isDarkEnergy
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ic_download_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_memory_filled
import io.github.raghavsatyadev.jobfinder.resources.models_add_suggested
import io.github.raghavsatyadev.jobfinder.resources.models_cancel
import io.github.raghavsatyadev.jobfinder.resources.models_check
import io.github.raghavsatyadev.jobfinder.resources.models_checking
import io.github.raghavsatyadev.jobfinder.resources.models_chip_failed
import io.github.raghavsatyadev.jobfinder.resources.models_chip_match
import io.github.raghavsatyadev.jobfinder.resources.models_chip_no_samples
import io.github.raghavsatyadev.jobfinder.resources.models_chip_partial
import io.github.raghavsatyadev.jobfinder.resources.models_downloading
import io.github.raghavsatyadev.jobfinder.resources.models_downloading_unknown
import io.github.raghavsatyadev.jobfinder.resources.models_in_use
import io.github.raghavsatyadev.jobfinder.resources.models_never_checked
import io.github.raghavsatyadev.jobfinder.resources.models_pc
import io.github.raghavsatyadev.jobfinder.resources.models_pc_disk
import io.github.raghavsatyadev.jobfinder.resources.models_pc_gpu
import io.github.raghavsatyadev.jobfinder.resources.models_pc_memory
import io.github.raghavsatyadev.jobfinder.resources.models_pc_unknown
import io.github.raghavsatyadev.jobfinder.resources.models_registering
import io.github.raghavsatyadev.jobfinder.resources.models_remove
import io.github.raghavsatyadev.jobfinder.resources.models_tier_full
import io.github.raghavsatyadev.jobfinder.resources.models_tier_medium
import io.github.raghavsatyadev.jobfinder.resources.models_tier_online
import io.github.raghavsatyadev.jobfinder.resources.models_tier_row_full
import io.github.raghavsatyadev.jobfinder.resources.models_tier_row_medium
import io.github.raghavsatyadev.jobfinder.resources.models_tier_row_online
import io.github.raghavsatyadev.jobfinder.resources.models_tier_row_small
import io.github.raghavsatyadev.jobfinder.resources.models_tier_row_split
import io.github.raghavsatyadev.jobfinder.resources.models_tier_small
import io.github.raghavsatyadev.jobfinder.resources.models_tier_split
import io.github.raghavsatyadev.jobfinder.resources.models_tier_unknown
import io.github.raghavsatyadev.jobfinder.resources.models_tiers_title
import io.github.raghavsatyadev.jobfinder.resources.models_use
import io.github.raghavsatyadev.jobfinder.shared.model.ModelCheck
import io.github.raghavsatyadev.jobfinder.shared.model.ModelCheckState
import io.github.raghavsatyadev.jobfinder.ui.components.WavyProgress
import io.github.raghavsatyadev.jobfinder.ui.platform.LocalModel
import io.github.raghavsatyadev.jobfinder.ui.platform.ModelProgress
import io.github.raghavsatyadev.jobfinder.ui.platform.ModelTier
import io.github.raghavsatyadev.jobfinder.ui.platform.PcProfile
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

internal fun segmentedRowShape(index: Int, count: Int): CornerBasedShape {
  val outer = 22.dp
  val inner = 6.dp
  return RoundedCornerShape(
    topStart = if (index == 0) outer else inner,
    topEnd = if (index == 0) outer else inner,
    bottomStart = if (index == count - 1) outer else inner,
    bottomEnd = if (index == count - 1) outer else inner,
  )
}

@Composable
internal fun Profile(
  profile: PcProfile,
  state: LocalModelsUiState,
  onEvent: (LocalModelsEvent) -> Unit,
) {
  BoxWithConstraints(Modifier.fillMaxWidth()) {
    val wide = maxWidth >= 640.dp
    if (wide) {
      Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
      ) {
        HardwareSummaryTile(profile, state, onEvent, Modifier.weight(1f))
        TiersGuideTile(profile.tier, Modifier.weight(1.15f))
      }
    } else {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        HardwareSummaryTile(profile, state, onEvent, Modifier.fillMaxWidth())
        TiersGuideTile(profile.tier, Modifier.fillMaxWidth())
      }
    }
  }
}

@Composable
private fun HardwareSummaryTile(
  profile: PcProfile,
  state: LocalModelsUiState,
  onEvent: (LocalModelsEvent) -> Unit,
  modifier: Modifier = Modifier,
) {
  val parts = buildList {
    profile.ramGb?.let { add(stringResource(Res.string.models_pc_memory, gb(it))) }
      ?: add(stringResource(Res.string.models_pc_unknown))
    if (profile.gpuName != null && profile.vramGb != null) {
      add(stringResource(Res.string.models_pc_gpu, profile.gpuName, gb(profile.vramGb)))
    }
    profile.freeDiskGb?.let { add(stringResource(Res.string.models_pc_disk, gb(it))) }
  }
  val tier = profile.tier
  val colors = MaterialTheme.colorScheme
  val dark = isDarkEnergy
  GlassPanel(shape = MaterialTheme.shapes.large, modifier = modifier) {
    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          Modifier.size(36.dp)
            .clip(MaterialShapes.Cookie9Sided.toShape())
            .background(EnergyHue.Violet.core.copy(alpha = if (dark) 0.22f else 0.14f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            vectorResource(Res.drawable.ic_memory_filled),
            contentDescription = null,
            tint = if (dark) EnergyHue.Violet.darkInk else EnergyHue.Violet.ink,
            modifier = Modifier.size(18.dp),
          )
        }
        Text(
          stringResource(Res.string.models_pc, parts.joinToString(", ")),
          style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
          fontWeight = FontWeight.Medium,
          modifier = Modifier.weight(1f),
        )
      }
      Text(
        stringResource(
          when (tier) {
            ModelTier.FULL -> Res.string.models_tier_full
            ModelTier.SPLIT -> Res.string.models_tier_split
            ModelTier.MEDIUM -> Res.string.models_tier_medium
            ModelTier.SMALL -> Res.string.models_tier_small
            ModelTier.ONLINE -> Res.string.models_tier_online
            ModelTier.UNKNOWN -> Res.string.models_tier_unknown
          }
        ),
        style = MaterialTheme.typography.bodySmall,
        color = colors.onSurfaceVariant,
      )
      val suggested = tier.source?.takeIf { tier != ModelTier.FULL && tier != ModelTier.SPLIT }
      if (suggested != null && state.models.none { sameModel(it.name, suggestedName(suggested)) }) {
        EnergyButton(
          onClick = { onEvent(LocalModelsEvent.RequestAdd(suggested)) },
          enabled = state.ollamaRunning && !state.busy,
          hue = EnergyHue.Violet,
        ) {
          Icon(
            vectorResource(Res.drawable.ic_download_filled),
            contentDescription = null,
            Modifier.size(18.dp),
          )
          Spacer(Modifier.width(8.dp))
          Text(stringResource(Res.string.models_add_suggested))
        }
      }
    }
  }
}

@Composable
private fun TiersGuideTile(activeTier: ModelTier, modifier: Modifier = Modifier) {
  val colors = MaterialTheme.colorScheme
  GlassPanel(shape = MaterialTheme.shapes.large, modifier = modifier) {
    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Text(
        stringResource(Res.string.models_tiers_title),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
      )
      listOf(
          ModelTier.FULL to Res.string.models_tier_row_full,
          ModelTier.SPLIT to Res.string.models_tier_row_split,
          ModelTier.MEDIUM to Res.string.models_tier_row_medium,
          ModelTier.SMALL to Res.string.models_tier_row_small,
          ModelTier.ONLINE to Res.string.models_tier_row_online,
        )
        .forEach { (rowTier, text) ->
          val matched = rowTier == activeTier
          Text(
            stringResource(text),
            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
            fontWeight = if (matched) FontWeight.SemiBold else FontWeight.Normal,
            color = if (matched) colors.primary else colors.onSurfaceVariant,
          )
        }
    }
  }
}

@Composable
internal fun ModelRow(
  model: LocalModel,
  index: Int,
  count: Int,
  inUse: Boolean,
  busy: Boolean,
  onEvent: (LocalModelsEvent) -> Unit,
  onUse: (String) -> Unit,
) {
  val interaction = remember { MutableInteractionSource() }
  val hovered by interaction.collectIsHoveredAsState()
  val colors = MaterialTheme.colorScheme

  GlassPanel(
    shape = segmentedRowShape(index, count),
    hue = if (inUse) EnergyHue.Emerald else null,
    glow = {
      when {
        inUse -> 0.34f
        hovered -> 0.16f
        else -> 0f
      }
    },
    modifier = Modifier.fillMaxWidth().hoverable(interaction),
  ) {
    Column(
      Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            model.name,
            style =
              MaterialTheme.typography.titleSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontFeatureSettings = "tnum",
              ),
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurface,
          )
          Text(
            "${gb(model.sizeBytes / BYTES_PER_GB)} GB",
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant,
          )
        }
        CheckChip(model.check)
      }
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
      ) {
        if (inUse) {
          EnergyBadge(hue = EnergyHue.Emerald) { Text(stringResource(Res.string.models_in_use)) }
        } else {
          EnergyButton(
            onClick = { onUse(model.name) },
            enabled = !busy,
            hue = EnergyHue.Violet,
          ) {
            Text(stringResource(Res.string.models_use))
          }
        }
        EnergySecondaryButton(
          onClick = { onEvent(LocalModelsEvent.Check(model.name)) },
          enabled = !busy,
        ) {
          Text(stringResource(Res.string.models_check))
        }
        if (model.name.startsWith("jobfinder-") && !inUse) {
          EnergySecondaryButton(
            onClick = { onEvent(LocalModelsEvent.RequestRemove(model.name)) },
            enabled = !busy,
            hue = EnergyHue.Coral,
          ) {
            Text(stringResource(Res.string.models_remove))
          }
        }
      }
    }
  }
}

@Composable
internal fun CheckChip(check: ModelCheck?) {
  val (text, hue) =
    when (check?.state) {
      null -> stringResource(Res.string.models_never_checked) to EnergyHue.Cobalt
      ModelCheckState.MATCH -> stringResource(Res.string.models_chip_match) to EnergyHue.Emerald
      ModelCheckState.PARTIAL ->
        stringResource(Res.string.models_chip_partial, check.percent) to EnergyHue.Gold
      ModelCheckState.FAILED -> stringResource(Res.string.models_chip_failed) to EnergyHue.Coral
      ModelCheckState.NO_SAMPLES ->
        stringResource(Res.string.models_chip_no_samples) to EnergyHue.Cobalt
    }
  EnergyBadge(hue = hue, filled = check != null && check.state != ModelCheckState.NO_SAMPLES) {
    Text(text)
  }
}

@Composable
internal fun Progress(state: LocalModelsUiState, onEvent: (LocalModelsEvent) -> Unit) {
  val progress = state.progress
  if (progress is ModelProgress.Failed) {
    Text(
      stringResource(failureText(progress.failure)),
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.error,
    )
    return
  }
  if (!state.busy || progress == null) return
  val (text, fraction) =
    when (progress) {
      is ModelProgress.Downloading -> {
        val total = progress.total
        if (total != null && total > 0) {
          val share = progress.done.toFloat() / total
          stringResource(Res.string.models_downloading, "${(share * PERCENT).roundToInt()}%") to
            share
        } else {
          stringResource(Res.string.models_downloading_unknown) to null
        }
      }
      ModelProgress.Registering -> stringResource(Res.string.models_registering) to null
      is ModelProgress.Checking ->
        stringResource(Res.string.models_checking, progress.done, progress.total) to
          (if (progress.total > 0) progress.done.toFloat() / progress.total else null)
      else -> "" to null
    }
  Text(text, style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"))
  if (fraction != null) {
    WavyProgress(fraction)
  } else {
    WavyProgress()
  }
  EnergySecondaryButton(onClick = { onEvent(LocalModelsEvent.Cancel) }) {
    Text(stringResource(Res.string.models_cancel))
  }
}
