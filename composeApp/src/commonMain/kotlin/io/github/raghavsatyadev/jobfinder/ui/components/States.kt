@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.jobfinder.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import io.github.raghavsatyadev.appkit.energy.EnergyButton
import io.github.raghavsatyadev.appkit.energy.EnergyDialog
import io.github.raghavsatyadev.appkit.energy.EnergyGhostButton
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.appkit.energy.EnergyOpenRing
import io.github.raghavsatyadev.appkit.energy.EnergyVolumetricOrb
import io.github.raghavsatyadev.appkit.energy.GlassPanel
import io.github.raghavsatyadev.appkit.energy.LocalAppEnergyHue
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.common_cancel
import io.github.raghavsatyadev.jobfinder.resources.common_loading
import io.github.raghavsatyadev.jobfinder.resources.common_retry
import io.github.raghavsatyadev.jobfinder.resources.ic_error_outline_filled
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

/** How long a load must take before the indicator shows; a local load usually finishes sooner. */
private const val LOADING_DELAY_MILLIS = 400L

/**
 * A wait. Shows the Borealis [EnergyOpenRing] only after [LOADING_DELAY_MILLIS], so a fast load
 * does not flash it.
 */
@Composable
fun LoadingState(modifier: Modifier = Modifier) {
  val inspection = LocalInspectionMode.current
  var visible by remember { mutableStateOf(inspection) }
  LaunchedEffect(Unit) {
    delay(LOADING_DELAY_MILLIS)
    visible = true
  }
  val description = stringResource(Res.string.common_loading)
  Box(
    modifier.fillMaxSize().semantics { stateDescription = description },
    contentAlignment = Alignment.Center,
  ) {
    if (visible) EnergyOpenRing(size = 56.dp, strokeWidth = 4.dp)
  }
}

/**
 * Nothing to show: volumetric Borealis orb inside a quiet glass card with title, hint and action.
 */
@Composable
fun EmptyState(
  icon: ImageVector,
  title: String,
  hint: String,
  modifier: Modifier = Modifier,
  action: (@Composable () -> Unit)? = null,
) {
  val motion = MaterialTheme.motionScheme
  val appHue = LocalAppEnergyHue.current
  AnimatedVisibility(
    visible = true,
    enter = fadeIn(motion.defaultEffectsSpec()) + scaleIn(motion.defaultSpatialSpec(), 0.92f),
    modifier = modifier.fillMaxSize(),
  ) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
      val bounded = constraints.hasBoundedHeight
      val compact = bounded && maxHeight < 420.dp
      val orbSize = if (compact) 68.dp else 88.dp
      val iconSize = if (compact) 28.dp else 38.dp
      val spacing = if (compact) 12.dp else 16.dp
      val pad = if (compact) 16.dp else 32.dp
      val columnModifier =
        if (bounded) {
          Modifier.fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .heightIn(min = maxHeight)
            .padding(pad)
        } else {
          Modifier.fillMaxSize().padding(pad)
        }
      Column(
        columnModifier,
        verticalArrangement = Arrangement.spacedBy(spacing, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        GlassPanel(
          modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth(),
          hue = appHue,
          glow = { 0.25f },
        ) {
          Column(
            Modifier.fillMaxWidth()
              .padding(horizontal = 24.dp, vertical = if (compact) 20.dp else 28.dp),
            verticalArrangement = Arrangement.spacedBy(spacing),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            EnergyVolumetricOrb(
              onClick = {},
              active = true,
              hue = appHue,
              size = orbSize,
            ) {
              Icon(icon, contentDescription = null, modifier = Modifier.size(iconSize))
            }
            Text(
              title,
              style = MaterialTheme.typography.headlineSmall,
              textAlign = TextAlign.Center,
            )
            Text(
              hint,
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )
            action?.invoke()
          }
        }
      }
    }
  }
}

/** A failed load: Coral error orb, message, and luminous retry button. */
@Composable
fun ErrorState(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
  Column(
    modifier.fillMaxSize().padding(32.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    GlassPanel(
      modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth(),
      hue = EnergyHue.Coral,
      glow = { 0.30f },
    ) {
      Column(
        Modifier.fillMaxWidth().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        EnergyVolumetricOrb(onClick = onRetry, active = true, hue = EnergyHue.Coral, size = 64.dp) {
          Icon(
            vectorResource(Res.drawable.ic_error_outline_filled),
            contentDescription = null,
            modifier = Modifier.size(28.dp),
          )
        }
        Text(
          message,
          style = MaterialTheme.typography.bodyLarge,
          textAlign = TextAlign.Center,
        )
        EnergyButton(onClick = onRetry, hue = EnergyHue.Coral) {
          Text(stringResource(Res.string.common_retry))
        }
      }
    }
  }
}

/**
 * Asks before a destructive action. The confirm button uses Coral; the dialog never acts on a
 * single tap.
 */
@Composable
fun ConfirmDialog(
  icon: ImageVector,
  title: String,
  text: String,
  confirmLabel: String,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
) {
  EnergyDialog(
    modifier = Modifier.padding(horizontal = 16.dp).widthIn(max = 520.dp).fillMaxWidth(),
    properties = DialogProperties(usePlatformDefaultWidth = false),
    onDismissRequest = onDismiss,
    hue = EnergyHue.Coral,
    icon = { Icon(icon, contentDescription = null) },
    title = { Text(title) },
    text = { Text(text) },
    confirmButton = {
      EnergyButton(onClick = onConfirm, hue = EnergyHue.Coral) { Text(confirmLabel) }
    },
    dismissButton = {
      EnergyGhostButton(onClick = onDismiss) { Text(stringResource(Res.string.common_cancel)) }
    },
  )
}

/**
 * Old data shown while new data loads or after a failed refresh: drawn at 0.6 alpha and 0.15
 * saturation. [reason] is read to screen readers.
 */
fun Modifier.stale(isStale: Boolean, reason: String): Modifier =
  if (!isStale) this
  else
    this.semantics { stateDescription = reason }
      .drawWithContent {
        val paint =
          Paint().apply {
            alpha = 0.6f
            colorFilter = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.15f) })
          }
        drawIntoCanvas { canvas ->
          canvas.saveLayer(Rect(Offset.Zero, size), paint)
          drawContent()
          canvas.restore()
        }
      }
