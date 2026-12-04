// Royal Indigo + Warm Ochre-Gold Material 3 Expressive colour scheme for JobFinder.
// Calm warm-ivory light surfaces (#FAF9F5) and rich slate-indigo dusk dark surfaces (#12141E,
// never pure #000000 pits), paired with warm amber-ochre tertiary highlights for ATS scores.

package io.github.raghavsatyadev.jobfinder.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Light — Warm Ivory canvas + Deep Royal Indigo + Slate-Plum + Warm Amber-Ochre
private val primaryLight = Color(0xFF3B4CCA)
private val onPrimaryLight = Color(0xFFFFFFFF)
private val primaryContainerLight = Color(0xFFDFE1FF)
private val onPrimaryContainerLight = Color(0xFF142288)
private val inversePrimaryLight = Color(0xFFBAC3FF)

private val secondaryLight = Color(0xFF5C5675)
private val onSecondaryLight = Color(0xFFFFFFFF)
private val secondaryContainerLight = Color(0xFFE6DFF9)
private val onSecondaryContainerLight = Color(0xFF231D3A)

private val tertiaryLight = Color(0xFF8A5300)
private val onTertiaryLight = Color(0xFFFFFFFF)
private val tertiaryContainerLight = Color(0xFFFFE0B2)
private val onTertiaryContainerLight = Color(0xFF422400)

private val backgroundLight = Color(0xFFFAF9F5)
private val onBackgroundLight = Color(0xFF1A1B23)
private val surfaceLight = Color(0xFFFAF9F5)
private val onSurfaceLight = Color(0xFF1A1B23)
private val surfaceVariantLight = Color(0xFFE4E1EC)
private val onSurfaceVariantLight = Color(0xFF464654)
private val surfaceTintLight = Color(0xFF3B4CCA)
private val inverseSurfaceLight = Color(0xFF2E303B)
private val inverseOnSurfaceLight = Color(0xFFF2F0EC)

private val errorLight = Color(0xFFB3261E)
private val onErrorLight = Color(0xFFFFFFFF)
private val errorContainerLight = Color(0xFFF9DEDC)
private val onErrorContainerLight = Color(0xFF410E0B)

private val outlineLight = Color(0xFF767686)
private val outlineVariantLight = Color(0xFFC7C5D3)
private val scrimLight = Color(0xFF000000)

private val surfaceBrightLight = Color(0xFFFAF9F5)
private val surfaceContainerLowestLight = Color(0xFFFFFFFF)
private val surfaceContainerLowLight = Color(0xFFF3F1EC)
private val surfaceContainerLight = Color(0xFFEDEBE5)
private val surfaceContainerHighLight = Color(0xFFE8E5DF)
private val surfaceContainerHighestLight = Color(0xFFE4E1DA)
private val surfaceDimLight = Color(0xFFDCD9D1)

private val primaryFixedLight = Color(0xFFDFE1FF)
private val primaryFixedDimLight = Color(0xFFBAC3FF)
private val onPrimaryFixedLight = Color(0xFF0A176E)
private val onPrimaryFixedVariantLight = Color(0xFF2839B0)
private val secondaryFixedLight = Color(0xFFE6DFF9)
private val secondaryFixedDimLight = Color(0xFFC9C1E2)
private val onSecondaryFixedLight = Color(0xFF1B1531)
private val onSecondaryFixedVariantLight = Color(0xFF443E5D)
private val tertiaryFixedLight = Color(0xFFFFE0B2)
private val tertiaryFixedDimLight = Color(0xFFFFD07B)
private val onTertiaryFixedLight = Color(0xFF2B1700)
private val onTertiaryFixedVariantLight = Color(0xFF683D00)

// Dark — Rich Slate-Indigo Dusk (#12141E) + Periwinkle Indigo + Warm Ochre-Gold
private val primaryDark = Color(0xFFBAC3FF)
private val onPrimaryDark = Color(0xFF0A1D8F)
private val primaryContainerDark = Color(0xFF2839B0)
private val onPrimaryContainerDark = Color(0xFFE2E6FF)
private val inversePrimaryDark = Color(0xFF3B4CCA)

