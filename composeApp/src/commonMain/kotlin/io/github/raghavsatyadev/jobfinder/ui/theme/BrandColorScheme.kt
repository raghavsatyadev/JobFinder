// Briefcase blue and match green, taken from the JobFinder logo.

package io.github.raghavsatyadev.jobfinder.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Light
private val primaryLight = Color(0xFF0854ED)
private val onPrimaryLight = Color(0xFFFFFFFF)
private val primaryContainerLight = Color(0xFFC5D6FF)
private val onPrimaryContainerLight = Color(0xFF001D61)
private val inversePrimaryLight = Color(0xFFB6C4FF)

private val secondaryLight = Color(0xFF545D7E)
private val onSecondaryLight = Color(0xFFFFFFFF)
private val secondaryContainerLight = Color(0xFFE7EAF4)
private val onSecondaryContainerLight = Color(0xFF18223F)

private val tertiaryLight = Color(0xFF006D38)
private val onTertiaryLight = Color(0xFFFFFFFF)
private val tertiaryContainerLight = Color(0xFFB2F1BF)
private val onTertiaryContainerLight = Color(0xFF002A12)

private val backgroundLight = Color(0xFFFBF8FD)
private val onBackgroundLight = Color(0xFF1C1D23)
private val surfaceLight = Color(0xFFFBF8FD)
private val onSurfaceLight = Color(0xFF1C1D23)
private val surfaceVariantLight = Color(0xFFE4E4EF)
private val onSurfaceVariantLight = Color(0xFF45464F)
private val surfaceTintLight = Color(0xFF0854ED)
private val inverseSurfaceLight = Color(0xFF2F3036)
private val inverseOnSurfaceLight = Color(0xFFF2F0F4)

private val errorLight = Color(0xFFBA1A1A)
private val onErrorLight = Color(0xFFFFFFFF)
private val errorContainerLight = Color(0xFFFFDAD6)
private val onErrorContainerLight = Color(0xFF500003)

private val outlineLight = Color(0xFF757680)
private val outlineVariantLight = Color(0xFFC5C6D0)
private val scrimLight = Color(0xFF000000)

private val surfaceBrightLight = Color(0xFFFBF8FD)
private val surfaceContainerLowestLight = Color(0xFFFFFFFF)
private val surfaceContainerLowLight = Color(0xFFF5F3F7)
private val surfaceContainerLight = Color(0xFFEFEDF3)
private val surfaceContainerHighLight = Color(0xFFE9E7ED)
private val surfaceContainerHighestLight = Color(0xFFE3E2E8)
private val surfaceDimLight = Color(0xFFDAD9E0)

private val primaryFixedLight = Color(0xFFDCE1FF)
private val primaryFixedDimLight = Color(0xFFB6C4FF)
private val onPrimaryFixedLight = Color(0xFF00164F)
private val onPrimaryFixedVariantLight = Color(0xFF093CAB)
private val secondaryFixedLight = Color(0xFFDBE1FF)
private val secondaryFixedDimLight = Color(0xFFBCC5EB)
private val onSecondaryFixedLight = Color(0xFF101A37)
private val onSecondaryFixedVariantLight = Color(0xFF3C4665)
private val tertiaryFixedLight = Color(0xFFB2F1BF)
private val tertiaryFixedDimLight = Color(0xFF7FD999)
private val onTertiaryFixedLight = Color(0xFF00210D)
private val onTertiaryFixedVariantLight = Color(0xFF005229)

// Dark
private val primaryDark = Color(0xFFB6C4FF)
private val onPrimaryDark = Color(0xFF00206A)
private val primaryContainerDark = Color(0xFF0037A5)
private val onPrimaryContainerDark = Color(0xFFE0E4FF)
private val inversePrimaryDark = Color(0xFF0854ED)

private val secondaryDark = Color(0xFFBCC5EB)
private val onSecondaryDark = Color(0xFF1D2744)
private val secondaryContainerDark = Color(0xFF374160)
private val onSecondaryContainerDark = Color(0xFFDFE4FF)

private val tertiaryDark = Color(0xFF7FD999)
private val onTertiaryDark = Color(0xFF002F15)
private val tertiaryContainerDark = Color(0xFF004D26)
private val onTertiaryContainerDark = Color(0xFFB5F4C2)

private val backgroundDark = Color(0xFF12141B)
private val onBackgroundDark = Color(0xFFE6E4EA)
private val surfaceDark = Color(0xFF12141B)
private val onSurfaceDark = Color(0xFFE6E4EA)
private val surfaceVariantDark = Color(0xFF363944)
private val onSurfaceVariantDark = Color(0xFFC0C0CA)
private val surfaceTintDark = Color(0xFFB6C4FF)
private val inverseSurfaceDark = Color(0xFFE6E4EA)
private val inverseOnSurfaceDark = Color(0xFF2C2E36)

private val errorDark = Color(0xFFFFB4AB)
private val onErrorDark = Color(0xFF580003)
private val errorContainerDark = Color(0xFF801B17)
private val onErrorContainerDark = Color(0xFFFFDEDA)

private val outlineDark = Color(0xFF8A8B94)
private val outlineVariantDark = Color(0xFF41444F)
private val scrimDark = Color(0xFF000000)

private val surfaceBrightDark = Color(0xFF363943)
private val surfaceContainerLowestDark = Color(0xFF0D0E13)
private val surfaceContainerLowDark = Color(0xFF181A22)
private val surfaceContainerDark = Color(0xFF1D1F28)
private val surfaceContainerHighDark = Color(0xFF252731)
private val surfaceContainerHighestDark = Color(0xFF2E303A)
private val surfaceDimDark = Color(0xFF101219)

private val primaryFixedDark = Color(0xFFDCE1FF)
private val primaryFixedDimDark = Color(0xFFB6C4FF)
private val onPrimaryFixedDark = Color(0xFF00164F)
private val onPrimaryFixedVariantDark = Color(0xFF093CAB)
private val secondaryFixedDark = Color(0xFFDBE1FF)
private val secondaryFixedDimDark = Color(0xFFBCC5EB)
private val onSecondaryFixedDark = Color(0xFF101A37)
private val onSecondaryFixedVariantDark = Color(0xFF3C4665)
private val tertiaryFixedDark = Color(0xFFB2F1BF)
private val tertiaryFixedDimDark = Color(0xFF7FD999)
private val onTertiaryFixedDark = Color(0xFF00210D)
private val onTertiaryFixedVariantDark = Color(0xFF005229)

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
