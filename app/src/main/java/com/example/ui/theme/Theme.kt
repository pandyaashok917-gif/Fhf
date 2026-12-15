package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ArcadeDarkColorScheme = darkColorScheme(
    primary = SaffronGold,
    onPrimary = MidnightNavy,
    primaryContainer = DeepAmber,
    onPrimaryContainer = WarmGoldLight,
    secondary = ShunyaTeal,
    onSecondary = MidnightNavy,
    secondaryContainer = Color(0xFF0A3A35),
    onSecondaryContainer = Color(0xFF7BF6E6),
    tertiary = ChaukdiCoral,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF4B1418),
    onTertiaryContainer = Color(0xFFFFB3B6),
    background = MidnightNavy,
    onBackground = TextPrimaryDark,
    surface = DeepSlate,
    onSurface = TextPrimaryDark,
    surfaceVariant = ElevatedSlate,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLowest = MidnightNavy,
    surfaceContainerLow = DeepSlate,
    surfaceContainer = ElevatedSlate,
    surfaceContainerHigh = Color(0xFF253454),
    surfaceContainerHighest = Color(0xFF2E3F66),
    outline = SubtleBorder,
    outlineVariant = Color(0xFF23304D),
    error = Color(0xFFFF6B6B),
    onError = Color.White
)

private val ArcadeLightColorScheme = lightColorScheme(
    primary = IndigoAccent,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDE3FF),
    onPrimaryContainer = Color(0xFF0E1D6B),
    secondary = Color(0xFF009D8A),
    onSecondary = Color.White,
    tertiary = Color(0xFFE03E44),
    onTertiary = Color.White,
    background = WarmIvory,
    onBackground = TextPrimaryLight,
    surface = CrispWhite,
    onSurface = TextPrimaryLight,
    surfaceVariant = SoftSlateLight,
    onSurfaceVariant = TextSecondaryLight,
    outline = Color(0xFFD0D8E8)
)

val ShunyaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun ShunyaChaukdiTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ArcadeDarkColorScheme else ArcadeLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ShunyaTypography,
        shapes = ShunyaShapes,
        content = content
    )
}
