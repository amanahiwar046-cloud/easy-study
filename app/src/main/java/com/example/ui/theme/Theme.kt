package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class EasyStudyBrandColors(
  val heroStart: Color,
  val heroEnd: Color,
  val actionButton: Color,
  val featureCheck: Color,
  val featureCheckBg: Color,
)

private val LightBrandColors =
  EasyStudyBrandColors(
    heroStart = AcademicNavy,
    heroEnd = AcademicBlue,
    actionButton = AcademicActionBlue,
    featureCheck = FeatureCheckGreen,
    featureCheckBg = FeatureCheckGreenBg,
  )

private val DarkBrandColors =
  EasyStudyBrandColors(
    heroStart = AcademicNavy,
    heroEnd = AcademicBlueContainerDark,
    actionButton = AcademicBlue,
    featureCheck = FeatureCheckGreenDark,
    featureCheckBg = FeatureCheckGreenBgDark,
  )

val LocalBrandColors = staticCompositionLocalOf { LightBrandColors }

private val DarkColorScheme =
  darkColorScheme(
    primary = AcademicBlueLight,
    onPrimary = OnAcademicBlueDark,
    primaryContainer = AcademicBlueContainerDark,
    onPrimaryContainer = OnAcademicBlueContainerDark,
    secondary = ScholarSlateDark,
    onSecondary = ScholarBackgroundDark,
    secondaryContainer = ScholarSlateContainerDark,
    onSecondaryContainer = OnScholarSlateContainerDark,
    tertiary = WarmGoldDark,
    onTertiary = ScholarBackgroundDark,
    tertiaryContainer = WarmGoldContainerDark,
    onTertiaryContainer = OnWarmGoldContainerDark,
    background = ScholarBackgroundDark,
    onBackground = ScholarInkDark,
    surface = ScholarSurfaceDark,
    onSurface = ScholarInkDark,
    surfaceVariant = ScholarSurfaceVariantDark,
    onSurfaceVariant = ScholarMutedDark,
    outline = ScholarOutlineDark,
    outlineVariant = ScholarOutlineVariantDark,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = AcademicActionBlue,
    onPrimary = Color.White,
    primaryContainer = AcademicBlueContainer,
    onPrimaryContainer = OnAcademicBlueContainer,
    secondary = ScholarSlate,
    onSecondary = Color.White,
    secondaryContainer = ScholarSlateContainer,
    onSecondaryContainer = OnScholarSlateContainer,
    tertiary = WarmGold,
    onTertiary = Color.White,
    tertiaryContainer = WarmGoldContainer,
    onTertiaryContainer = OnWarmGoldContainer,
    background = ScholarBackgroundLight,
    onBackground = ScholarInkLight,
    surface = ScholarSurfaceLight,
    onSurface = ScholarInkLight,
    surfaceVariant = ScholarSurfaceVariantLight,
    onSurfaceVariant = ScholarMutedLight,
    outline = ScholarOutlineLight,
    outlineVariant = ScholarOutlineVariantLight,
    error = ScholarError,
    errorContainer = ScholarErrorContainer,
  )

val EasyStudyShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
  )

@Composable
fun EasyStudyTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val brandColors = if (darkTheme) DarkBrandColors else LightBrandColors

  CompositionLocalProvider(LocalBrandColors provides brandColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = EasyStudyTypography,
      shapes = EasyStudyShapes,
      content = content,
    )
  }
}
