package io.github.raghavsatyadev.jobfinder.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.energy.EnergyBar
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.appkit.energy.LocalAppEnergyHue
import io.github.raghavsatyadev.jobfinder.ui.theme.animationsEnabled

/**
 * Borealis progress bar: hue-shifted [EnergyBar] for determinate progress, or a calm luminous sweep
 * across the track when [progress] is `null`.
 */
@Composable
fun WavyProgress(
  progress: Float? = null,
  modifier: Modifier = Modifier,
  hue: EnergyHue = LocalAppEnergyHue.current,
) {
  if (progress != null) {
    EnergyBar(
      progress = { progress },
      hue = hue,
      modifier = modifier.fillMaxWidth(),
      thickness = 6.dp,
    )
    return
  }
  val animate = animationsEnabled() && !LocalInspectionMode.current
  val track = MaterialTheme.colorScheme.surfaceContainerHighest
  val phase =
    if (animate) {
      val transition = rememberInfiniteTransition(label = "energyIndeterminate")
      val value by
        transition.animateFloat(
          initialValue = -0.35f,
          targetValue = 1.35f,
          animationSpec =
            infiniteRepeatable(
              animation = tween(durationMillis = 1600, easing = LinearEasing),
              repeatMode = RepeatMode.Restart,
            ),
          label = "energySweep",
        )
      value
    } else {
      0.5f
    }
  Canvas(modifier = modifier.fillMaxWidth().height(6.dp).clip(CircleShape)) {
    drawRoundRect(color = track, cornerRadius = CornerRadius(size.height / 2, size.height / 2))
    if (animate) {
      val band = size.width * 0.42f
      val center = size.width * phase
      drawRect(
        brush =
          Brush.horizontalGradient(
            colors =
              listOf(
                Color.Transparent,
                hue.core.copy(alpha = 0.85f),
                hue.mid,
                hue.high.copy(alpha = 0.85f),
                Color.Transparent,
              ),
            startX = center - band,
            endX = center + band,
          )
      )
    } else {
      drawRect(
        brush =
          Brush.horizontalGradient(
            colors = listOf(hue.core.copy(alpha = 0.7f), hue.mid, hue.high.copy(alpha = 0.7f))
          )
      )
    }
  }
}
