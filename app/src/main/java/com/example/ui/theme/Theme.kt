package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = ForestPrimary,
    onPrimary = Color.White,
    primaryContainer = MintContainer,
    onPrimaryContainer = DeepPineText,
    secondary = AmberSecondary,
    onSecondary = Color.White,
    secondaryContainer = WarmGoldContainer,
    onSecondaryContainer = DeepAmberText,
    tertiary = VerdantTertiary,
    onTertiary = Color.White,
    tertiaryContainer = SageContainer,
    onTertiaryContainer = DeepSageText,
    background = AlabasterBackground,
    onBackground = CharcoalInk,
    surface = CrispSurface,
    onSurface = CharcoalInk,
    surfaceVariant = LimestoneSurfaceVariant,
    onSurfaceVariant = SlateMutedInk,
    surfaceContainerLow = WarmSurfaceLow,
    surfaceContainer = WarmSurfaceMid,
    surfaceContainerHigh = WarmSurfaceHigh,
    outline = StoneOutline,
    outlineVariant = StoneOutlineSubtle,
    error = ErrorCrimson,
    onError = Color.White,
)

private val DarkColorScheme = darkColorScheme(
    primary = ForestPrimaryDark,
    onPrimary = Color(0xFF0A291C),
    primaryContainer = ForestPrimary,
    onPrimaryContainer = MintContainer,
    secondary = AmberSecondaryDark,
    onSecondary = Color(0xFF2D1600),
    secondaryContainer = Color(0xFF4D2C00),
    onSecondaryContainer = WarmGoldContainer,
    tertiary = VerdantTertiaryDark,
    onTertiary = Color(0xFF052E1C),
    tertiaryContainer = Color(0xFF144530),
    onTertiaryContainer = SageContainer,
    background = NightPineBackground,
    onBackground = NightInk,
    surface = NightPineSurface,
    onSurface = NightInk,
    surfaceVariant = NightPineSurfaceVariant,
    onSurfaceVariant = NightMutedInk,
    outline = NightOutline,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
)

val TerraShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun TerraPlotsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = TerraShapes,
        content = content,
    )
}
