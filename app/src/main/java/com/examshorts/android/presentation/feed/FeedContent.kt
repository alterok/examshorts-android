package com.examshorts.android.presentation.feed

import android.content.res.Configuration
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.examshorts.android.core.theme.BgDeep
import com.examshorts.android.core.theme.ExamShortsTheme
import com.examshorts.android.core.theme.GlowBlue
import com.examshorts.android.core.theme.TextPrimary
import com.examshorts.android.domain.model.FeedFilters
import com.examshorts.android.domain.model.Question
import com.examshorts.android.domain.model.QuestionOption
import com.examshorts.android.presentation.common.PreviewData.sampleCatalog
import com.examshorts.android.presentation.common.PreviewData.sampleQuestions
import com.examshorts.android.presentation.feed.components.FeedPager
import com.examshorts.android.presentation.feed.components.FeedTopBar
import com.examshorts.android.presentation.feed.components.hints.SwipeHint
import com.examshorts.android.presentation.feed.components.states.FeedEmptyState
import com.examshorts.android.presentation.feed.components.states.FeedLoadingState
import kotlinx.coroutines.flow.flowOf


@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun FeedContent(
    state: FeedUiState,
    pagingItems: LazyPagingItems<Question>,
    onOpenFilters: () -> Unit,
    onRefresh: () -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
    onOptionSelected: (Long, QuestionOption) -> Unit,
) {
    val snackBarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.errorMessage) {
        val message = state.errorMessage ?: return@LaunchedEffect
        snackBarHostState.showSnackbar(message)
        onDismissError()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BgDeep),
    ) {
        // Ambient background glow
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {

                    val brush = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to GlowBlue.copy(alpha = 0.2f),
                            0.15f to GlowBlue.copy(alpha = 0.1f),
                            0.30f to BgDeep,

                            0.50f to Color.Black,

                            0.70f to BgDeep,
                            0.85f to GlowBlue.copy(alpha = 0.075f),
                            1.0f to GlowBlue.copy(alpha = 0.15f),
                        )
                    )

                    onDrawBehind {
                        drawRect(brush = brush)
                    }
                }
                .blur(60.dp)
        )

        Column(modifier = Modifier.fillMaxSize()) {
            FeedTopBar(
                onRefresh = onRefresh,
                onOpenFilters = onOpenFilters,
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                when {
                    pagingItems.loadState.refresh == LoadState.Loading || state.isLoading && pagingItems.itemCount == 0 -> {
                        FeedLoadingState()
                    }

                    pagingItems.itemSnapshotList.isEmpty() && !(state.isLoading)-> {
                        FeedEmptyState("No questions yet", "Try changing your filters or refresh.")
                    }

                    else -> {
                        FeedPager(
                            pagingItems = pagingItems,
                            state.selectedFilters,
                            onOptionSelected
                        )
                    }
                }

                SwipeHint(
                    modifier = Modifier
                        .padding(bottom = 28.dp)
                        .align(Alignment.BottomCenter)
                )
            }
        }

        // Snackbar
        SnackbarHost(
            hostState = snackBarHostState,
            modifier = Modifier.align(Alignment.BottomCenter),
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = colorScheme.error,
                contentColor = TextPrimary,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .padding(16.dp)
                    .padding(bottom = 48.dp),
            )
        }
    }
}


@Preview(
    showBackground = true,
    showSystemUi = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    device = "spec:width=411dp,height=891dp"
)
@Composable
fun FeedPreview() {
    val pagingItems = flowOf(
        PagingData.from(
            sampleQuestions,
            sourceLoadStates = LoadStates(
                refresh = LoadState.NotLoading(true),
                prepend = LoadState.NotLoading(true),
                append = LoadState.NotLoading(false)
            )
        )
    )
    ExamShortsTheme {
        FeedContent(
            state = FeedUiState(
                isLoading = false,
                selectedFilters = FeedFilters(
                    sampleCatalog.categories.map { it.id }.toSet(),
                    sampleCatalog.courses.map { it.id }.toSet(),
                    sampleCatalog.subjects.map { it.id }.toSet(),
                    sampleCatalog.topics.map { it.id }.toSet(),
                ),
                errorMessage = "ERROR!"
            ),
            pagingItems = pagingItems.collectAsLazyPagingItems(),
            onOpenFilters = {},
            onRefresh = {},
            onDismissError = {},
            modifier = Modifier.fillMaxSize(),
            onOptionSelected = { a, b -> }
        )
    }
}
