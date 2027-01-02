package io.github.raghavsatyadev.jobfinder.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.energy.EnergyThemeToggleButton
import io.github.raghavsatyadev.appkit.theme.AppThemeMode
import io.github.raghavsatyadev.appkit.theme.ThemeRevealHost
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.theme_switch_to_dark
import io.github.raghavsatyadev.jobfinder.resources.theme_switch_to_light
import org.jetbrains.compose.resources.stringResource

/**
 * The light/dark button for the home screen's top bar, saving the choice in [ThemeStore]. The new
 * colours are uncovered by a circle that grows from this button.
 */
@Composable
fun ThemeToggleButton(modifier: Modifier = Modifier) {
  val mode by ThemeStore.mode.collectAsState()
  ThemeToggleButtonContent(mode, ThemeStore::set, modifier)
}

/** Stateless [ThemeToggleButton]. */
@Composable
fun ThemeToggleButtonContent(
  mode: AppThemeMode,
  onModeChange: (AppThemeMode) -> Unit,
  modifier: Modifier = Modifier,
) {
  EnergyThemeToggleButton(
    mode = mode,
    onModeChange = onModeChange,
    modifier = modifier,
    toLightLabel = stringResource(Res.string.theme_switch_to_light),
    toDarkLabel = stringResource(Res.string.theme_switch_to_dark),
  )
}

@Preview
@Composable
private fun ThemeToggleButtonLightPreview() {
  var mode by remember { mutableStateOf(AppThemeMode.LIGHT) }
  ThemeRevealHost(themeKey = mode) {
    AppTheme(darkTheme = mode.isDark) {
      Box(Modifier.background(MaterialTheme.colorScheme.background).padding(12.dp)) {
        ThemeToggleButtonContent(mode, { mode = it })
      }
    }
  }
}

@Preview
@Composable
private fun ThemeToggleButtonDarkPreview() {
  var mode by remember { mutableStateOf(AppThemeMode.DARK) }
  ThemeRevealHost(themeKey = mode) {
    AppTheme(darkTheme = mode.isDark) {
      Box(Modifier.background(MaterialTheme.colorScheme.background).padding(12.dp)) {
        ThemeToggleButtonContent(mode, { mode = it })
      }
    }
  }
}
