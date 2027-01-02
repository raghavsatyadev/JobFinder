package io.github.raghavsatyadev.jobfinder.ui.sample

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.energy.EnergyGhostButton
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.appkit.energy.EnergySecondaryButton
import io.github.raghavsatyadev.appkit.energy.GlassPanel
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.sample_banner_exit
import io.github.raghavsatyadev.jobfinder.resources.sample_banner_title
import io.github.raghavsatyadev.jobfinder.resources.sample_entry_button
import io.github.raghavsatyadev.jobfinder.resources.sample_entry_text
import io.github.raghavsatyadev.jobfinder.resources.sample_entry_title
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import org.jetbrains.compose.resources.stringResource

/**
 * Lets someone without a computer (a store reviewer, a curious user) look around the phone app on
 * sample jobs. Bound on Android only. Switching restarts the app, so no real data mixes in.
 */
interface SampleMode {
  /** True while the app shows sample jobs instead of a paired computer's. */
  val active: Boolean

  /** Restarts the app on sample jobs. */
  fun start()

  /** Restarts the app on the pairing screen. */
  fun exit()
}

/** The way into sample mode, at the bottom of the pairing screen. */
@Composable
fun SampleModeEntry(mode: SampleMode, modifier: Modifier = Modifier) {
  SampleModeEntry(onStart = mode::start, modifier = modifier)
}

/** Stateless sample mode entry card, for [SampleModeEntry] and previews. */
@Composable
fun SampleModeEntry(onStart: () -> Unit, modifier: Modifier = Modifier) {
  GlassPanel(modifier = modifier.fillMaxWidth()) {
    Column(
      Modifier.fillMaxWidth().padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
        stringResource(Res.string.sample_entry_title),
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.semantics { heading() },
      )
      Text(
        stringResource(Res.string.sample_entry_text),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      EnergySecondaryButton(onClick = onStart, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(Res.string.sample_entry_button))
      }
    }
  }
}

@Preview(name = "Entry Light", widthDp = 412, showBackground = true)
@Composable
private fun SampleModeEntryLightPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    Box(Modifier.padding(16.dp)) { SampleModeEntry(onStart = {}) }
  }
}

/** Always on top in sample mode, so nobody takes the sample jobs for real ones. */
@Composable
fun SampleModeBanner(mode: SampleMode, modifier: Modifier = Modifier) {
  SampleModeBanner(onExit = mode::exit, modifier = modifier)
}

/** Stateless sample mode banner, for [SampleModeBanner] and previews. */
@Composable
fun SampleModeBanner(onExit: () -> Unit, modifier: Modifier = Modifier) {
  GlassPanel(
    shape = RoundedCornerShape(0.dp),
    hue = EnergyHue.Violet,
    glow = { 0.35f },
    modifier = modifier.fillMaxWidth(),
  ) {
    Layout(
      content = {
        Text(
          stringResource(Res.string.sample_banner_title),
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        EnergyGhostButton(onClick = onExit, hue = EnergyHue.Violet) {
          Text(stringResource(Res.string.sample_banner_exit))
        }
      },
      modifier =
        Modifier.windowInsetsPadding(
            WindowInsets.statusBars.union(
              WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)
            )
          )
          .padding(start = 16.dp, end = 4.dp),
    ) { measurables, constraints ->
      val gapPx = 8.dp.roundToPx()
      val stackedTopPx = 8.dp.roundToPx()
      val stackedEndPx = 12.dp.roundToPx()
      val loose = constraints.copy(minWidth = 0, minHeight = 0)
      val action = measurables[1].measure(loose)
      val singleLineTitleWidth = measurables[0].maxIntrinsicWidth(Int.MAX_VALUE)
      if (singleLineTitleWidth + gapPx + action.width <= constraints.maxWidth) {
        val title =
          measurables[0].measure(
            loose.copy(maxWidth = (constraints.maxWidth - action.width - gapPx).coerceAtLeast(0))
          )
        val height = maxOf(title.height, action.height)
        layout(constraints.maxWidth, height) {
          title.placeRelative(0, (height - title.height) / 2)
          action.placeRelative(
            (constraints.maxWidth - action.width).coerceAtLeast(0),
            (height - action.height) / 2,
          )
        }
      } else {
        val title =
          measurables[0].measure(
            loose.copy(maxWidth = (constraints.maxWidth - stackedEndPx).coerceAtLeast(0))
          )
        val height = stackedTopPx + title.height + action.height
        layout(constraints.maxWidth, height) {
          title.placeRelative(0, stackedTopPx)
          action.placeRelative(
            (constraints.maxWidth - action.width).coerceAtLeast(0),
            stackedTopPx + title.height,
          )
        }
      }
    }
  }
}

@Preview(name = "Banner Light", widthDp = 412, showBackground = true)
@Composable
private fun SampleModeBannerLightPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) { SampleModeBanner(onExit = {}) }
}

@Preview(
  name = "Banner Dark",
  widthDp = 412,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun SampleModeBannerDarkPreview() {
  PreviewHost(darkTheme = true, fillMaxSize = false) { SampleModeBanner(onExit = {}) }
}