private val secondaryDark = Color(0xFFC9C1E2)
private val onSecondaryDark = Color(0xFF302B46)
private val secondaryContainerDark = Color(0xFF3D3856)
private val onSecondaryContainerDark = Color(0xFFE8E1FF)

private val tertiaryDark = Color(0xFFFFD07B)
private val onTertiaryDark = Color(0xFF462A00)
private val tertiaryContainerDark = Color(0xFF4A3410)
private val onTertiaryContainerDark = Color(0xFFFFE0B2)

private val backgroundDark = Color(0xFF12141E)
private val onBackgroundDark = Color(0xFFE5E6F0)
private val surfaceDark = Color(0xFF12141E)
private val onSurfaceDark = Color(0xFFE5E6F0)
private val surfaceVariantDark = Color(0xFF2A2E3F)
private val onSurfaceVariantDark = Color(0xFFC4C6D6)
private val surfaceTintDark = Color(0xFFBAC3FF)
private val inverseSurfaceDark = Color(0xFFE5E6F0)
private val inverseOnSurfaceDark = Color(0xFF2E303B)

private val errorDark = Color(0xFFFFB4AB)
private val onErrorDark = Color(0xFF690005)
private val errorContainerDark = Color(0xFF8C1D18)
private val onErrorContainerDark = Color(0xFFFFDAD6)

private val outlineDark = Color(0xFF8E90A2)
private val outlineVariantDark = Color(0xFF434658)
private val scrimDark = Color(0xFF000000)

private val surfaceBrightDark = Color(0xFF353B52)
private val surfaceContainerLowestDark = Color(0xFF0D0F17)
private val surfaceContainerLowDark = Color(0xFF181B27)
private val surfaceContainerDark = Color(0xFF1D202E)
private val surfaceContainerHighDark = Color(0xFF242838)
private val surfaceContainerHighestDark = Color(0xFF2A2F42)
private val surfaceDimDark = Color(0xFF12141E)

private val primaryFixedDark = Color(0xFFDFE1FF)
private val primaryFixedDimDark = Color(0xFFBAC3FF)
private val onPrimaryFixedDark = Color(0xFF0A176E)
private val onPrimaryFixedVariantDark = Color(0xFF2839B0)
private val secondaryFixedDark = Color(0xFFE6DFF9)
private val secondaryFixedDimDark = Color(0xFFC9C1E2)
private val onSecondaryFixedDark = Color(0xFF1B1531)
private val onSecondaryFixedVariantDark = Color(0xFF443E5D)
private val tertiaryFixedDark = Color(0xFFFFE0B2)
private val tertiaryFixedDimDark = Color(0xFFFFD07B)
private val onTertiaryFixedDark = Color(0xFF2B1700)
private val onTertiaryFixedVariantDark = Color(0xFF683D00)

