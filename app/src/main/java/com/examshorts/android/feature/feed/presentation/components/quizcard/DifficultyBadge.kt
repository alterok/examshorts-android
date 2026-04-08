package com.examshorts.android.feature.feed.presentation.components.quizcard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.examshorts.android.core.designsystem.theme.AccentAmber
import com.examshorts.android.core.designsystem.theme.AccentMint
import com.examshorts.android.core.designsystem.theme.AccentRed
import com.examshorts.android.feature.feed.domain.model.Difficulty

internal data class DifficultyUi(
    val label: String,
    val color: Color
)

internal fun Difficulty.toUi(): DifficultyUi = when (this) {
    Difficulty.EASY -> DifficultyUi("Easy", AccentMint)
    Difficulty.MEDIUM -> DifficultyUi("Med", AccentAmber)
    Difficulty.HARD -> DifficultyUi("Hard", AccentRed)
}

@Composable
internal fun DifficultyBadge(difficultyUi: DifficultyUi) {
    val color = difficultyUi.color
    val label = difficultyUi.label

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.15f))
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color.copy(0.85f))
        )
        Text(
            text = label.uppercase(),
            color = color.copy(0.85f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}
