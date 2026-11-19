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
    primary = JudicialNavy,
    onPrimary = Color.White,
    primaryContainer = JudicialNavyContainer,
    onPrimaryContainer = Color.White,
    secondary = AntiqueGold,
    onSecondary = JudicialNavyDark,
    secondaryContainer = AntiqueGoldContainer,
    onSecondaryContainer = JudicialNavyDark,
    tertiary = AntiqueGold,
    onTertiary = JudicialNavyDark,
    background = ParchmentBackground,
    onBackground = SlateInk,
    surface = CrispSurface,
    onSurface = SlateInk,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = SlateMuted,
    outline = SubtleOutline,
    error = CrimsonAlert,
    onError = Color.White,
    errorContainer = CrimsonAlertLight,
    onErrorContainer = CrimsonAlert
)

private val DarkColorScheme = darkColorScheme(
    primary = AntiqueGoldBright,
    onPrimary = JudicialNavyDark,
    primaryContainer = JudicialNavyContainer,
    onPrimaryContainer = AntiqueGoldBright,
    secondary = AntiqueGold,
    onSecondary = JudicialNavyDark,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = AntiqueGoldBright,
    tertiary = AntiqueGoldBright,
    onTertiary = JudicialNavyDark,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceMuted,
    outline = DarkOutline,
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF450A0A)
)

private val LexIAShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun LexIAParaguayTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = LexIATypography,
        shapes = LexIAShapes,
        content = content
    )
}
