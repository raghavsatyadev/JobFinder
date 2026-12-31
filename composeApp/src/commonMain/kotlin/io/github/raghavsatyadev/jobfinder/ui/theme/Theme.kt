@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.jobfinder.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.appkit.energy.LocalAppEnergyHue
import io.github.raghavsatyadev.appkit.energy.energyDarkColorScheme
import io.github.raghavsatyadev.appkit.energy.energyLightColorScheme
import io.github.raghavsatyadev.appkit.motion.LocalReduceMotion as AppKitReduceMotion

private val appShapes =
  Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
  )

/**
 * Borealis AI-Era theme for JobFinder: pure OLED black / crisp white canvas, Cobalt primary career
 * horizon, Emerald strong-match / applied accent, and Violet AI-intelligence tertiary.
 */
@Composable
fun AppTheme(
  darkTheme: Boolean = savedDarkTheme(),
  reduceMotion: Boolean = false,
  content: @Composable () -> Unit,
) {
  val scheme =
    if (darkTheme) {
      energyDarkColorScheme(
        hue = EnergyHue.Cobalt,
        secondary = EnergyHue.Emerald,
        tertiary = EnergyHue.Violet,
      )
    } else {
      energyLightColorScheme(
        hue = EnergyHue.Cobalt,
        secondary = EnergyHue.Emerald,
        tertiary = EnergyHue.Violet,
      )
    }
  CompositionLocalProvider(
    LocalAppEnergyHue provides EnergyHue.Cobalt,
    LocalReduceMotion provides reduceMotion,
    // AppKit's motion pieces (FlyToTarget, CountUp) read their own flag: keep it the same.
    AppKitReduceMotion provides reduceMotion,
  ) {
    MaterialExpressiveTheme(
      colorScheme = scheme,
      typography = appTypography(darkTheme = darkTheme),
      motionScheme = MotionScheme.expressive(),
      shapes = appShapes,
    ) {
      CompositionLocalProvider(LocalContentColor provides scheme.onBackground, content = content)
    }
  }
}
