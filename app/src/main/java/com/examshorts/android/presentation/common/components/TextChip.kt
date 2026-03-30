package com.examshorts.android.presentation.common.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun TextChip(
    text: String,
    modifier: Modifier = Modifier,
    textColor: Color = colorScheme.onSurface,
    borderStroke: Dp = 0.dp,
    borderColor: Color = Color.Transparent,
    containerColor: Color = colorScheme.surface,
    shape: Shape = RoundedCornerShape(50),
    onClick: () -> Unit = {},
    enabled: Boolean = true
) {
    ShimmerTextChip(
        modifier = modifier,
        text = text,
        textColor = textColor,
        borderStroke = borderStroke,
        borderColor = borderColor,
        containerColor = containerColor,
        shape = shape,
        shimmerColor = Color.Transparent,
        onClick = onClick,
        enabled = enabled
    )
}