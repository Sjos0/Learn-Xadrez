package com.sjos.learnxadrez.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LearnXadrezColorScheme =
  lightColorScheme(
    primary = OceanBlue,
    onPrimary = Color.White,
    primaryContainer = IceBlueTint,
    onPrimaryContainer = MidnightBlue,
    secondary = BrightAzure,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0ECFF),
    onSecondaryContainer = CobaltBlue,
    tertiary = SkyBlue,
    onTertiary = DeepRoyalNavy,
    background = PaleFrostBlue,
    onBackground = InkNavy,
    surface = CrispSurface,
    onSurface = InkNavy,
    surfaceVariant = Color(0xFFE6EFFD),
    onSurfaceVariant = SlateBlueText,
    outline = SoftBlueBorder,
    error = CoralError,
    onError = Color.White,
    errorContainer = CoralSurface,
    onErrorContainer = CoralError,
  )

val LearnXadrezShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
  )

object AppGradients {
  val DeepToSkyHero =
    Brush.linearGradient(
      colors = listOf(DeepRoyalNavy, CobaltBlue, BrightAzure)
    )

  val VerticalOcean =
    Brush.verticalGradient(
      colors = listOf(DeepRoyalNavy, MidnightBlue, OceanBlue, SkyBlue)
    )

  val MediumCardBlue =
    Brush.linearGradient(
      colors = listOf(MidnightBlue, OceanBlue)
    )

  val SoftIceWash =
    Brush.verticalGradient(
      colors = listOf(Color(0xFFEAF2FF), PaleFrostBlue, Color(0xFFFFFFFF))
    )

  val AccentAzure =
    Brush.horizontalGradient(
      colors = listOf(CobaltBlue, BrightAzure, SkyBlue)
    )
}

@Composable
fun LearnXadrezTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = LearnXadrezColorScheme,
    typography = LearnXadrezTypography,
    shapes = LearnXadrezShapes,
    content = content,
  )
}
