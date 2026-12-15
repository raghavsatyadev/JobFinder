package io.github.raghavsatyadev.jobfinder.ui.onboarding

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.motion.animationsEnabled
import io.github.raghavsatyadev.jobfinder.ui.theme.PreviewHost
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
private fun rememberPhase(durationMillis: Int, label: String, reverse: Boolean = false): Float {
  if (!animationsEnabled()) return 0.42f
  val transition = rememberInfiniteTransition(label = label)
  val phase by
    transition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = durationMillis, easing = LinearEasing),
          repeatMode = if (reverse) RepeatMode.Reverse else RepeatMode.Restart,
        ),
      label = "${label}_value",
    )
  return phase
}

/**
 * Custom animated Canvas graphic depicting a Resume document being scanned into a live Job Match
 * Radar with pulsing score rings and matched job blips.
 */
@Composable
fun ResumeMatchRadarGraphic(
  modifier: Modifier = Modifier,
  primary: Color = MaterialTheme.colorScheme.primary,
  secondary: Color = MaterialTheme.colorScheme.secondary,
  tertiary: Color = MaterialTheme.colorScheme.tertiary,
  surface: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
) {
  val sweep = rememberPhase(durationMillis = 3400, label = "resumeRadarSweep")
  val scan = rememberPhase(durationMillis = 2200, label = "resumeScanLine", reverse = true)

  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val cy = h * 0.50f
    val stroke = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)

    // Left: Resume card
    val docW = w * 0.27f
    val docH = h * 0.58f
    val docLeft = w * 0.11f
    val docTop = cy - docH / 2f
    drawRoundRect(
      color = surface.copy(alpha = 0.92f),
      topLeft = Offset(docLeft, docTop),
      size = Size(docW, docH),
      cornerRadius = CornerRadius(14.dp.toPx()),
    )
    drawRoundRect(
      color = primary.copy(alpha = 0.72f),
      topLeft = Offset(docLeft, docTop),
      size = Size(docW, docH),
      cornerRadius = CornerRadius(14.dp.toPx()),
      style = stroke,
    )

    // Resume header badge + skill lines
    val padX = docW * 0.14f
    val lineW = docW - padX * 2f
    drawCircle(
      color = primary.copy(alpha = 0.25f),
      radius = min(docW, docH) * 0.11f,
      center = Offset(docLeft + padX + min(docW, docH) * 0.11f, docTop + docH * 0.20f),
    )
    val lineFractions = floatArrayOf(0.55f, 0.92f, 0.78f, 0.86f, 0.62f)
    lineFractions.forEachIndexed { idx, frac ->
      val y = docTop + docH * (0.38f + idx * 0.11f)
      drawLine(
        color = if (idx == 0) primary else secondary.copy(alpha = 0.50f),
        start = Offset(docLeft + padX, y),
        end = Offset(docLeft + padX + lineW * frac, y),
        strokeWidth = 3.dp.toPx(),
        cap = StrokeCap.Round,
      )
    }

    // Animated scanner highlight bar sweeping vertically over the resume
    val scanY = docTop + docH * (0.14f + 0.72f * scan)
    drawLine(
      brush =
        Brush.horizontalGradient(
          colors = listOf(Color.Transparent, tertiary, Color.Transparent),
          startX = docLeft,
          endX = docLeft + docW,
        ),
      start = Offset(docLeft + 4.dp.toPx(), scanY),
      end = Offset(docLeft + docW - 4.dp.toPx(), scanY),
      strokeWidth = 3.dp.toPx(),
      cap = StrokeCap.Round,
    )

    // Right: Job Match Radar
    val radarCenter = Offset(w * 0.72f, cy)
    val maxR = min(w * 0.24f, h * 0.38f)

    // Concentric radar rings
    for (ring in 1..3) {
      drawCircle(
        color = primary.copy(alpha = 0.14f + ring * 0.08f),
        radius = maxR * (ring / 3f),
        center = radarCenter,
        style = Stroke(width = 1.8.dp.toPx()),
      )
    }

    // Expanding match pulse
    val pulseR = maxR * (0.28f + 0.72f * sweep)
    drawCircle(
      color = tertiary.copy(alpha = (1f - sweep) * 0.45f),
      radius = pulseR,
      center = radarCenter,
      style = Stroke(width = 2.4.dp.toPx()),
    )

    // Rotating sweep wedge
    drawArc(
      brush =
        Brush.sweepGradient(
          0f to Color.Transparent,
          0.76f to Color.Transparent,
          1f to primary.copy(alpha = 0.34f),
          center = radarCenter,
        ),
      startAngle = sweep * 360f,
      sweepAngle = 78f,
      useCenter = true,
      topLeft = Offset(radarCenter.x - maxR, radarCenter.y - maxR),
      size = Size(maxR * 2f, maxR * 2f),
    )

    // Matched job blips on radar
    val blips =
      listOf(
        Triple(0.6f, 0.58f, primary),
        Triple(2.4f, 0.78f, tertiary),
        Triple(4.3f, 0.46f, secondary),
      )
    blips.forEachIndexed { idx, (angle, distFrac, color) ->
      val bx = radarCenter.x + cos(angle) * maxR * distFrac
      val by = radarCenter.y + sin(angle) * maxR * distFrac
      val blipPulse = 0.65f + 0.35f * sin((sweep + idx * 0.33f) * 2f * PI.toFloat())
      drawCircle(
        color = color.copy(alpha = 0.25f * blipPulse),
        radius = 10.dp.toPx(),
        center = Offset(bx, by),
      )
      drawCircle(color = color, radius = 4.5.dp.toPx(), center = Offset(bx, by))
    }

    // Center hub
    drawCircle(color = primary, radius = 6.dp.toPx(), center = radarCenter)

    // Signal bridge connecting Resume -> Match Radar
    val bridgeStart = Offset(docLeft + docW + 6.dp.toPx(), cy)
    val bridgeEnd = Offset(radarCenter.x - maxR - 6.dp.toPx(), cy)
    val midX = (bridgeStart.x + bridgeEnd.x) / 2f
    val arcPath =
      Path().apply {
        moveTo(bridgeStart.x, bridgeStart.y)
        quadraticTo(midX, cy - h * 0.14f, bridgeEnd.x, bridgeEnd.y)
      }
    drawPath(path = arcPath, color = primary.copy(alpha = 0.35f), style = stroke)

    for (i in 0 until 2) {
      val t = (sweep + i * 0.5f) % 1f
      val inv = 1f - t
      val px = inv * inv * bridgeStart.x + 2 * inv * t * midX + t * t * bridgeEnd.x
      val py = inv * inv * cy + 2 * inv * t * (cy - h * 0.14f) + t * t * cy
      drawCircle(
        color = if (i == 0) primary else tertiary,
        radius = 4.dp.toPx(),
        center = Offset(px, py),
      )
    }
  }
}

