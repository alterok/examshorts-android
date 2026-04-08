package com.examshorts.android.feature.filter.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.examshorts.android.core.designsystem.theme.ExamShortsTheme

@Composable
internal fun FilterChipSection(
    title: String,
    items: List<FilterChipItem>,
    selectedIds: Set<Long>,
    onToggle: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items.forEach { item ->
                FilterChip(
                    selected = item.id in selectedIds,
                    onClick = { onToggle(item.id) },
                    label = { Text(item.title) },
                )
            }
        }
    }
}

internal data class FilterChipItem(
    val id: Long,
    val title: String,
    val subTitle: String? = null
)

@Preview(showBackground = true, uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun FilterChipSectionPreview() {
    ExamShortsTheme {
        FilterChipSection(
            title = "Subjects",
            items = listOf(
                FilterChipItem(id = 1, title = "Data Structures"),
                FilterChipItem(id = 2, title = "Operating Systems"),
                FilterChipItem(id = 3, title = "Databases"),
            ),
            selectedIds = setOf(1, 3),
            onToggle = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}
