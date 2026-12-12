package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColors = darkColorScheme(
    primary = GuessUpGold,
    onPrimary = OnGuessUpGold,
    primaryContainer = GuessUpGoldContainer,
    onPrimaryContainer = OnGuessUpGoldContainer,
    secondary = GuessUpAccentEmerald,
    onSecondary = OnGuessUpEmerald,
    secondaryContainer = GuessUpEmeraldContainer,
    onSecondaryContainer = OnGuessUpEmeraldContainer,
    tertiary = GuessUpAccentSky,
    onTertiary = OnGuessUpSky,
    tertiaryContainer = GuessUpSkyContainer,
    onTertiaryContainer = OnGuessUpSkyContainer,
    background = GuessUpCharcoalBg,
    onBackground = GuessUpWhiteInk,
    surface = GuessUpCharcoalSurface,
    onSurface = GuessUpWhiteInk,
    surfaceVariant = GuessUpCardSurface,
    onSurfaceVariant = GuessUpSlateMuted,
    outline = GuessUpHairline,
    error = Color(0xFFF87171),
    onError = Color(0xFF3F0D0D),
    errorContainer = Color(0xFF5C1919),
    onErrorContainer = Color(0xFFFEE2E2)
)

private val LightColors = lightColorScheme(
    primary = LightGoldPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFECB8),
    onPrimaryContainer = Color(0xFF2D1E00),
    secondary = Color(0xFF0F766E),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCFBF1),
    onSecondaryContainer = Color(0xFF042F2E),
    tertiary = Color(0xFF0284C7),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE0F2FE),
    onTertiaryContainer = Color(0xFF082F49),
    background = LightBg,
    onBackground = LightInk,
    surface = LightSurface,
    onSurface = LightInk,
    surfaceVariant = LightCardSurface,
    onSurfaceVariant = LightMuted,
    outline = LightOutline
)

val ChezaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun ChezaKenyaTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = ChezaTypography,
        shapes = ChezaShapes,
        content = content
    )
}