/**
 * Custom animated Canvas graphic depicting the Desktop JobFinder auto-scraper server syncing
 * matched jobs over local Wi-Fi to the Phone client.
 */
@Composable
fun DesktopPhoneSyncGraphic(
  modifier: Modifier = Modifier,
  primary: Color = MaterialTheme.colorScheme.primary,
  secondary: Color = MaterialTheme.colorScheme.secondary,
  tertiary: Color = MaterialTheme.colorScheme.tertiary,
  surface: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
) {
  val phase = rememberPhase(durationMillis = 2800, label = "desktopPhoneSync")

  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val cy = h * 0.52f
    val stroke = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)

    // Left: Desktop Server screen
    val deskW = w * 0.34f
    val deskH = h * 0.46f
    val deskLeft = w * 0.10f
    val deskTop = cy - deskH / 2f - h * 0.04f
    drawRoundRect(
      color = surface.copy(alpha = 0.92f),
      topLeft = Offset(deskLeft, deskTop),
      size = Size(deskW, deskH),
      cornerRadius = CornerRadius(12.dp.toPx()),
    )
    drawRoundRect(
      color = primary,
      topLeft = Offset(deskLeft, deskTop),
      size = Size(deskW, deskH),
      cornerRadius = CornerRadius(12.dp.toPx()),
      style = stroke,
    )
    // Desktop stand
    drawLine(
      color = primary,
      start = Offset(deskLeft + deskW * 0.36f, deskTop + deskH + 8.dp.toPx()),
      end = Offset(deskLeft + deskW * 0.64f, deskTop + deskH + 8.dp.toPx()),
      strokeWidth = 3.dp.toPx(),
      cap = StrokeCap.Round,
    )
    // Server status dot + scraper rows
    drawCircle(
      color = tertiary,
      radius = 4.dp.toPx(),
      center = Offset(deskLeft + deskW * 0.14f, deskTop + deskH * 0.22f),
    )
    for (row in 0..2) {
      val rowY = deskTop + deskH * (0.42f + row * 0.18f)
      val barFill = 0.45f + 0.30f * ((phase + row * 0.25f) % 1f)
      drawLine(
        color = primary.copy(alpha = 0.24f),
        start = Offset(deskLeft + deskW * 0.14f, rowY),
        end = Offset(deskLeft + deskW * 0.86f, rowY),
        strokeWidth = 4.dp.toPx(),
        cap = StrokeCap.Round,
      )
      drawLine(
        color = if (row == 0) tertiary else primary.copy(alpha = 0.85f),
        start = Offset(deskLeft + deskW * 0.14f, rowY),
        end = Offset(deskLeft + deskW * (0.14f + 0.72f * barFill), rowY),
        strokeWidth = 4.dp.toPx(),
        cap = StrokeCap.Round,
      )
    }

    // Right: Phone client
    val phoneW = w * 0.20f
    val phoneH = h * 0.54f
    val phoneLeft = w * 0.68f
    val phoneTop = cy - phoneH / 2f
    drawRoundRect(
      color = surface.copy(alpha = 0.92f),
      topLeft = Offset(phoneLeft, phoneTop),
      size = Size(phoneW, phoneH),
      cornerRadius = CornerRadius(14.dp.toPx()),
    )
    drawRoundRect(
      color = secondary,
      topLeft = Offset(phoneLeft, phoneTop),
      size = Size(phoneW, phoneH),
      cornerRadius = CornerRadius(14.dp.toPx()),
      style = stroke,
    )
    // Mini matched job cards inside phone
    for (card in 0..2) {
      val cardTop = phoneTop + phoneH * (0.18f + card * 0.24f)
      drawRoundRect(
        color = (if (card == 0) primary else secondary).copy(alpha = 0.24f),
        topLeft = Offset(phoneLeft + phoneW * 0.14f, cardTop),
        size = Size(phoneW * 0.72f, phoneH * 0.16f),
        cornerRadius = CornerRadius(6.dp.toPx()),
      )
    }

    // LAN Wi-Fi curved bridge + traveling sync packets
    val startX = deskLeft + deskW + 8.dp.toPx()
    val endX = phoneLeft - 8.dp.toPx()
    val midX = (startX + endX) / 2f
    val lift = h * 0.20f
    val path =
      Path().apply {
        moveTo(startX, cy)
        quadraticTo(midX, cy - lift, endX, cy)
      }
    drawPath(path = path, color = primary.copy(alpha = 0.38f), style = stroke)

    for (i in 0 until 3) {
      val t = (phase + i / 3f) % 1f
      val inv = 1f - t
      val px = inv * inv * startX + 2 * inv * t * midX + t * t * endX
      val py = inv * inv * cy + 2 * inv * t * (cy - lift) + t * t * cy
      drawCircle(
        color = if (i % 2 == 0) primary else tertiary,
        radius = (4f + sin(t * PI).toFloat() * 2.5f).dp.toPx(),
        center = Offset(px, py),
      )
    }
  }
}

@Preview(
  name = "JobFinder Onboarding Graphics Light",
  showBackground = true,
  widthDp = 440,
  heightDp = 220,
)
@Composable
private fun JobFinderOnboardingGraphicsLightPreview() {
  PreviewHost(darkTheme = false, fillMaxSize = false) {
    Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
      ResumeMatchRadarGraphic(Modifier.size(196.dp, 180.dp))
      DesktopPhoneSyncGraphic(Modifier.size(196.dp, 180.dp))
    }
  }
}

@Preview(
  name = "JobFinder Onboarding Graphics Dark",
  showBackground = true,
  widthDp = 440,
  heightDp = 220,
)
@Composable
private fun JobFinderOnboardingGraphicsDarkPreview() {
  PreviewHost(darkTheme = true, fillMaxSize = false) {
    Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
      ResumeMatchRadarGraphic(Modifier.size(196.dp, 180.dp))
      DesktopPhoneSyncGraphic(Modifier.size(196.dp, 180.dp))
    }
  }
}
