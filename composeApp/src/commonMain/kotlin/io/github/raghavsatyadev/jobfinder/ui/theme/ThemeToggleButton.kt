package io.github.raghavsatyadev.jobfinder.ui.theme

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.appkit.theme.AppThemeMode
import io.github.raghavsatyadev.appkit.theme.ThemeRevealHost
import io.github.raghavsatyadev.appkit.theme.ui.ExpressiveThemeToggleButton
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.theme_dark
import io.github.raghavsatyadev.jobfinder.resources.theme_light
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
  ExpressiveThemeToggleButton(
    mode = mode,
    onModeChange = onModeChange,
    modifier = modifier,
    toLightLabel = stringResource(Res.string.theme_light),
    toDarkLabel = stringResource(Res.string.theme_dark),
  )
}

@Preview
@Composable
private fun ThemeToggleButtonLightPreview() {
  var mode by remember { mutableStateOf(AppThemeMode.LIGHT) }
  ThemeRevealHost(themeKey = mode) {
    AppTheme(darkTheme = mode.isDark) { Surface { ThemeToggleButtonContent(mode, { mode = it }) } }
  }
}

@Preview
@Composable
private fun ThemeToggleButtonDarkPreview() {
  var mode by remember { mutableStateOf(AppThemeMode.DARK) }
  ThemeRevealHost(themeKey = mode) {
    AppTheme(darkTheme = mode.isDark) { Surface { ThemeToggleButtonContent(mode, { mode = it }) } }
  }
}
