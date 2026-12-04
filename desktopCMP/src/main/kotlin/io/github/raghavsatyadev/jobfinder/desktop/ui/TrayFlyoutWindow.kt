@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.jobfinder.desktop.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.rememberWindowState
import io.github.raghavsatyadev.jobfinder.desktop.system.TrayIcon
import io.github.raghavsatyadev.jobfinder.desktop.system.TrayMenuItem
import io.github.raghavsatyadev.jobfinder.desktop.system.TrayMenuRequest
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ic_auto_awesome_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_close_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_open_in_new_filled
import io.github.raghavsatyadev.jobfinder.resources.tray_quit
import io.github.raghavsatyadev.jobfinder.resources.tray_setup
import io.github.raghavsatyadev.jobfinder.ui.navigation.TopLevel
import io.github.raghavsatyadev.jobfinder.ui.platform.SetupAssistant
import io.github.raghavsatyadev.jobfinder.ui.theme.AppTheme
import java.awt.GraphicsConfiguration
import java.awt.GraphicsEnvironment
import java.awt.Rectangle
import java.awt.Toolkit
import java.awt.Window as AwtWindow
import java.awt.event.WindowEvent
import java.awt.event.WindowFocusListener
import kotlin.math.roundToInt
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.vectorResource

private val FlyoutCardWidth = 216.dp
private val ShadowMargin = 8.dp
private val ContainerPadding = 4.dp
private val ItemHeight = 36.dp
private val DividerBlockHeight = 9.dp
private val CursorGap = 6.dp

private val Win11FlyoutDark = Color(0xFF2C2C2C)
private val Win11FlyoutLight = Color(0xFFF9F9F9)

/**
 * Windows 11 `MenuFlyout`-styled system tray context menu rendered in Compose Desktop.
 *
 * Uses `8.dp` outer corners, `4.dp` container padding, `#2C2C2C` / `surfaceContainerHigh` dark
 * surface (`#F9F9F9` light), `1.dp` subtle stroke, `36.dp` item height, `4.dp` hover highlight,
 * `16.dp` leading icons, and `13.sp` `Google Sans Flex` labels. Positioned above the cursor with
 * monitor DPI scaling and clamped inside screen work bounds; dismisses on focus loss, `Esc`, or
 * item click.
 */
@Composable
fun TrayFlyoutWindow(
  request: TrayMenuRequest,
  items: List<TrayMenuItem>,
  onDismiss: () -> Unit,
) {
  if (items.isEmpty()) return
  val dividers = items.count { it.dividerBefore }
  val cardHeight = ContainerPadding * 2 + ItemHeight * items.size + DividerBlockHeight * dividers
  val windowWidth = FlyoutCardWidth + ShadowMargin * 2
  val windowHeight = cardHeight + ShadowMargin * 2

  val placement =
    remember(request, windowWidth, windowHeight) {
      computeFlyoutPosition(
        cursorXPx = request.cursorXPx,
        cursorYPx = request.cursorYPx,
        widthDp = windowWidth.value,
        heightDp = windowHeight.value,
      )
    }

  val windowState =
    rememberWindowState(
      size = DpSize(windowWidth, windowHeight),
      position = placement,
    )

  LaunchedEffect(request.id, placement) {
    windowState.size = DpSize(windowWidth, windowHeight)
    windowState.position = placement
  }

  Window(
    onCloseRequest = onDismiss,
    state = windowState,
    undecorated = true,
    transparent = true,
    alwaysOnTop = true,
    resizable = false,
    focusable = true,
    onPreviewKeyEvent = { event ->
      if (event.type == KeyEventType.KeyDown && event.key == Key.Escape) {
        onDismiss()
        true
      } else {
        false
      }
    },
  ) {
    DisposableEffect(window) {
      runCatching { window.type = AwtWindow.Type.POPUP }
      val focusListener =
        object : WindowFocusListener {
          override fun windowGainedFocus(e: WindowEvent) = Unit

          override fun windowLostFocus(e: WindowEvent) = onDismiss()
        }
      window.addWindowFocusListener(focusListener)
      onDispose { window.removeWindowFocusListener(focusListener) }
    }
    LaunchedEffect(request.id) {
      window.toFront()
      window.requestFocus()
    }
    AppTheme {
      val dark = isSystemInDarkTheme()
      FlyoutSurface(items = items, dark = dark, onDismiss = onDismiss)
    }
  }
}

@Composable
private fun FlyoutSurface(
  items: List<TrayMenuItem>,
  dark: Boolean,
  onDismiss: () -> Unit,
) {
  val colors = MaterialTheme.colorScheme
  val outerShape = RoundedCornerShape(8.dp)
  val surfaceColor =
    if (dark) lerp(Win11FlyoutDark, colors.surfaceContainerHigh, 0.45f)
    else lerp(Win11FlyoutLight, colors.surfaceContainerLowest, 0.35f)

  Box(Modifier.fillMaxSize().padding(ShadowMargin)) {
    Surface(
      shape = outerShape,
      color = surfaceColor,
      contentColor = colors.onSurface,
      border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f)),
      modifier =
        Modifier.fillMaxSize()
          .shadow(
            elevation = 8.dp,
            shape = outerShape,
            ambientColor = Color.Black.copy(alpha = if (dark) 0.42f else 0.16f),
            spotColor = Color.Black.copy(alpha = if (dark) 0.52f else 0.22f),
          ),
    ) {
      Column(Modifier.fillMaxWidth().padding(ContainerPadding)) {
        items.forEachIndexed { index, item ->
          if (item.dividerBefore && index > 0) {
            Box(
              Modifier.fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp)
                .height(1.dp)
                .background(colors.outlineVariant.copy(alpha = 0.45f))
            )
          }
          FlyoutRow(
            item = item,
            onClick = {
              onDismiss()
              item.action()
            },
          )
        }
      }
    }
  }
}

