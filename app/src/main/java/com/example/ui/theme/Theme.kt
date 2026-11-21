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
    primary = NavyPrimary,
    onPrimary = PureWhite,
    primaryContainer = ChromeSilverLight,
    onPrimaryContainer = NavyPrimary,
    secondary = NavySecondary,
    onSecondary = PureWhite,
    secondaryContainer = ChromeSilver,
    onSecondaryContainer = NavyPrimary,
    tertiary = ChromeAccent,
    onTertiary = PureWhite,
    background = LightScaffoldBackground,
    onBackground = NavyPrimary,
    surface = PureWhite,
    onSurface = NavyPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = NavySecondary,
    outline = ChromeAccent,
    error = StatusUrgent,
    onError = PureWhite,
    errorContainer = AlertRedBg,
    onErrorContainer = AlertRedDeep
)

private val DarkColorScheme = darkColorScheme(
    primary = ChromeSilverBright,
    onPrimary = NavyPrimary,
    primaryContainer = NavyDarkSurfaceVariant,
    onPrimaryContainer = ChromeSilverBright,
    secondary = ChromeBlueAccent,
    onSecondary = NavyDarkBackground,
    secondaryContainer = NavySecondary,
    onSecondaryContainer = PureWhite,
    tertiary = ChromeAccent,
    onTertiary = PureWhite,
    background = NavyDarkBackground,
    onBackground = ChromeSilverBright,
    surface = NavyDarkSurface,
    onSurface = ChromeSilverBright,
    surfaceVariant = NavyDarkSurfaceVariant,
    onSurfaceVariant = ChromeSilver,
    outline = ChromeAccent,
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF450A0A),
    onErrorContainer = Color(0xFFFEE2E2)
)

private val LexiaPyShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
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
        shapes = LexiaPyShapes,
        content = content
    )
}
