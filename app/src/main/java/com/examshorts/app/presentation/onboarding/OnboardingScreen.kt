package com.examshorts.app.presentation.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.examshorts.app.domain.model.FeedFilters

@Composable
fun OnboardingScreen(
    onContinue: (FeedFilters) -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold { padding ->
        OnboardingContent(
            padding = padding,
            state = state,
            onIntent = viewModel::onIntent,
            onContinue = onContinue,
        )
    }
}

@Composable
private fun OnboardingContent(
    padding: PaddingValues,
    state: OnboardingUiState,
    onIntent: (OnboardingIntent) -> Unit,
    onContinue: (FeedFilters) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = "Personalize your feed",
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = "Pick what you’re studying — you can change this anytime.",
            style = MaterialTheme.typography.bodyMedium,
        )

        FilterDropdown(
            label = "Category",
            selectedLabel = state.categories.firstOrNull { it.id == state.selectedCategoryId }?.name,
            options = state.categories.map { it.id to it.name },
            enabled = state.categories.isNotEmpty(),
            onSelected = { onIntent(OnboardingIntent.CategorySelected(it)) },
        )
        FilterDropdown(
            label = "Course",
            selectedLabel = state.courses.firstOrNull { it.id == state.selectedCourseId }?.name,
            options = state.courses.map { it.id to it.name },
            enabled = state.selectedCategoryId != null && state.courses.isNotEmpty(),
            onSelected = { onIntent(OnboardingIntent.CourseSelected(it)) },
        )
        FilterDropdown(
            label = "Subject",
            selectedLabel = state.subjects.firstOrNull { it.id == state.selectedSubjectId }?.name,
            options = state.subjects.map { it.id to it.name },
            enabled = state.selectedCourseId != null && state.subjects.isNotEmpty(),
            onSelected = { onIntent(OnboardingIntent.SubjectSelected(it)) },
        )
        FilterDropdown(
            label = "Topic",
            selectedLabel = state.topics.firstOrNull { it.id == state.selectedTopicId }?.name,
            options = state.topics.map { it.id to it.name },
            enabled = state.selectedSubjectId != null && state.topics.isNotEmpty(),
            onSelected = { onIntent(OnboardingIntent.TopicSelected(it)) },
        )

        state.errorMessage?.let { Text(text = it, color = MaterialTheme.colorScheme.error) }

        Button(
            onClick = { onContinue(state.filters) },
            enabled = state.selectedCategoryId != null,
        ) {
            Text("Continue")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterDropdown(
    label: String,
    selectedLabel: String?,
    options: List<Pair<Long, String>>,
    enabled: Boolean,
    onSelected: (Long) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { if (enabled) expanded = !expanded },
    ) {
        TextField(
            modifier = Modifier.menuAnchor(type = MenuAnchorType.PrimaryNotEditable, enabled = enabled),
            value = selectedLabel ?: "",
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = ExposedDropdownMenuDefaults.textFieldColors(),
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { (id, name) ->
                androidx.compose.material3.DropdownMenuItem(
                    text = { Text(name) },
                    onClick = {
                        expanded = false
                        onSelected(id)
                    },
                )
            }
        }
    }
}

