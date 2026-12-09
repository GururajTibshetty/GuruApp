package com.guruapp.os.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val GuruDarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = DeepBlack,
    primaryContainer = GoldContainerDark,
    onPrimaryContainer = GoldLight,
    secondary = EmeraldGreen,
    onSecondary = DeepBlack,
    secondaryContainer = EmeraldContainerDark,
    onSecondaryContainer = EmeraldGreen,
    tertiary = AccentBlue,
    onTertiary = DeepBlack,
    background = DeepBlack,
    onBackground = TextPrimaryDark,
    surface = DarkNavy,
    onSurface = TextPrimaryDark,
    surfaceVariant = CardNavy,
    onSurfaceVariant = TextSecondaryDark,
    outline = CardBorderDark,
    error = AccentRed,
    onError = Color.White
)

private val GuruLightColorScheme = lightColorScheme(
    primary = GoldDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFEF3C7),
    onPrimaryContainer = Color(0xFF78350F),
    secondary = EmeraldDark,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCFCE7),
    onSecondaryContainer = Color(0xFF14532D),
    tertiary = AccentBlue,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = TextPrimaryLight,
    surface = LightSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = Color(0xFFEFF3F8),
    onSurfaceVariant = TextSecondaryLight,
    outline = LightCardBorder,
    error = AccentRed,
    onError = Color.White
)

@Composable
fun GuruAppTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) GuruDarkColorScheme else GuruLightColorScheme
    MaterialTheme(
        colorScheme = colors,
        typography = GuruTypography,
        content = content
    )
}
