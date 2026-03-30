package com.examshorts.android.presentation.common.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.examshorts.android.presentation.common.utils.thenIf

@Composable
fun ShimmerTextChip(
    text: String,
    modifier: Modifier = Modifier,
    textColor: Color = colorScheme.onSurfaceVariant,
    borderStroke: Dp = 2.dp,
    borderColor: Color = Color.White,
    containerColor: Color = Color.White.copy(alpha = 0.15f),
    shape: Shape = RoundedCornerShape(50),
    shimmerColor: Color = Color.White.copy(0.5f),
    onClick: () -> Unit = {},
    enabled: Boolean = true
) {
    Box(
        modifier = modifier
            .clip(shape)
            .thenIf(borderColor != Color.Transparent && borderStroke != 0.dp) {
                border(
                    width = borderStroke,
                    color = borderColor,
                    shape = shape
                )
            }
            .thenIf(shimmerColor != Color.Transparent) {
                shimmer(shimmerColor = shimmerColor)
            }
            .background(containerColor)
            .clickable(onClick = onClick, enabled = enabled)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelMedium,
            color = textColor
        )
    }
}
