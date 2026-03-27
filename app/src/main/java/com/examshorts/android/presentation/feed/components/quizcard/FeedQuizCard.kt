package com.examshorts.android.presentation.feed.components.quizcard

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.examshorts.android.core.theme.AccentAmber
import com.examshorts.android.core.theme.AccentCitric
import com.examshorts.android.core.theme.AccentElectric
import com.examshorts.android.core.theme.BgCard
import com.examshorts.android.core.theme.TextPrimary
import com.examshorts.android.domain.model.Question
import com.examshorts.android.domain.model.QuestionOption
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs


@Composable
fun FeedQuizCard(
    question: Question,
    pageIndex: Int,
    pageOffset: Float,
    modifier: Modifier = Modifier,
    onOptionSelected: (Long, QuestionOption) -> Unit
) {
    val selectedOptionId = question.attempt?.selectedOptionId
    var isRevealed by remember(question.questionId) { mutableStateOf(question.attempt != null) }

    val scope = rememberCoroutineScope()

    // Card entrance animation
    val scale by animateFloatAsState(
        targetValue = if (pageOffset == 0f) 1f else 0.95f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "card_scale",
    )
    val alpha by animateFloatAsState(
        targetValue = 1f - abs(pageOffset) * 0.4f,
        label = "card_alpha",
    )

    val accentColors =
        listOf(AccentElectric, AccentCitric, AccentAmber, Color(0xFFAB7FF8))
    val accent = accentColors[pageIndex % accentColors.size]

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
            }
            .padding(horizontal = 16.dp, vertical = 16.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(BgCard)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.4f),
                        Color(0xFF2A3550).copy(alpha = 0.6f),
                        Color.Transparent,
                    )
                ),
                shape = RoundedCornerShape(28.dp),
            )
            .animateContentSize(),
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.Top,
        ) {

            QuizHeader(
                questionNumber = pageIndex + 1,
                subject = question.courseName?.plus(" • ${question.subjectName}") ?: "General",
                difficulty = question.difficulty,
                accent = accent,
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = question.text,
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 25.sp,
                maxLines = 7,
                letterSpacing = (-0.2).sp,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(16.dp))

            //options
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                question.options.forEachIndexed { idx, option ->
                    OptionItem(
                        label = ('A' + idx).toString(),
                        text = option.text,
                        state = when {
                            !isRevealed && selectedOptionId == option.id -> OptionState.Selected
                            !isRevealed -> OptionState.Default
                            option.isCorrect -> OptionState.Correct
                            selectedOptionId == option.id -> OptionState.Wrong
                            else -> OptionState.Dimmed
                        },
                        accent = accent,
                        onClick = {
                            if (!isRevealed) {
                                onOptionSelected(question.questionId, option)
                                scope.launch {
                                    delay(200)
                                    isRevealed = true
                                }
                            }
                        },
                    )
                }
            }


            if (isRevealed) {
                Spacer(Modifier.height(20.dp))

                ExplanationChip(
                    text = question.explanation,
                    accent = accent,
                    correctSelection = question.attempt?.isCorrect ?: false
                )
            }
        }
    }
}
