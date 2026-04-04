package com.examshorts.android.presentation.filters

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.sp
import com.examshorts.android.core.theme.ExamShortsTheme
import com.examshorts.android.core.theme.LocalGlowColors
import com.examshorts.android.core.theme.TextPrimary
import com.examshorts.android.domain.model.FeedFilters
import com.examshorts.android.presentation.common.PreviewData.sampleCatalog
import com.examshorts.android.presentation.common.components.states.EmptyState
import com.examshorts.android.presentation.filters.components.FilterChipItem


@Composable
fun FilterScreenContent(
    state: FilterUiState,
    onToggleCategory: (Long) -> Unit,
    onToggleCourse: (Long) -> Unit,
    onToggleSubject: (Long) -> Unit,
    onToggleTopic: (Long) -> Unit,
    onClearAll: () -> Unit,
    onBack: () -> Unit,
    onApply: () -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.errorMessage) {
        val message = state.errorMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        onDismissError()
    }

    val isCategorySelected = state.selectedFilters.categoryIds.isNotEmpty()
    val isCourseSelected = state.selectedFilters.courseIds.isNotEmpty()
    val canApply = state.selectedFilters.topicIds.isNotEmpty()
    val canClear = state.selectedFilters.hasAnySelection() && state.catalog.categories.isNotEmpty()
    val glowColors = LocalGlowColors.current.all.first()
    val background = colorScheme.background

    Box(
        modifier = modifier
            .fillMaxSize(),
    ) {

        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val brush = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to glowColors.copy(alpha = 0.2f),
                            0.15f to glowColors.copy(alpha = 0.1f),
                            0.30f to background,

                            0.50f to Color.Black,

                            0.70f to background,
                            0.85f to glowColors.copy(alpha = 0.075f),
                            1.0f to glowColors.copy(alpha = 0.15f),
                        )
                    )

                    onDrawBehind {
                        drawRect(brush = brush)
                    }
                }
                .blur(60.dp)
        )

        Column(modifier = Modifier.fillMaxSize()) {

            FilterTopBar(
                canClear = canClear,
                canApply = canApply,
                onBack = onBack,
                onClearAll = onClearAll,
                onApply = onApply,
            )

            if (state.catalog.categories.isEmpty()) {
                EmptyState("No filters available", "Check internet and try again later.")
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(0.dp),
                ) {
                    Spacer(Modifier.height(8.dp))

                    // Category
                    CategoryCardSection(
                        stepNumber = 1,
                        title = "Category",
                        items = state.catalog.categories.map { FilterChipItem(it.id, it.name) },
                        selectedIds = state.selectedFilters.categoryIds,
                        onToggle = onToggleCategory,
                    )

                    // Course (animated appearance)
                    AnimatedVisibility(
                        visible = isCategorySelected,
                        enter = fadeIn(tween(300)) + expandVertically(
                            tween(
                                350,
                                easing = EaseOutCubic
                            )
                        ),
                        exit = fadeOut(tween(200)) + shrinkVertically(tween(250)),
                    ) {
                        CourseCardSection(
                            stepNumber = 2,
                            heading = "Course",
                            items = state.catalog.courses
                                .filter { it.categoryId in state.selectedFilters.categoryIds }
                                .map {
                                    FilterChipItem(
                                        it.id,
                                        it.name,
                                        state.catalog.categories.firstOrNull { a -> it.categoryId == a.id }?.name
                                    )
                                },
                            selectedIds = state.selectedFilters.courseIds,
                            onToggle = onToggleCourse,
                        )
                    }

                    // Subjects & Topics (animated appearance)
                    AnimatedVisibility(
                        visible = isCourseSelected,
                        enter = fadeIn(tween(300)) + expandVertically(
                            tween(
                                400,
                                easing = EaseOutCubic
                            )
                        ),
                        exit = fadeOut(tween(200)) + shrinkVertically(tween(250)),
                    ) {
                        SubjectTopicSection(
                            selectedFilters = state.selectedFilters,
                            courses = state.catalog.courses,
                            subjects = state.catalog.subjects
                                .filter { it.courseId in state.selectedFilters.courseIds },
                            allTopics = state.catalog.topics,
                            selectedTopicIds = state.selectedFilters.topicIds,
                            onToggleTopic = onToggleTopic,
                        )
                    }
                }
            }

            // ── Apply / Clear bottom bar ──────────────────────────────────────
            BottomActionBar(
                canClear = canClear,
                canApply = canApply,
                selectedCount = state.selectedFilters.topicIds.size,
                onClearAll = onClearAll,
                onApply = onApply,
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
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

        // Loading overlay
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(background.copy(alpha = 0.88f)),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    CircularProgressIndicator(
                        color = colorScheme.primaryContainer,
                        strokeWidth = 2.dp
                    )
                    Text("Loading filters…", color = colorScheme.onSurfaceVariant, fontSize = 13.sp)
                }
            }
        }
    }
}



@Preview(showBackground = true, heightDp = 900, uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun FilterScreenContentPreview() {
    ExamShortsTheme {
        FilterScreenContent(
            state = FilterUiState(
                isLoading = false,
                catalog = sampleCatalog,
                selectedFilters = FeedFilters(
                    categoryIds = setOf(1),
                    courseIds = setOf(101),
                )
            ),
            onToggleCategory = {},
            onToggleCourse = {},
            onToggleSubject = {},
            onToggleTopic = {},
            onClearAll = {},
            onBack = {},
            onApply = {},
            onDismissError = {},
        )
    }
}