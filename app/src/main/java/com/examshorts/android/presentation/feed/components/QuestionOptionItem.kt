package com.examshorts.android.presentation.feed.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.examshorts.android.core.theme.ExamShortsTheme

@Composable
fun QuestionOptionItem(
    label: String,
    text: String,
    isSelected: Boolean,
    isCorrect: Boolean,
    revealAnswer: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cardColors = when {
        !revealAnswer -> CardDefaults.cardColors()
        isCorrect -> CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        )

        isSelected -> CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
        )

        else -> CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = !revealAnswer, onClick = onClick),
        colors = cardColors,
    ) {
        Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Text(
                text = "$label. ",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun QuestionOptionItemPreview() {
    ExamShortsTheme {
        QuestionOptionItem(
            label = "A",
            text = "Queue",
            isSelected = true,
            isCorrect = true,
            revealAnswer = true,
            onClick = {},
        )
    }
}
