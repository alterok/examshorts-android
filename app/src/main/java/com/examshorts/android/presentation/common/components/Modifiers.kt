package com.examshorts.android.presentation.common.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

fun Modifier.chipStyle(
    color: Color,
    shape: Shape
): Modifier = this
    .clip(shape)
    .background(color.copy(alpha = 0.67f))

fun Modifier.chipStyleBordered(
    color: Color,
    shape: Shape,
): Modifier = this
    .clip(shape)
    .background(color.copy(alpha = 0.15f))
    .border(1.dp, color.copy(alpha = 0.3f), shape)

