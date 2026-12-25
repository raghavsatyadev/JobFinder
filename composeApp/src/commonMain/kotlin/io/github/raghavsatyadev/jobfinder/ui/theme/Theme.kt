@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.jobfinder.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp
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
 * The app theme: Material 3 Expressive with the expressive motion scheme, light or dark as saved in
 * [ThemeStore]. [reduceMotion] is the in-app "reduce motion" choice, read through
 * [animationsEnabled].
 */
@Composable
fun AppTheme(
  darkTheme: Boolean = savedDarkTheme(),
  reduceMotion: Boolean = false,
  content: @Composable () -> Unit,
) {
  CompositionLocalProvider(
    LocalReduceMotion provides reduceMotion,
    // AppKit's motion pieces (FlyToTarget, CountUp) read their own flag: keep it the same.
    AppKitReduceMotion provides reduceMotion,
  ) {
    MaterialExpressiveTheme(
      colorScheme = if (darkTheme) BrandDarkScheme else BrandLightScheme,
      typography = appTypography(darkTheme = darkTheme),
      motionScheme = MotionScheme.expressive(),
      shapes = appShapes,
      content = content,
    )
  }
}
