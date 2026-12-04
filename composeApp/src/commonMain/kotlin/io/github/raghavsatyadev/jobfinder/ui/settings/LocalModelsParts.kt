@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.jobfinder.ui.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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
import io.github.raghavsatyadev.jobfinder.ui.components.StatusPill
import io.github.raghavsatyadev.jobfinder.ui.components.StatusTone
import io.github.raghavsatyadev.jobfinder.ui.components.WavyProgress
import io.github.raghavsatyadev.jobfinder.ui.platform.LocalModel
import io.github.raghavsatyadev.jobfinder.ui.platform.ModelProgress
import io.github.raghavsatyadev.jobfinder.ui.platform.ModelTier
import io.github.raghavsatyadev.jobfinder.ui.platform.PcProfile
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

internal fun segmentedRowShape(index: Int, count: Int): Shape {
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
  Surface(
    color = colors.surfaceContainerLow,
    shape = MaterialTheme.shapes.large,
    modifier = modifier,
  ) {
    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          shape = MaterialShapes.Cookie9Sided.toShape(),
          color = colors.primaryContainer,
          contentColor = colors.onPrimaryContainer,
          modifier = Modifier.size(36.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              vectorResource(Res.drawable.ic_memory_filled),
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
          }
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
        Button(
          onClick = { onEvent(LocalModelsEvent.RequestAdd(suggested)) },
          enabled = state.ollamaRunning && !state.busy,
          shapes = ButtonDefaults.shapes(),
        ) {
          Icon(
            vectorResource(Res.drawable.ic_download_filled),
            contentDescription = null,
            Modifier.size(ButtonDefaults.IconSize),
          )
          Spacer(Modifier.size(ButtonDefaults.IconSpacing))
          Text(stringResource(Res.string.models_add_suggested))
        }
      }
    }
  }
}

@Composable
private fun TiersGuideTile(activeTier: ModelTier, modifier: Modifier = Modifier) {
  val colors = MaterialTheme.colorScheme
  Surface(
    color = colors.surfaceContainerHigh,
    shape = MaterialTheme.shapes.large,
    modifier = modifier,
  ) {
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
  val container by
    animateColorAsState(
      targetValue =
        when {
          inUse && hovered -> colors.secondaryContainer
          inUse -> colors.secondaryContainer.copy(alpha = 0.72f)
          hovered -> colors.surfaceContainerHigh
          else -> colors.surfaceContainerLow
        },
      animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
      label = "model row container",
    )
  val compactPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
  val subtleTonal =
    ButtonDefaults.filledTonalButtonColors(
      containerColor = colors.surfaceContainerHighest,
      contentColor = colors.onSurface,
    )

  Surface(
    shape = segmentedRowShape(index, count),
    color = container,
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
            color = if (inUse) colors.onSecondaryContainer else colors.onSurface,
          )
          Text(
            "${gb(model.sizeBytes / BYTES_PER_GB)} GB",
            style = MaterialTheme.typography.labelMedium,
            color =
              if (inUse) colors.onSecondaryContainer.copy(alpha = 0.78f)
              else colors.onSurfaceVariant,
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
          StatusPill(stringResource(Res.string.models_in_use), StatusTone.Positive)
        } else {
          FilledTonalButton(
            onClick = { onUse(model.name) },
            enabled = !busy,
            shapes = ButtonDefaults.shapes(),
            contentPadding = compactPadding,
            modifier = Modifier.heightIn(min = 34.dp),
          ) {
            Text(stringResource(Res.string.models_use))
          }
        }
        FilledTonalButton(
          onClick = { onEvent(LocalModelsEvent.Check(model.name)) },
          enabled = !busy,
          shapes = ButtonDefaults.shapes(),
          colors = subtleTonal,
          contentPadding = compactPadding,
          modifier = Modifier.heightIn(min = 34.dp),
        ) {
          Text(stringResource(Res.string.models_check))
        }
        if (model.name.startsWith("jobfinder-") && !inUse) {
          FilledTonalButton(
            onClick = { onEvent(LocalModelsEvent.RequestRemove(model.name)) },
            enabled = !busy,
            shapes = ButtonDefaults.shapes(),
            colors = subtleTonal,
            contentPadding = compactPadding,
            modifier = Modifier.heightIn(min = 34.dp),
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
  val (text, tone) =
    when (check?.state) {
      null -> stringResource(Res.string.models_never_checked) to StatusTone.Muted
      ModelCheckState.MATCH -> stringResource(Res.string.models_chip_match) to StatusTone.Positive
      ModelCheckState.PARTIAL ->
        stringResource(Res.string.models_chip_partial, check.percent) to StatusTone.Neutral
      ModelCheckState.FAILED -> stringResource(Res.string.models_chip_failed) to StatusTone.Negative
      ModelCheckState.NO_SAMPLES ->
        stringResource(Res.string.models_chip_no_samples) to StatusTone.Muted
    }
  StatusPill(text, tone)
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
  FilledTonalButton(
    onClick = { onEvent(LocalModelsEvent.Cancel) },
    shapes = ButtonDefaults.shapes(),
  ) {
    Text(stringResource(Res.string.models_cancel))
  }
}
