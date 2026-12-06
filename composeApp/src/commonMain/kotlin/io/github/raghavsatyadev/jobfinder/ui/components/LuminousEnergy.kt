package io.github.raghavsatyadev.jobfinder.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import io.github.raghavsatyadev.jobfinder.ui.theme.animationsEnabled

/**
 * Translucent "1 + 1 = 3" hue-shifted backdrop derived from the theme's indigo primary and warm
 * ochre tertiary roles (no hardcoded colors). Overlapping radial washes create a subtle warm
 * intermediate glow without chalky linear ramps.
 */
@Composable
fun Modifier.luminousLayeredBackdrop(
  primaryColor: Color = MaterialTheme.colorScheme.primary,
  accentColor: Color = MaterialTheme.colorScheme.tertiary,
  baseColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
): Modifier {
  val midHue = lerp(primaryColor, accentColor, 0.42f)
  return this.background(baseColor).drawBehind {
    drawRect(
      brush =
        Brush.radialGradient(
          colors = listOf(primaryColor.copy(alpha = 0.14f), Color.Transparent),
          center = Offset(size.width * 0.12f, size.height * 0.15f),
          radius = size.maxDimension * 0.85f,
        )
    )
    drawRect(
      brush =
        Brush.radialGradient(
          colors = listOf(accentColor.copy(alpha = 0.13f), Color.Transparent),
          center = Offset(size.width * 0.88f, size.height * 0.85f),
          radius = size.maxDimension * 0.80f,
        )
    )
    drawRect(
      brush =
        Brush.linearGradient(
          colors = listOf(Color.Transparent, midHue.copy(alpha = 0.08f), Color.Transparent),
          start = Offset(0f, size.height),
          end = Offset(size.width, 0f),
        )
    )
  }
}

/**
 * Target-anchored calm luminous sweep for active AI work (ATS scoring, Interview Prep, Resume
 * Improve). Strictly gated by [animationsEnabled]: falls back to a calm static tinted bar when
 * reduced motion is enabled.
 */
@Composable
fun LuminousReasoningStrip(modifier: Modifier = Modifier) {
  val animate = animationsEnabled() && !LocalInspectionMode.current
  val primary = MaterialTheme.colorScheme.primary
  val tertiary = MaterialTheme.colorScheme.tertiary
  val track = MaterialTheme.colorScheme.surfaceContainerHighest
  val mid = lerp(primary, tertiary, 0.45f)

  val phase =
    if (animate) {
      val transition = rememberInfiniteTransition(label = "luminousReasoning")
      val value by
        transition.animateFloat(
          initialValue = -0.35f,
          targetValue = 1.35f,
          animationSpec =
            infiniteRepeatable(
              animation = tween(durationMillis = 1900, easing = LinearEasing),
              repeatMode = RepeatMode.Restart,
            ),
          label = "luminousSweep",
        )
      value
    } else {
      0.5f
    }

  Canvas(modifier = modifier.fillMaxWidth().height(6.dp).clip(CircleShape)) {
    drawRoundRect(color = track, cornerRadius = CornerRadius(size.height / 2, size.height / 2))
    if (animate) {
      val band = size.width * 0.45f
      val center = size.width * phase
      drawRect(
        brush =
          Brush.horizontalGradient(
            colors =
              listOf(
                Color.Transparent,
                primary.copy(alpha = 0.85f),
                mid,
                tertiary.copy(alpha = 0.85f),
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
            colors = listOf(primary.copy(alpha = 0.7f), mid, tertiary.copy(alpha = 0.7f))
          )
      )
    }
  }
}

/**
 * Ambient QR/camera target lock-on frame: corner reticle brackets derived from the domain seed that
 * gently breathe toward the center when [animationsEnabled] is true.
 */
@Composable
fun LuminousLockOnSurface(
  onClick: () -> Unit,
  enabled: Boolean = true,
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  val animate = animationsEnabled() && !LocalInspectionMode.current && enabled
  val primary = MaterialTheme.colorScheme.primary
  val tertiary = MaterialTheme.colorScheme.tertiary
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

  Surface(
    onClick = onClick,
    enabled = enabled,
    shape = MaterialTheme.shapes.large,
    color = Color.Transparent,
    modifier = modifier.fillMaxWidth(),
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .clip(MaterialTheme.shapes.large)
          .luminousLayeredBackdrop()
          .drawBehind {
            val inset = (10.dp + (4.dp * pulse)).toPx()
            val arm = 14.dp.toPx()
            val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            val reticleColor = lerp(primary, tertiary, pulse * 0.45f).copy(alpha = 0.65f)
            val left = inset
            val top = inset
            val right = size.width - inset
            val bottom = size.height - inset
            // Top-left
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
            // Top-right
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
            // Bottom-left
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
            // Bottom-right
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
            // Subtle border
            drawRoundRect(
              color = reticleColor.copy(alpha = 0.22f),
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
