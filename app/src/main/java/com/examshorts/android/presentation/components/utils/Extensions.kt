package com.examshorts.android.presentation.components.utils

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.graphics.ColorUtils
import kotlin.math.abs

fun Modifier.thenIf(flag: Boolean, then: Modifier.() -> Modifier): Modifier {
    return if (flag)
        then()
    else
        this
}

fun neonColor(seed: Int): Color {
    val hsl = FloatArray(3)

    val hue = (seed * 137.508f) % 360f

    val saturation = 0.85f
    val lightness = 0.60f

    hsl[0] = abs(hue)
    hsl[1] = saturation
    hsl[2] = lightness

    return Color(ColorUtils.HSLToColor(hsl))
}