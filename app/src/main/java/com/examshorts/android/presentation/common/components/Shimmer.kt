package com.examshorts.android.presentation.common.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode

@Composable
fun Modifier.shimmer(
    shimmerColor: Color = Color.White.copy(alpha = 0.5f),
    durationMillis: Int = 2000
): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "premium_shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_translation"
    )

    this.drawWithContent {

        drawContent()


        val width = size.width / 2f
        val height = size.height

        val xOffset = (3f * size.width * translateAnim) - size.width

        val brush = Brush.linearGradient(
            colors = listOf(
                Color.Transparent,
                shimmerColor.copy(alpha = 0.15f),
                shimmerColor.copy(alpha = 0.5f),
                shimmerColor.copy(alpha = 0.15f),
                Color.Transparent
            ),
            start = Offset(xOffset, 0f),
            end = Offset(xOffset + width, height),
            tileMode = TileMode.Clamp
        )

        drawRect(brush = brush)
    }
}