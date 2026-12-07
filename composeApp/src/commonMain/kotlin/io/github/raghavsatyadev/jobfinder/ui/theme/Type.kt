@file:OptIn(ExperimentalTextApi::class)

package io.github.raghavsatyadev.jobfinder.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import io.github.raghavsatyadev.jobfinder.resources.Res
import io.github.raghavsatyadev.jobfinder.resources.gflex_variable
import org.jetbrains.compose.resources.Font

/**
 * Material 3 Expressive typography built on bundled `Google Sans Flex` (`gflex_variable.ttf`),
 * differentiated via variable axes (`opsz`, `wdth`, `ROND`, and dark-mode optical `GRAD = -25`)
 * with tabular numerals (`tnum`) across display, headline, titleLarge, and label styles.
 */
@Composable
fun appTypography(darkTheme: Boolean = false): Typography {
  val grad = if (darkTheme) -25 else 0
  val displayFamily = rememberFlexFamily(opsz = 84f, wdth = 104f, rond = 55f, grad = grad)
  val headlineFamily = rememberFlexFamily(opsz = 32f, wdth = 102f, rond = 55f, grad = grad)
  val bodyFamily = rememberFlexFamily(opsz = 16f, wdth = 100f, rond = 15f, grad = grad)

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

@Composable
private fun rememberFlexFamily(
  opsz: Float,
  wdth: Float,
  rond: Float,
  grad: Int,
): FontFamily {
  val regular = flexFont(FontWeight.Normal, opsz, wdth, rond, grad)
  val medium = flexFont(FontWeight.Medium, opsz, wdth, rond, grad)
  val semiBold = flexFont(FontWeight.SemiBold, opsz, wdth, rond, grad)
  val bold = flexFont(FontWeight.Bold, opsz, wdth, rond, grad)
  return remember(regular, medium, semiBold, bold) {
    FontFamily(regular, medium, semiBold, bold)
  }
}

@Composable
private fun flexFont(
  weight: FontWeight,
  opsz: Float,
  wdth: Float,
  rond: Float,
  grad: Int,
) =
  Font(
    resource = Res.font.gflex_variable,
    weight = weight,
    style = FontStyle.Normal,
    variationSettings =
      FontVariation.Settings(
        FontVariation.weight(weight.weight),
        FontVariation.width(wdth),
        FontVariation.grade(grad),
        FontVariation.Setting("opsz", opsz),
        FontVariation.Setting("ROND", rond),
      ),
  )
