package io.github.raghavsatyadev.jobfinder.desktop.ui

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Density
import io.github.raghavsatyadev.appkit.desktop.tray.TrayIcon
import io.github.raghavsatyadev.appkit.desktop.tray.TrayMenuItem
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.ic_auto_awesome_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_close_filled
import io.github.raghavsatyadev.jobfinder.resources.ic_open_in_new_filled
import io.github.raghavsatyadev.jobfinder.resources.tray_quit
import io.github.raghavsatyadev.jobfinder.resources.tray_setup
import io.github.raghavsatyadev.jobfinder.ui.navigation.TopLevel
import io.github.raghavsatyadev.jobfinder.ui.platform.SetupAssistant
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.decodeToImageVector
import org.jetbrains.compose.resources.getDrawableResourceBytes
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.getSystemResourceEnvironment

/** The tray icon's Win32 window class; kept from before AppKit so the shell sees the same icon. */
private const val TRAY_WINDOW_CLASS = "jobfinder.tray"

/**
 * Builds AppKit's tray icon and its right-click menu entries with icons and section dividers. The
 * flyout itself is AppKit's `TrayFlyoutWindow`, themed by JobFinder in `Main.kt`.
 */
internal fun buildTrayIcon(
  appName: String,
  windows: MainWindowRequests,
  setupProvider: () -> SetupAssistant?,
): TrayIcon {
  val menu = runBlocking {
    listOf(
      TrayMenuItem(appName, icon = vector(Res.drawable.ic_open_in_new_filled)) { windows.show() }
    ) +
      listOf(TopLevel.Jobs, TopLevel.Links, TopLevel.Settings).mapIndexed { index, destination ->
        TrayMenuItem(
          label = getString(destination.label),
          icon = vector(destination.selectedIcon),
          dividerBefore = index == 0,
        ) {
          windows.show(destination)
        }
      } +
      TrayMenuItem(
        label = getString(Res.string.tray_setup),
        icon = vector(Res.drawable.ic_auto_awesome_filled),
        dividerBefore = true,
      ) {
        windows.show()
        setupProvider()?.show(true)
      } +
      TrayMenuItem(
        label = getString(Res.string.tray_quit),
        icon = vector(Res.drawable.ic_close_filled),
        dividerBefore = true,
      ) {
        windows.quit()
      }
  }
  return TrayIcon.create(appName, menu, windowClass = TRAY_WINDOW_CLASS) { windows.show() }
}

/** A drawable as an [ImageVector] outside composition; `null` (no icon) if it can't be read. */
@OptIn(ExperimentalResourceApi::class)
private suspend fun vector(res: DrawableResource): ImageVector? = runCatching {
  getDrawableResourceBytes(getSystemResourceEnvironment(), res).decodeToImageVector(Density(1f))
}
  .getOrNull()