@Composable
private fun FlyoutRow(item: TrayMenuItem, onClick: () -> Unit) {
  val interaction = remember { MutableInteractionSource() }
  val hovered by interaction.collectIsHoveredAsState()
  val pressed by interaction.collectIsPressedAsState()
  val colors = MaterialTheme.colorScheme
  val highlight by
    animateColorAsState(
      targetValue =
        when {
          pressed -> colors.onSurface.copy(alpha = 0.12f)
          hovered -> colors.onSurface.copy(alpha = 0.08f)
          else -> Color.Transparent
        },
      animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
      label = "tray item hover",
    )

  Row(
    modifier =
      Modifier.fillMaxWidth()
        .height(ItemHeight)
        .clip(RoundedCornerShape(4.dp))
        .background(highlight)
        .hoverable(interaction)
        .clickable(
          interactionSource = interaction,
          indication = null,
          role = Role.Button,
          onClick = onClick,
        )
        .padding(horizontal = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    val icon = item.icon
    if (icon != null) {
      Icon(
        imageVector = vectorResource(icon),
        contentDescription = null,
        tint = colors.onSurface.copy(alpha = 0.88f),
        modifier = Modifier.size(16.dp),
      )
    } else {
      Spacer(Modifier.size(16.dp))
    }
    Text(
      text = item.label,
      style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, lineHeight = 18.sp),
      color = colors.onSurface,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1f),
    )
  }
}

/**
 * Converts physical cursor pixels `(cursorXPx, cursorYPx)` using the target monitor's
 * [GraphicsConfiguration.getDefaultTransform] and clamps the flyout inside the usable work area
 * (`maximumWindowBounds` / screen insets).
 */
private fun computeFlyoutPosition(
  cursorXPx: Int,
  cursorYPx: Int,
  widthDp: Float,
  heightDp: Float,
): WindowPosition.Absolute {
  val env = GraphicsEnvironment.getLocalGraphicsEnvironment()
  val config = findScreenConfig(env, cursorXPx, cursorYPx)
  val tx = config.defaultTransform
  val scaleX = tx.scaleX.takeIf { it > 0.0 } ?: 1.0
  val scaleY = tx.scaleY.takeIf { it > 0.0 } ?: 1.0

  val cursorX = (cursorXPx / scaleX).toFloat()
  val cursorY = (cursorYPx / scaleY).toFloat()

  val workBounds: Rectangle = runCatching {
    val bounds = config.bounds
    val insets = Toolkit.getDefaultToolkit().getScreenInsets(config)
    Rectangle(
      bounds.x + insets.left,
      bounds.y + insets.top,
      (bounds.width - insets.left - insets.right).coerceAtLeast(1),
      (bounds.height - insets.top - insets.bottom).coerceAtLeast(1),
    )
  }
    .getOrElse { env.maximumWindowBounds }

  val targetX =
    (cursorX - widthDp / 2f).coerceIn(
      workBounds.x.toFloat(),
      (workBounds.x + workBounds.width - widthDp).coerceAtLeast(workBounds.x.toFloat()),
    )
  val aboveY = cursorY - heightDp - CursorGap.value
  val belowY = cursorY + CursorGap.value
  val rawY = if (aboveY >= workBounds.y) aboveY else belowY
  val targetY =
    rawY.coerceIn(
      workBounds.y.toFloat(),
      (workBounds.y + workBounds.height - heightDp).coerceAtLeast(workBounds.y.toFloat()),
    )

  return WindowPosition.Absolute(targetX.roundToInt().dp, targetY.roundToInt().dp)
}

private fun findScreenConfig(
  env: GraphicsEnvironment,
  cursorXPx: Int,
  cursorYPx: Int,
): GraphicsConfiguration {
  for (device in env.screenDevices) {
    val cfg = device.defaultConfiguration
    val b = cfg.bounds
    val sx = cfg.defaultTransform.scaleX.takeIf { it > 0.0 } ?: 1.0
    val sy = cfg.defaultTransform.scaleY.takeIf { it > 0.0 } ?: 1.0
    val pxX = (b.x * sx).roundToInt()
    val pxY = (b.y * sy).roundToInt()
    val pxW = (b.width * sx).roundToInt()
    val pxH = (b.height * sy).roundToInt()
    if (cursorXPx in pxX until (pxX + pxW) && cursorYPx in pxY until (pxY + pxH)) {
      return cfg
    }
  }
  return env.defaultScreenDevice.defaultConfiguration
}

/** Builds the tray icon and its right-click menu entries with icons and section dividers. */
internal fun buildTrayIcon(
  appName: String,
  windows: MainWindowRequests,
  setupProvider: () -> SetupAssistant,
): TrayIcon {
  val menu = runBlocking {
    listOf(TrayMenuItem(appName, icon = Res.drawable.ic_open_in_new_filled) { windows.show() }) +
      listOf(TopLevel.Jobs, TopLevel.Links, TopLevel.Settings).mapIndexed { index, destination ->
        TrayMenuItem(
          label = getString(destination.label),
          icon = destination.selectedIcon,
          dividerBefore = index == 0,
        ) {
          windows.show(destination)
        }
      } +
      TrayMenuItem(
        label = getString(Res.string.tray_setup),
        icon = Res.drawable.ic_auto_awesome_filled,
        dividerBefore = true,
      ) {
        windows.show()
        setupProvider().show(true)
      } +
      TrayMenuItem(
        label = getString(Res.string.tray_quit),
        icon = Res.drawable.ic_close_filled,
        dividerBefore = true,
      ) {
        windows.quit()
      }
  }
  return TrayIcon.create(appName, menu) { windows.show() }
}
