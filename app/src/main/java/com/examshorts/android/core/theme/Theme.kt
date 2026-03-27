package com.examshorts.android.core.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DarkColors = ColorScheme(

    primary = AccentElectric,
    onPrimary = Color.White,
    primaryContainer = AccentBlue.copy(alpha = 0.25f),
    onPrimaryContainer = TextPrimary,
    inversePrimary = AccentSky,

    secondary = AccentMint,
    onSecondary = Color.Black,
    secondaryContainer = AccentMint.copy(alpha = 0.25f),
    onSecondaryContainer = TextPrimary,

    tertiary = AccentViolet,
    onTertiary = Color.White,
    tertiaryContainer = AccentViolet.copy(alpha = 0.25f),
    onTertiaryContainer = TextPrimary,

    background = BgDeep,
    onBackground = TextPrimary,

    surface = BgCard,
    onSurface = TextPrimary,

    surfaceVariant = BgCardAlt,
    onSurfaceVariant = TextSecondary,

    surfaceTint = AccentElectric,

    inverseSurface = Color(0xFFE6ECFF),
    inverseOnSurface = BgDeep,

    error = AccentRed,
    onError = Color.White,
    errorContainer = AccentRed.copy(alpha = 0.25f),
    onErrorContainer = TextPrimary,

    outline = Border,
    outlineVariant = Border.copy(alpha = 0.5f),

    scrim = Color.Black.copy(alpha = 0.6f),

    surfaceBright = BgCardAlt,
    surfaceDim = BgSection,

    surfaceContainer = BgCard,
    surfaceContainerHigh = SurfaceOverlay,
    surfaceContainerHighest = Color(0xFF222C44),

    surfaceContainerLow = BgSection,
    surfaceContainerLowest = BgDeep
)

val shapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)


object AppTextStyles {

    val Flair = TextStyle(
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.5.sp
    )

    val Body = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal
    )

    val Title = TextStyle(
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold
    )
}

@Composable
fun ExamShortsTheme(
    content: @Composable () -> Unit,
) {
    val colorScheme = DarkColors
    val glowColors = AppColors(
        listOf(
            GlowBlue,
            GlowMint,
            AccentAmber,
            AccentCoral,
            AccentSky
        )
    )

    CompositionLocalProvider(
        LocalGlowColors provides glowColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content,
            shapes = shapes
        )
    }
}


