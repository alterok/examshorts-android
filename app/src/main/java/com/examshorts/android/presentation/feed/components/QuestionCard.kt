package com.examshorts.android.presentation.feed.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.examshorts.android.core.theme.ExamShortsTheme
import com.examshorts.android.domain.model.Question
import com.examshorts.android.presentation.components.PreviewData

@Composable
fun QuestionCard(
    question: Question,
    modifier: Modifier = Modifier,
) {
    var selectedOptionId by rememberSaveable(question.questionId) { mutableStateOf<Long?>(null) }

    Card(
        modifier = modifier.fillMaxSize(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = question.difficulty.name,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )

            Text(
                text = question.text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )

            Spacer(modifier = Modifier.height(2.dp))

            question.options.forEachIndexed { index, option ->
                QuestionOptionItem(
                    label = ('A' + index).toString(),
                    text = option.text,
                    isSelected = selectedOptionId == option.id,
                    isCorrect = option.isCorrect,
                    revealAnswer = selectedOptionId != null,
                    onClick = { selectedOptionId = option.id },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            AnimatedVisibility(visible = selectedOptionId != null) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    ),
                ) {
                    Text(
                        text = question.explanation,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 760)
@Composable
private fun QuestionCardPreview() {
    ExamShortsTheme {
        QuestionCard(
            question = PreviewData.sampleQuestions.first(),
        )
    }
}
