@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.jobfinder.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.fast_gpu_action_apply
import io.github.raghavsatyadev.jobfinder.resources.fast_gpu_action_start
import io.github.raghavsatyadev.jobfinder.resources.fast_gpu_action_stop
import io.github.raghavsatyadev.jobfinder.resources.fast_gpu_badge_ready
import io.github.raghavsatyadev.jobfinder.resources.fast_gpu_badge_recommended
import io.github.raghavsatyadev.jobfinder.resources.fast_gpu_badge_running
import io.github.raghavsatyadev.jobfinder.resources.fast_gpu_mode_accuracy
import io.github.raghavsatyadev.jobfinder.resources.fast_gpu_mode_accuracy_desc
import io.github.raghavsatyadev.jobfinder.resources.fast_gpu_mode_balanced
import io.github.raghavsatyadev.jobfinder.resources.fast_gpu_mode_balanced_desc
import io.github.raghavsatyadev.jobfinder.resources.fast_gpu_mode_boost
import io.github.raghavsatyadev.jobfinder.resources.fast_gpu_mode_boost_desc
import io.github.raghavsatyadev.jobfinder.resources.fast_gpu_mode_standard
import io.github.raghavsatyadev.jobfinder.resources.fast_gpu_mode_standard_desc
import io.github.raghavsatyadev.jobfinder.resources.fast_gpu_progress_engine
import io.github.raghavsatyadev.jobfinder.resources.fast_gpu_progress_model
import io.github.raghavsatyadev.jobfinder.resources.fast_gpu_progress_starting
import io.github.raghavsatyadev.jobfinder.resources.fast_gpu_ready_notice
import io.github.raghavsatyadev.jobfinder.resources.fast_gpu_standard_notice
import io.github.raghavsatyadev.jobfinder.resources.fast_gpu_subtitle
import io.github.raghavsatyadev.jobfinder.resources.fast_gpu_subtitle_generic
import io.github.raghavsatyadev.jobfinder.resources.fast_gpu_title
import io.github.raghavsatyadev.jobfinder.resources.models_cancel
import io.github.raghavsatyadev.jobfinder.ui.components.WavyProgress
import io.github.raghavsatyadev.jobfinder.ui.platform.FastGpuMode
import io.github.raghavsatyadev.jobfinder.ui.platform.FastGpuProgress
import io.github.raghavsatyadev.jobfinder.ui.platform.FastGpuStatus
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/**
 * Plain-language card inside Settings -> AI model letting users with a strong graphics card switch
 * between Standard (Ollama) and the managed fast GPU engine with zero terminal setup.
 */
@Composable
fun FastGpuSection(
  state: FastGpuUiState,
  onEvent: (FastGpuEvent) -> Unit,
  modifier: Modifier = Modifier,
) {
  if (state.loading || !state.status.supported) return
  val status = state.status
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    shape = MaterialTheme.shapes.large,
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          stringResource(Res.string.fast_gpu_title),
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
        )
        if (status.running && status.activeMode != FastGpuMode.STANDARD) {
          Badge(
            stringResource(Res.string.fast_gpu_badge_running),
            container = MaterialTheme.colorScheme.primaryContainer,
            content = MaterialTheme.colorScheme.onPrimaryContainer,
          )
        }
      }
      Text(
        status.gpuSummary?.let { stringResource(Res.string.fast_gpu_subtitle, it) }
          ?: stringResource(Res.string.fast_gpu_subtitle_generic),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        FastGpuMode.entries.forEach { mode ->
          val enabled = !state.busy && (mode != FastGpuMode.BOOST_CURRENT || status.hasOllamaQwen4)
          FastGpuModeRow(
            mode = mode,
            selected = state.selected == mode,
            enabled = enabled,
            readyOnPc = mode != FastGpuMode.STANDARD && mode in status.readyModes,
            recommended = mode == FastGpuMode.BALANCED,
            onClick = { onEvent(FastGpuEvent.Select(mode)) },
          )
        }
      }
      FastGpuProgressArea(state, onEvent)
      state.error?.let { err ->
        Text(
          err,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.error,
        )
      }
      if (state.progress is FastGpuProgress.Ready) {
        val msg =
          if (state.progress.mode == FastGpuMode.STANDARD) {
            stringResource(Res.string.fast_gpu_standard_notice)
          } else {
            stringResource(Res.string.fast_gpu_ready_notice)
          }
        Text(
          msg,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.primary,
        )
      }
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        val actionLabel =
          if (
            state.selected == status.activeMode &&
              state.selected != FastGpuMode.STANDARD &&
              !status.running
          ) {
            Res.string.fast_gpu_action_start
          } else {
            Res.string.fast_gpu_action_apply
          }
        Button(
          onClick = { onEvent(FastGpuEvent.Apply) },
          enabled = !state.busy && state.needsAction,
          shapes = ButtonDefaults.shapes(),
        ) {
          Text(stringResource(actionLabel))
        }
        if (status.running && status.activeMode != FastGpuMode.STANDARD) {
          OutlinedButton(
            onClick = { onEvent(FastGpuEvent.Stop) },
            enabled = !state.busy,
            shapes = ButtonDefaults.shapes(),
          ) {
            Text(stringResource(Res.string.fast_gpu_action_stop))
          }
        }
      }
    }
  }
}

