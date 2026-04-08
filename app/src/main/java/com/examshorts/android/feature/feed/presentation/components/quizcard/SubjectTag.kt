package com.examshorts.android.feature.feed.presentation.components.quizcard

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.examshorts.android.core.designsystem.theme.ExamShortsTheme
import com.examshorts.android.core.designsystem.theme.shapes
import com.examshorts.android.core.designsystem.components.FlairText


@Composable
fun SubjectTag(label: String, modifier: Modifier = Modifier) {
    FlairText(
        label.uppercase(),
        color = colorScheme.outline,
        shape = shapes.large,
        border = false,
        textColor = colorScheme.onSurfaceVariant,
        modifier = modifier
            .padding(horizontal = 12.dp, vertical = 6.dp),
    )
}

@Preview(showBackground = true, uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun PreviewSubjectTag() {
    ExamShortsTheme { SubjectTag("subject") }
}