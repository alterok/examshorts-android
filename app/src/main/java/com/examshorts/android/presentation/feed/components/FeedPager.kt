package com.examshorts.android.presentation.feed.components

import android.util.Log
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems
import com.examshorts.android.domain.model.FeedFilters
import com.examshorts.android.domain.model.Question
import com.examshorts.android.domain.model.QuestionOption
import com.examshorts.android.presentation.feed.components.quizcard.FeedQuizCard


@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FeedPager(
    pagingItems: LazyPagingItems<Question>,
    selectedFilters: FeedFilters,
    onOptionSelected: (Long, QuestionOption) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { pagingItems.itemCount })

    var lastFiltersHashCode by rememberSaveable { mutableStateOf<Int?>(null) }

    LaunchedEffect(selectedFilters) {

        if (lastFiltersHashCode != selectedFilters.hashCode()) {
            pagerState.scrollToPage(0)
            lastFiltersHashCode = selectedFilters.hashCode()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        VerticalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            pageSpacing = 0.dp,
            beyondViewportPageCount = 2,
        ) { pageIndex ->
            val pageOffset = (
                    (pagerState.currentPage - pageIndex) +
                            pagerState.currentPageOffsetFraction
                    ).coerceIn(-1f, 1f)

            pagingItems[pageIndex]?.let { question ->
                FeedQuizCard(
                    question = question,
                    pageIndex = pageIndex,
                    pageOffset = pageOffset,
                    modifier = Modifier
                        .fillMaxWidth(),
                    onOptionSelected = onOptionSelected
                )
            }
        }
    }
}