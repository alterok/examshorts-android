package com.examshorts.app.presentation.feed

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems
import com.examshorts.app.domain.model.FeedFilters
import com.examshorts.app.domain.model.Question
import com.examshorts.app.domain.model.Reaction
import com.examshorts.app.presentation.feed.components.OptionCard
import kotlinx.coroutines.delay
import kotlin.math.max

private const val TAG = "FeedScreen"
@Composable
fun FeedScreen(
    categoryId: Long?,
    courseId: Long?,
    subjectId: Long?,
    topicId: Long?,
    viewModel: FeedViewModel = hiltViewModel(),
) {
    LaunchedEffect(categoryId, courseId, subjectId, topicId) {
        viewModel.init(
            FeedFilters(
                categoryId = categoryId,
                courseId = courseId,
                subjectId = subjectId,
                topicId = topicId,
            ),
        )
    }

    val pagingFlow by viewModel.pagingFlow.collectAsState()

    val items = pagingFlow?.collectAsLazyPagingItems()

    val state by viewModel.state.collectAsState()

    val ui = state


    Scaffold { padding ->
        if (pagingFlow == null || items == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            val pagerState = rememberPagerState { max(items.itemCount, 1) }

            VerticalPager(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                state = pagerState,
                contentPadding = PaddingValues(vertical = 16.dp),
                pageSpacing = 16.dp,
            ) { page ->
                val q = if(items.itemCount == 0) null else items[page]
                if (q == null) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    val answered = ui.answered[q.questionId]
                    val reaction = ui.reactions[q.questionId]
                    QuestionCard(
                        question = q,
                        answered = answered,
                        reaction = reaction,
                        onOptionSelected = { optionId ->
                            viewModel.onIntent(FeedIntent.OptionSelected(question = q, optionId = optionId))
                        },
                        onReaction = { r ->
                            viewModel.onIntent(FeedIntent.React(questionId = q.questionId, reaction = r))
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun QuestionCard(
    question: Question,
    answered: AnsweredUiState?,
    reaction: Reaction?,
    onOptionSelected: (Long) -> Unit,
    onReaction: (Reaction) -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "🔥 ${mockAccuracy(question.questionId)}% got this right",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.tertiary,
                fontWeight = FontWeight.SemiBold,
            )

            Text(
                text = question.text,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
            )

            question.options.forEach { option ->
                OptionCard(
                    optionText = option.text,
                    enabled = answered == null,
                    isSelected = answered?.selectedOptionId == option.id,
                    isCorrect = option.isCorrect,
                    showResult = answered != null,
                    onClick = { onOptionSelected(option.id) },
                )
            }

            AnimatedVisibility(
                visible = answered != null,
                enter = fadeIn() + expandVertically(animationSpec = spring(stiffness = 500f)),
                exit = fadeOut() + shrinkVertically(animationSpec = spring(stiffness = 500f)),
            ) {
                ExplanationSection(explanation = question.explanation)
            }

            ReactionRow(
                current = reaction,
                onLike = { onReaction(Reaction.LIKE) },
                onDislike = { onReaction(Reaction.DISLIKE) },
            )
        }
    }
}

@Composable
private fun ExplanationSection(
    explanation: String,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Explanation",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(text = explanation, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun ReactionRow(
    current: Reaction?,
    onLike: () -> Unit,
    onDislike: () -> Unit,
) {
    Column {
        Text(text = "Reaction", style = MaterialTheme.typography.labelLarge)
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = onLike,
                enabled = current != Reaction.LIKE,
            ) {
                Text(if (current == Reaction.LIKE) "Liked" else "Like")
            }
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = onDislike,
                enabled = current != Reaction.DISLIKE,
            ) {
                Text(if (current == Reaction.DISLIKE) "Disliked" else "Dislike")
            }
        }
    }
}

private fun mockAccuracy(seed: Long): Int = (20 + (seed % 61)).toInt()

