package com.examshorts.android.presentation.filters

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.examshorts.android.core.theme.ExamShortsTheme
import com.examshorts.android.domain.model.FeedFilters
import com.examshorts.android.presentation.components.PreviewData
import com.examshorts.android.presentation.filters.components.FilterChipItem
import com.examshorts.android.presentation.filters.components.FilterChipSection

@Composable
fun FilterScreen(
    onBack: () -> Unit,
    onApplyFilters: (FeedFilters) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FilterViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    FilterScreenContent(
        state = uiState,
        onToggleCategory = viewModel::toggleCategory,
        onToggleCourse = viewModel::toggleCourse,
        onToggleSubject = viewModel::toggleSubject,
        onToggleTopic = viewModel::toggleTopic,
        onClearAll = viewModel::clearAll,
        onBack = onBack,
        onApply = { onApplyFilters(viewModel.buildFilters()) },
        onDismissError = viewModel::clearError,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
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

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Filters",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Text("<--")
                    }
                },
                actions = {
                    TextButton(
                        onClick = onClearAll,
                        enabled = state.selectedFilters.hasAnySelection()
                    ) {
                        Text("Clear")
                    }

                    TextButton(
                        onClick = onApply,
                        enabled = state.selectedFilters.topicIds.isNotEmpty()
                    ) {
                        Text("Apply")
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { contentPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {

                FilterChipSection(
                    title = "Category",
                    items = state.catalog.categories.map { FilterChipItem(it.id, it.name) },
                    selectedIds = state.selectedFilters.categoryIds,
                    onToggle = onToggleCategory,
                )

                val isCategorySelected = state.selectedFilters.categoryIds.isNotEmpty()
                val isCourseSelected = state.selectedFilters.courseIds.isNotEmpty()
                val isSubjectSelected = state.selectedFilters.subjectIds.isNotEmpty()

                if (isCategorySelected)
                    FilterChipSection(
                        title = "Course",
                        items = state.catalog.courses.filter { it.categoryId in state.selectedFilters.categoryIds }
                            .map { FilterChipItem(it.id, it.name) },
                        selectedIds = state.selectedFilters.courseIds,
                        onToggle = onToggleCourse,
                    )

                if (isCourseSelected)
                    FilterChipSection(
                        title = "Subject",
                        items = state.catalog.subjects.filter { it.courseId in state.selectedFilters.courseIds }
                            .map { FilterChipItem(it.id, it.name) },
                        selectedIds = state.selectedFilters.subjectIds,
                        onToggle = onToggleSubject,
                    )

                if (isSubjectSelected)
                    FilterChipSection(
                        title = "Topic",
                        items = state.catalog.topics.filter { it.subjectId in state.selectedFilters.subjectIds}
                            .map { FilterChipItem(it.id, it.name) },
                        selectedIds = state.selectedFilters.topicIds,
                        onToggle = onToggleTopic,
                    )
            }

            if (state.isLoading) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(0.85f))
                ) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun FilterScreenContentPreview() {
    ExamShortsTheme {
        FilterScreenContent(
            state = FilterUiState(
                isLoading = false,
                catalog = PreviewData.sampleCatalog,
                selectedFilters = FeedFilters.Empty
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
