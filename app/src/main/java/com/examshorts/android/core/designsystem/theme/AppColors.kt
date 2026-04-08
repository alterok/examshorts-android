package com.examshorts.android.core.designsystem.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color


class AppColors(
    val all: List<Color>
)

val LocalGlowColors = staticCompositionLocalOf {
    AppColors(
        listOf(
            GlowBlue,
            GlowMint,
            AccentAmber,
            AccentCoral,
            AccentSky
        )
    )
}