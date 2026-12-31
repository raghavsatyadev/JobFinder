package io.github.raghavsatyadev.jobfinder.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.appkit.energy.EnergyThemeSwitchRow
import io.github.raghavsatyadev.appkit.theme.AppThemeMode
import io.github.raghavsatyadev.appkit.theme.ThemeRevealHost
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.theme_dark
import io.github.raghavsatyadev.jobfinder.resources.theme_dark_title
import io.github.raghavsatyadev.jobfinder.resources.theme_light
import io.github.raghavsatyadev.jobfinder.ui.theme.AppTheme
import io.github.raghavsatyadev.jobfinder.ui.theme.ThemeStore
import org.jetbrains.compose.resources.stringResource

/** "Appearance" in Settings, reading and saving the choice in [ThemeStore]. */
@Composable
internal fun AppearanceSection() {
  val mode by ThemeStore.mode.collectAsState()
  ThemeSwitch(mode = mode, onModeChange = ThemeStore::set)
}

/** A dark-theme switch; flipping it uncovers the new colours with a circle from the switch. */
@Composable
internal fun ThemeSwitch(
  mode: AppThemeMode,
  onModeChange: (AppThemeMode) -> Unit,
  modifier: Modifier = Modifier,
) {
  EnergyThemeSwitchRow(
    mode = mode,
    onModeChange = onModeChange,
    modifier = modifier,
    title = stringResource(Res.string.theme_dark_title),
    lightLabel = stringResource(Res.string.theme_light),
    darkLabel = stringResource(Res.string.theme_dark),
  )
}

@Preview
@Composable
private fun ThemeSwitchLightPreview() {
  var mode by remember { mutableStateOf(AppThemeMode.LIGHT) }
  ThemeRevealHost(themeKey = mode) {
    AppTheme(darkTheme = mode.isDark) {
      Box(Modifier.background(MaterialTheme.colorScheme.background)) {
        ThemeSwitch(mode, { mode = it })
      }
    }
  }
}

@Preview
@Composable
private fun ThemeSwitchDarkPreview() {
  var mode by remember { mutableStateOf(AppThemeMode.DARK) }
  ThemeRevealHost(themeKey = mode) {
    AppTheme(darkTheme = mode.isDark) {
      Box(Modifier.background(MaterialTheme.colorScheme.background)) {
        ThemeSwitch(mode, { mode = it })
      }
    }
  }
}