internal val BrandLightScheme =
  lightColorScheme(
    primary = primaryLight,
    onPrimary = onPrimaryLight,
    primaryContainer = primaryContainerLight,
    onPrimaryContainer = onPrimaryContainerLight,
    inversePrimary = inversePrimaryLight,
    secondary = secondaryLight,
    onSecondary = onSecondaryLight,
    secondaryContainer = secondaryContainerLight,
    onSecondaryContainer = onSecondaryContainerLight,
    tertiary = tertiaryLight,
    onTertiary = onTertiaryLight,
    tertiaryContainer = tertiaryContainerLight,
    onTertiaryContainer = onTertiaryContainerLight,
    background = backgroundLight,
    onBackground = onBackgroundLight,
    surface = surfaceLight,
    onSurface = onSurfaceLight,
    surfaceVariant = surfaceVariantLight,
    onSurfaceVariant = onSurfaceVariantLight,
    surfaceTint = surfaceTintLight,
    inverseSurface = inverseSurfaceLight,
    inverseOnSurface = inverseOnSurfaceLight,
    error = errorLight,
    onError = onErrorLight,
    errorContainer = errorContainerLight,
    onErrorContainer = onErrorContainerLight,
    outline = outlineLight,
    outlineVariant = outlineVariantLight,
    scrim = scrimLight,
    surfaceBright = surfaceBrightLight,
    surfaceContainer = surfaceContainerLight,
    surfaceContainerHigh = surfaceContainerHighLight,
    surfaceContainerHighest = surfaceContainerHighestLight,
    surfaceContainerLow = surfaceContainerLowLight,
    surfaceContainerLowest = surfaceContainerLowestLight,
    surfaceDim = surfaceDimLight,
    primaryFixed = primaryFixedLight,
    primaryFixedDim = primaryFixedDimLight,
    onPrimaryFixed = onPrimaryFixedLight,
    onPrimaryFixedVariant = onPrimaryFixedVariantLight,
    secondaryFixed = secondaryFixedLight,
    secondaryFixedDim = secondaryFixedDimLight,
    onSecondaryFixed = onSecondaryFixedLight,
    onSecondaryFixedVariant = onSecondaryFixedVariantLight,
    tertiaryFixed = tertiaryFixedLight,
    tertiaryFixedDim = tertiaryFixedDimLight,
    onTertiaryFixed = onTertiaryFixedLight,
    onTertiaryFixedVariant = onTertiaryFixedVariantLight,
  )

internal val BrandDarkScheme =
  darkColorScheme(
    primary = primaryDark,
    onPrimary = onPrimaryDark,
    primaryContainer = primaryContainerDark,
    onPrimaryContainer = onPrimaryContainerDark,
    inversePrimary = inversePrimaryDark,
    secondary = secondaryDark,
    onSecondary = onSecondaryDark,
    secondaryContainer = secondaryContainerDark,
    onSecondaryContainer = onSecondaryContainerDark,
    tertiary = tertiaryDark,
    onTertiary = onTertiaryDark,
    tertiaryContainer = tertiaryContainerDark,
    onTertiaryContainer = onTertiaryContainerDark,
    background = backgroundDark,
    onBackground = onBackgroundDark,
    surface = surfaceDark,
    onSurface = onSurfaceDark,
    surfaceVariant = surfaceVariantDark,
    onSurfaceVariant = onSurfaceVariantDark,
    surfaceTint = surfaceTintDark,
    inverseSurface = inverseSurfaceDark,
    inverseOnSurface = inverseOnSurfaceDark,
    error = errorDark,
    onError = onErrorDark,
    errorContainer = errorContainerDark,
    onErrorContainer = onErrorContainerDark,
    outline = outlineDark,
    outlineVariant = outlineVariantDark,
    scrim = scrimDark,
    surfaceBright = surfaceBrightDark,
    surfaceContainer = surfaceContainerDark,
    surfaceContainerHigh = surfaceContainerHighDark,
    surfaceContainerHighest = surfaceContainerHighestDark,
    surfaceContainerLow = surfaceContainerLowDark,
    surfaceContainerLowest = surfaceContainerLowestDark,
    surfaceDim = surfaceDimDark,
    primaryFixed = primaryFixedDark,
    primaryFixedDim = primaryFixedDimDark,
    onPrimaryFixed = onPrimaryFixedDark,
    onPrimaryFixedVariant = onPrimaryFixedVariantDark,
    secondaryFixed = secondaryFixedDark,
    secondaryFixedDim = secondaryFixedDimDark,
    onSecondaryFixed = onSecondaryFixedDark,
    onSecondaryFixedVariant = onSecondaryFixedVariantDark,
    tertiaryFixed = tertiaryFixedDark,
    tertiaryFixedDim = tertiaryFixedDimDark,
    onTertiaryFixed = onTertiaryFixedDark,
    onTertiaryFixedVariant = onTertiaryFixedVariantDark,
  )
