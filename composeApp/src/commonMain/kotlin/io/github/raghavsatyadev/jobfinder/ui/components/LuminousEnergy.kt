package io.github.raghavsatyadev.jobfinder.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.energy.AuroraShape
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.appkit.energy.GlassPanel
import io.github.raghavsatyadev.appkit.energy.aurora
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import io.github.raghavsatyadev.jobfinder.ui.theme.animationsEnabled

/**
 * Translucent "1 + 1 = 3" hue-shifted backdrop derived from the Borealis Cobalt/Emerald palette.
 */
@Composable
fun Modifier.luminousLayeredBackdrop(
  primaryColor: Color = EnergyHue.Cobalt.core,
  accentColor: Color = EnergyHue.Emerald.core,
  baseColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
): Modifier {
  val midHue = lerp(primaryColor, accentColor, 0.42f)
  return this.background(baseColor).drawBehind {
    drawRect(
      brush =
        Brush.radialGradient(
          colors = listOf(primaryColor.copy(alpha = 0.16f), Color.Transparent),
          center = Offset(size.width * 0.12f, size.height * 0.15f),
          radius = size.maxDimension * 0.85f,
        )
    )
    drawRect(
      brush =
        Brush.radialGradient(
          colors = listOf(accentColor.copy(alpha = 0.14f), Color.Transparent),
          center = Offset(size.width * 0.88f, size.height * 0.85f),
          radius = size.maxDimension * 0.80f,
        )
    )
    drawRect(
      brush =
        Brush.linearGradient(
          colors = listOf(Color.Transparent, midHue.copy(alpha = 0.09f), Color.Transparent),
          start = Offset(0f, size.height),
          end = Offset(size.width, 0f),
        )
    )
  }
}

/**
 * Target-anchored calm luminous sweep for active AI work (ATS scoring, Interview Prep, Resume
 * Improve), backed by [WavyProgress] in Violet.
 */
@Composable
fun LuminousReasoningStrip(modifier: Modifier = Modifier) {
  WavyProgress(progress = null, modifier = modifier, hue = EnergyHue.Violet)
}

/**
 * Ambient QR/camera target lock-on glass surface: Borealis aurora halo + gently breathing Cobalt →
 * Emerald reticle brackets when [animationsEnabled] is true.
 */
@Composable
fun LuminousLockOnSurface(
  onClick: () -> Unit,
  enabled: Boolean = true,
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  val animate = animationsEnabled() && !LocalInspectionMode.current && enabled
  val pulse =
    if (animate) {
      val transition = rememberInfiniteTransition(label = "qrLockOn")
      val value by
        transition.animateFloat(
          initialValue = 0f,
          targetValue = 1f,
          animationSpec =
            infiniteRepeatable(
              animation = tween(durationMillis = 2200, easing = LinearEasing),
              repeatMode = RepeatMode.Reverse,
            ),
          label = "reticlePulse",
        )
      value
    } else {
      0.3f
    }
  val auroraTime = remember { mutableFloatStateOf(0f) }

  GlassPanel(
    onClick = if (enabled) onClick else null,
    shape = MaterialTheme.shapes.large,
    hue = EnergyHue.Cobalt,
    glow = { if (enabled) 0.45f else 0.12f },
    modifier =
      modifier
        .fillMaxWidth()
        .aurora(hue = { EnergyHue.Cobalt }, shape = AuroraShape.ARC, time = auroraTime),
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .drawBehind {
            val inset = (10.dp + (4.dp * pulse)).toPx()
            val arm = 14.dp.toPx()
            val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            val reticleColor =
              lerp(EnergyHue.Cobalt.mid, EnergyHue.Emerald.mid, pulse * 0.55f).copy(alpha = 0.72f)
            val left = inset
            val top = inset
            val right = size.width - inset
            val bottom = size.height - inset
            drawLine(
              reticleColor,
              Offset(left, top + arm),
              Offset(left, top),
              stroke.width,
              stroke.cap,
            )
            drawLine(
              reticleColor,
              Offset(left, top),
              Offset(left + arm, top),
              stroke.width,
              stroke.cap,
            )
            drawLine(
              reticleColor,
              Offset(right - arm, top),
              Offset(right, top),
              stroke.width,
              stroke.cap,
            )
            drawLine(
              reticleColor,
              Offset(right, top),
              Offset(right, top + arm),
              stroke.width,
              stroke.cap,
            )
            drawLine(
              reticleColor,
              Offset(left, bottom - arm),
              Offset(left, bottom),
              stroke.width,
              stroke.cap,
            )
            drawLine(
              reticleColor,
              Offset(left, bottom),
              Offset(left + arm, bottom),
              stroke.width,
              stroke.cap,
            )
            drawLine(
              reticleColor,
              Offset(right - arm, bottom),
              Offset(right, bottom),
              stroke.width,
              stroke.cap,
            )
            drawLine(
              reticleColor,
              Offset(right, bottom),
              Offset(right, bottom - arm),
              stroke.width,
              stroke.cap,
            )
            drawRoundRect(
              color = reticleColor.copy(alpha = 0.18f),
              topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
              size = Size(size.width - 2.dp.toPx(), size.height - 2.dp.toPx()),
              cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
              style = Stroke(width = 1.dp.toPx()),
            )
          }
          .padding(horizontal = 20.dp, vertical = 18.dp),
      content = content,
    )
  }
}

@Preview(name = "Luminous Light", widthDp = 380, showBackground = true)
@Composable
private fun LuminousLightPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      LuminousReasoningStrip()
      LuminousLockOnSurface(onClick = {}) {
        Text("Scan the pairing code", style = MaterialTheme.typography.titleMedium)
      }
    }
  }
}

@Preview(
  name = "Luminous Dark",
  widthDp = 380,
  showBackground = true,
  uiMode = AndroidUiModes.UI_MODE_NIGHT_YES or AndroidUiModes.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun LuminousDarkPreview() {
  PreviewHost(darkTheme = true, fillMaxSize = false) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      LuminousReasoningStrip()
      LuminousLockOnSurface(onClick = {}) {
        Text("Scan the pairing code", style = MaterialTheme.typography.titleMedium)
      }
    }
  }
}
