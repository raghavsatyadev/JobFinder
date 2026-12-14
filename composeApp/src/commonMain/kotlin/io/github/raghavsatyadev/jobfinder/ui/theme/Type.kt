package io.github.raghavsatyadev.jobfinder.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import io.github.raghavsatyadev.appkit.theme.ui.flexFontFamily
import io.github.raghavsatyadev.appkit.theme.ui.flexGrade

/**
 * Material 3 Expressive typography built on AppKit's bundled `Google Sans Flex` ([flexFontFamily]),
 * differentiated via variable axes (`opsz`, `wdth`, `ROND`, and dark-mode optical `GRAD = -25`)
 * with tabular numerals (`tnum`) across display, headline, titleLarge, and label styles.
 */
@Composable
fun appTypography(darkTheme: Boolean = false): Typography {
  val grad = flexGrade(darkTheme)
  val displayFamily = flexFontFamily(opsz = 84f, wdth = 104f, rond = 55f, grad = grad)
  val headlineFamily = flexFontFamily(opsz = 32f, wdth = 102f, rond = 55f, grad = grad)
  val bodyFamily = flexFontFamily(opsz = 16f, wdth = 100f, rond = 15f, grad = grad)

  return remember(displayFamily, headlineFamily, bodyFamily) {
    val base = Typography()
    fun TextStyle.withRole(
      family: FontFamily,
      weight: FontWeight = fontWeight ?: FontWeight.Normal,
      tabular: Boolean = false,
    ): TextStyle =
      copy(
        fontFamily = family,
        fontWeight = weight,
        fontFeatureSettings = if (tabular) "tnum" else fontFeatureSettings,
      )

    base.copy(
      displayLarge =
        base.displayLarge
          .withRole(displayFamily, FontWeight.Bold, tabular = true)
          .copy(letterSpacing = (-0.5).sp),
      displayMedium =
        base.displayMedium
          .withRole(displayFamily, FontWeight.Bold, tabular = true)
          .copy(letterSpacing = (-0.4).sp),
      displaySmall =
        base.displaySmall
          .withRole(displayFamily, FontWeight.SemiBold, tabular = true)
          .copy(letterSpacing = (-0.25).sp),
      headlineLarge =
        base.headlineLarge
          .withRole(headlineFamily, FontWeight.SemiBold, tabular = true)
          .copy(letterSpacing = (-0.25).sp),
      headlineMedium =
        base.headlineMedium
          .withRole(headlineFamily, FontWeight.SemiBold, tabular = true)
          .copy(letterSpacing = (-0.15).sp),
      headlineSmall =
        base.headlineSmall.withRole(headlineFamily, FontWeight.SemiBold, tabular = true),
      titleLarge = base.titleLarge.withRole(headlineFamily, FontWeight.SemiBold, tabular = true),
      titleMedium = base.titleMedium.withRole(bodyFamily, FontWeight.SemiBold),
      titleSmall = base.titleSmall.withRole(bodyFamily, FontWeight.Medium),
      bodyLarge = base.bodyLarge.withRole(bodyFamily, FontWeight.Normal),
      bodyMedium = base.bodyMedium.withRole(bodyFamily, FontWeight.Normal),
      bodySmall = base.bodySmall.withRole(bodyFamily, FontWeight.Normal),
      labelLarge = base.labelLarge.withRole(bodyFamily, FontWeight.Medium, tabular = true),
      labelMedium = base.labelMedium.withRole(bodyFamily, FontWeight.Medium, tabular = true),
      labelSmall = base.labelSmall.withRole(bodyFamily, FontWeight.Medium, tabular = true),
    )
  }
}