@Composable
private fun FastGpuModeRow(
  mode: FastGpuMode,
  selected: Boolean,
  enabled: Boolean,
  readyOnPc: Boolean,
  recommended: Boolean,
  onClick: () -> Unit,
) {
  Surface(
    color =
      if (selected) MaterialTheme.colorScheme.secondaryContainer
      else MaterialTheme.colorScheme.surfaceContainer,
    shape = MaterialTheme.shapes.medium,
    modifier =
      Modifier.fillMaxWidth()
        .selectable(
          selected = selected,
          enabled = enabled,
          role = Role.RadioButton,
          onClick = onClick,
        ),
  ) {
    Row(
      Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.Top,
    ) {
      RadioButton(selected = selected, onClick = null, enabled = enabled)
      Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            stringResource(modeTitle(mode)),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
          )
          if (recommended) {
            Badge(
              stringResource(Res.string.fast_gpu_badge_recommended),
              container = MaterialTheme.colorScheme.tertiaryContainer,
              content = MaterialTheme.colorScheme.onTertiaryContainer,
            )
          }
          if (readyOnPc) {
            Badge(
              stringResource(Res.string.fast_gpu_badge_ready),
              container = MaterialTheme.colorScheme.surfaceContainerHighest,
              content = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        Text(
          stringResource(modeDesc(mode)),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun FastGpuProgressArea(state: FastGpuUiState, onEvent: (FastGpuEvent) -> Unit) {
  val p = state.progress ?: return
  if (!state.busy) return
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    when (p) {
      FastGpuProgress.DownloadingEngine -> {
        Text(
          stringResource(Res.string.fast_gpu_progress_engine),
          style = MaterialTheme.typography.bodySmall,
        )
        WavyProgress()
      }
      is FastGpuProgress.DownloadingModel -> {
        val label = formatDownload(p.doneBytes, p.totalBytes)
        Text(
          stringResource(Res.string.fast_gpu_progress_model, label),
          style = MaterialTheme.typography.bodySmall,
        )
        val total = p.totalBytes
        if (total != null && total > 0) {
          LinearProgressIndicator(
            progress = { (p.doneBytes.toFloat() / total.toFloat()).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth(),
          )
        } else {
          WavyProgress()
        }
      }
      FastGpuProgress.Starting -> {
        Text(
          stringResource(Res.string.fast_gpu_progress_starting),
          style = MaterialTheme.typography.bodySmall,
        )
        WavyProgress()
      }
      is FastGpuProgress.Ready,
      is FastGpuProgress.Failed -> Unit
    }
    OutlinedButton(onClick = { onEvent(FastGpuEvent.Cancel) }, shapes = ButtonDefaults.shapes()) {
      Text(stringResource(Res.string.models_cancel))
    }
  }
}

@Composable
private fun Badge(
  text: String,
  container: androidx.compose.ui.graphics.Color,
  content: androidx.compose.ui.graphics.Color,
) {
  Surface(color = container, contentColor = content, shape = MaterialTheme.shapes.small) {
    Text(
      text,
      style = MaterialTheme.typography.labelSmall,
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
    )
  }
}

private fun modeTitle(mode: FastGpuMode): StringResource =
  when (mode) {
    FastGpuMode.STANDARD -> Res.string.fast_gpu_mode_standard
    FastGpuMode.BALANCED -> Res.string.fast_gpu_mode_balanced
    FastGpuMode.BOOST_CURRENT -> Res.string.fast_gpu_mode_boost
    FastGpuMode.MAX_ACCURACY -> Res.string.fast_gpu_mode_accuracy
  }

private fun modeDesc(mode: FastGpuMode): StringResource =
  when (mode) {
    FastGpuMode.STANDARD -> Res.string.fast_gpu_mode_standard_desc
    FastGpuMode.BALANCED -> Res.string.fast_gpu_mode_balanced_desc
    FastGpuMode.BOOST_CURRENT -> Res.string.fast_gpu_mode_boost_desc
    FastGpuMode.MAX_ACCURACY -> Res.string.fast_gpu_mode_accuracy_desc
  }

private fun formatDownload(done: Long, total: Long?): String {
  val doneGb = (done / 107_374_182.4).roundToInt() / 10.0
  val totalGb = total?.let { (it / 107_374_182.4).roundToInt() / 10.0 }
  return if (totalGb != null && totalGb > 0.0) "$doneGb / $totalGb GB" else "$doneGb GB"
}

@Preview(name = "Fast GPU — Light", showBackground = true, widthDp = 720)
@Composable
private fun FastGpuLightPreview() {
  PreviewHost(darkTheme = false) {
    FastGpuSection(
      FastGpuUiState(
        loading = false,
        status =
          FastGpuStatus(
            supported = true,
            activeMode = FastGpuMode.BALANCED,
            running = true,
            readyModes =
              setOf(FastGpuMode.STANDARD, FastGpuMode.BALANCED, FastGpuMode.BOOST_CURRENT),
            hasOllamaQwen4 = true,
            gpuSummary = "NVIDIA GeForce RTX 5080 (16 GB)",
          ),
        selected = FastGpuMode.BALANCED,
      ),
      onEvent = {},
      modifier = Modifier.padding(16.dp),
    )
  }
}

@Preview(
  name = "Fast GPU — Dark Downloading",
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES,
  showBackground = true,
  widthDp = 720,
)
@Composable
private fun FastGpuDarkPreview() {
  PreviewHost(darkTheme = true) {
    FastGpuSection(
      FastGpuUiState(
        loading = false,
        status =
          FastGpuStatus(
            supported = true,
            activeMode = FastGpuMode.STANDARD,
            running = false,
            readyModes = setOf(FastGpuMode.STANDARD, FastGpuMode.BOOST_CURRENT),
            hasOllamaQwen4 = true,
            gpuSummary = "NVIDIA GeForce RTX 5080 (16 GB)",
          ),
        selected = FastGpuMode.BALANCED,
        progress = FastGpuProgress.DownloadingModel(14_500_000_000L, 37_300_000_000L),
      ),
      onEvent = {},
      modifier = Modifier.padding(16.dp),
    )
  }
}
