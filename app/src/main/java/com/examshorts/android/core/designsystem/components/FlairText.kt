package com.examshorts.android.core.designsystem.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import com.examshorts.android.core.designsystem.theme.AppTextStyles
import com.examshorts.android.core.utils.thenIf

@Composable
fun FlairText(
    text: String,
    color: Color,
    shape: Shape,
    border: Boolean,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = AppTextStyles.Flair,
    textColor: Color
) {
    FlairContainer(
        text,
        color,
        shape,
        border,
        modifier
    ) {
        Text(
            text = text.uppercase(),
            color = textColor,
            maxLines = 1,
            fontSize = textStyle.fontSize,
            fontWeight = textStyle.fontWeight,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun FlairContainer(
    text: String,
    color: Color,
    shape: Shape,
    border: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.(Color) -> Unit
) {
    Box(
        modifier = Modifier.Companion
            .thenIf(border) {
                chipStyleBordered(color, shape)
            }
            .thenIf(!border){
                chipStyle(color, shape)
            }
            .then(modifier),
        contentAlignment = Alignment.Center
    ) {
        content(color)
    }
}