package com.examshorts.android.presentation.feed.components.quizcard

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.examshorts.android.core.theme.AccentMint
import com.examshorts.android.core.theme.AccentRed
import com.examshorts.android.core.theme.ExamShortsTheme
import com.examshorts.android.core.theme.TextMuted
import com.examshorts.android.core.theme.TextPrimary
import com.examshorts.android.presentation.common.components.shimmer
import com.examshorts.android.presentation.common.utils.thenIf


enum class OptionState { Default, Selected, Correct, Wrong, Dimmed }

@Composable
fun OptionItem(
    label: String,
    text: String,
    state: OptionState,
    accent: Color,
    onClick: () -> Unit,
) {
    val animSpec = spring<Color>(dampingRatio = Spring.DampingRatioMediumBouncy)

    val bgColor by animateColorAsState(
        targetValue = when (state) {
            OptionState.Default -> Color(0xFF151E30)
            OptionState.Selected -> accent.copy(alpha = 0.15f)
            OptionState.Correct -> AccentMint.copy(alpha = 0.18f)
            OptionState.Wrong -> AccentRed.copy(alpha = 0.18f)
            OptionState.Dimmed -> Color(0xFF0F1624)
        },
        animationSpec = animSpec,
        label = "bg",
    )
    val borderColor by animateColorAsState(
        targetValue = when (state) {
            OptionState.Default -> Color(0xFF2A3550)
            OptionState.Selected -> accent.copy(alpha = 0.6f)
            OptionState.Correct -> AccentMint
            OptionState.Wrong -> AccentRed
            OptionState.Dimmed -> Color(0xFF1A2236)
        },
        animationSpec = animSpec,
        label = "border",
    )
    val textColor by animateColorAsState(
        targetValue = when (state) {
            OptionState.Default -> TextPrimary
            OptionState.Selected -> accent
            OptionState.Correct -> AccentMint
            OptionState.Wrong -> AccentRed
            OptionState.Dimmed -> TextMuted
        },
        animationSpec = animSpec,
        label = "text",
    )
    val labelBg by animateColorAsState(
        targetValue = when (state) {
            OptionState.Default -> Color(0xFF1E2A40)
            OptionState.Selected -> accent.copy(alpha = 0.25f)
            OptionState.Correct -> AccentMint.copy(alpha = 0.25f)
            OptionState.Wrong -> AccentRed.copy(alpha = 0.25f)
            OptionState.Dimmed -> Color(0xFF141D2E)
        },
        animationSpec = animSpec,
        label = "labelBg",
    )

    val scale by animateFloatAsState(
        targetValue = if (state == OptionState.Selected) 1.01f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "scale",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Label circle
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(labelBg),
            contentAlignment = Alignment.Center,
        ) {
            when (state) {
                OptionState.Correct ->
                    Icon(
                        Icons.Outlined.CheckCircle,
                        null,
                        tint = AccentMint,
                        modifier = Modifier.size(18.dp)
                    )

                OptionState.Wrong ->
                    Icon(
                        Icons.Outlined.Close,
                        null,
                        tint = AccentRed,
                        modifier = Modifier.size(18.dp)
                    )

                else ->
                    Text(
                        text = label,
                        color = textColor,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                    )
            }
        }

        Text(
            text = text,
            color = textColor,
            fontSize = 14.sp,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            fontWeight = if (state == OptionState.Correct || state == OptionState.Wrong)
                FontWeight.SemiBold else FontWeight.Normal,
            lineHeight = 20.sp,
            modifier = Modifier.weight(1f),
        )
    }
}

@Preview(showBackground = false, uiMode = UI_MODE_NIGHT_YES)
@Composable
fun PreviewOptionItem(){
    ExamShortsTheme {
        OptionItem(
            label = "A",
            text = "Question is here",
            state = OptionState.Selected,
            accent = Color.Magenta
        ) {

        }
    }
}