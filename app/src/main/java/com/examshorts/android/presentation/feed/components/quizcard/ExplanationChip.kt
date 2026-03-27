package com.examshorts.android.presentation.feed.components.quizcard

import android.util.Log
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.examshorts.android.core.theme.TextSecondary
import com.examshorts.android.presentation.common.components.shimmer
import com.examshorts.android.presentation.common.utils.thenIf


@Composable
fun ExplanationChip(text: String, accent: Color, correctSelection: Boolean) {

    var expanded by remember { mutableStateOf(!correctSelection) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.08f),
                        Color(0xFF0F1624).copy(alpha = 0.95f),
                    )
                )
            )
            .border(
                1.dp,
                accent.copy(if (expanded) 0.5f else 0.25f),
                RoundedCornerShape(16.dp),
            )
            .thenIf(!expanded) {
                shimmer(shimmerColor = accent)
            }
            .clickable { expanded = !expanded }
            .padding(14.dp)
            .animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(accent),
            )
            Text(
                text = "Explanation",
                color = accent,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 0.5.sp,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = if (expanded) "Hide" else "Show",
                color = TextSecondary,
                fontSize = 11.sp,
            )
        }

        var isOverflowing by remember { mutableStateOf(false) }
        if (expanded) {

            Text(
                text = text,
                color = TextSecondary,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                maxLines = if (isOverflowing) 1 else 5,
                onTextLayout = { result ->

                    if (!isOverflowing && result.didOverflowHeight) {
                        isOverflowing = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (isOverflowing) {
                            Modifier.basicMarquee(velocity = 45.dp)
                        } else Modifier
                    )
                    .animateContentSize(),
            )
        }
    }
}