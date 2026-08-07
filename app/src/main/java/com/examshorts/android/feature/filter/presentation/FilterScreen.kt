package com.examshorts.android.feature.filter.presentation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.examshorts.android.core.ui.theme.AccentBlue
import com.examshorts.android.core.ui.theme.AccentMint
import com.examshorts.android.core.ui.theme.BgCard
import com.examshorts.android.core.ui.theme.BgDeep
import com.examshorts.android.core.ui.theme.Border
import com.examshorts.android.core.ui.theme.SurfaceOverlay
import com.examshorts.android.core.ui.theme.TextMuted
import com.examshorts.android.core.model.Course
import com.examshorts.android.core.model.FeedFilters
import com.examshorts.android.core.model.Subject
import com.examshorts.android.core.model.Topic
import com.examshorts.android.core.common.neonColor
import com.examshorts.android.feature.filter.presentation.components.FilterChipItem

@Composable
internal fun FilterScreen(
    onBack: () -> Unit,
    onApplyFilters: (FeedFilters) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FilterViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    FilterScreenContent(
        state = uiState,
        onToggleCategory = { viewModel.onEvent(FilterUiEvent.ToggleCategory(it)) },
        onToggleCourse = { viewModel.onEvent(FilterUiEvent.ToggleCourse(it)) },
        onToggleSubject = { viewModel.onEvent(FilterUiEvent.ToggleSubject(it)) },
        onToggleTopic = { viewModel.onEvent(FilterUiEvent.ToggleTopic(it)) },
        onClearAll = { viewModel.onEvent(FilterUiEvent.ClearAll) },
        onBack = onBack,
        onApply = {
            viewModel.onEvent(FilterUiEvent.ApplyFilters)
            onApplyFilters(uiState.selectedFilters)
        },
        onDismissError = { viewModel.onEvent(FilterUiEvent.ClearError) },
        modifier = modifier,
    )
}




@Composable
internal fun CategoryCardSection(
    stepNumber: Int,
    title: String,
    items: List<FilterChipItem>,
    selectedIds: Set<Long>,
    onToggle: (Long) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SectionHeader(stepNumber = stepNumber, title = title)

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
        ) {
            itemsIndexed(items = items, key = { _, it -> it.id }) { index, item ->
                val isSelected = item.id in selectedIds
                SelectionCard(
                    label = item.title,
                    subLabel = item.subTitle,
                    isSelected = isSelected,
                    cardIndex = index,
                    onClick = { onToggle(item.id) },
                )
            }
        }
    }
}


@Composable
internal fun CourseCardSection(
    stepNumber: Int,
    heading: String,
    items: List<FilterChipItem>,
    selectedIds: Set<Long>,
    onToggle: (Long) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp, bottom = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SectionHeader(stepNumber = stepNumber, title = heading)

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
        ) {
            itemsIndexed(items = items, key = { _, it -> it.id }) { index, item ->
                val isSelected = item.id in selectedIds
                SelectionCard(
                    label = item.title,
                    subLabel = item.subTitle,
                    isSelected = isSelected,
                    cardIndex = index,
                    onClick = { onToggle(item.id) },
                )
            }
        }
    }
}

@Composable
private fun SelectionCard(
    label: String,
    subLabel: String?,
    isSelected: Boolean,
    cardIndex: Int,
    onClick: () -> Unit,
) {
    val accent = AccentBlue

    val borderAlpha by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0.10f,
        animationSpec = tween(300),
        label = "border_alpha",
    )
    val glowAlpha by animateFloatAsState(
        targetValue = if (isSelected) 0.50f else 0f,
        animationSpec = tween(380, easing = EaseOutCubic),
        label = "glow_alpha",
    )

    Column(
        modifier = Modifier
            .width(150.dp)
//            .drawBehind {
//                if (glowAlpha > 0f) {
//                    drawIntoCanvas { canvas ->
//                        val paint = Paint().apply {
//                            color = accent.copy(alpha = glowAlpha)
//                            asFrameworkPaint().apply {
//                                maskFilter = android.graphics.BlurMaskFilter(
//                                    2.dp.toPx(),
//                                    android.graphics.BlurMaskFilter.Blur.NORMAL
//                                )
//                            }
//                        }
//
//                        canvas.drawRoundRect(
//                            0f,
//                            0f,
//                            size.width,
//                            size.height,
//                            20.dp.toPx(),
//                            20.dp.toPx(),
//                            paint
//                        )
//                    }
//                }
//            }
            .clip(RoundedCornerShape(16.dp))
            .background(BgCard)

            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        accent.copy(alpha = borderAlpha * 0.9f),
                        accent.copy(alpha = borderAlpha * 0.25f),
                        Color.Transparent,
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(200f, 320f),
                ),
                shape = RoundedCornerShape(16.dp),
            )
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .clickable(onClick = onClick),
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 4.dp)
                    .align(Alignment.CenterVertically)
            ) {
                Text(
                    text = label,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    letterSpacing = (-0.4).sp,
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 18.sp,
                )
                if (subLabel != null) {
                    Spacer(Modifier.height(0.dp))
                    Text(
                        text = subLabel.uppercase(),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.9.sp,
                        color = accent.copy(alpha = 0.75f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }


            if (isSelected)
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp),
                )
        }
    }
}


@Composable
private fun SectionHeader(stepNumber: Int, title: String) {
    Row(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(AccentBlue, AccentMint))),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "$stepNumber",
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
            )
        }
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onSurface,
            letterSpacing = 0.3.sp,
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            colorScheme.outline,
                            Color.Transparent
                        )
                    )
                )
        )
    }
}


@Composable
fun SubjectTopicSection(
    selectedFilters: FeedFilters,
    courses: List<Course>,
    subjects: List<Subject>,
    allTopics: List<Topic>,
    selectedTopicIds: Set<Long>,
    onToggleTopic: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(
            modifier = Modifier.padding(top = 20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            SectionHeader(stepNumber = 3, title = "Subjects & Topics")
            Text(
                text = "Tap topics to include them in your feed",
                fontSize = 11.sp,
                color = TextMuted,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        val state = rememberLazyListState()

        LaunchedEffect(selectedFilters.courseIds.size) {
            state.scrollToItem(0)
        }

        LazyRow(
            state = state,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
        ) {
            itemsIndexed(items = subjects, key = { _, s -> s.id }) { index, subject ->
                val topics = allTopics.filter { it.subjectId == subject.id }
                val selectedCount = topics.count { it.id in selectedTopicIds }
                val selectionState = when {
                    topics.isEmpty() -> TopicSelectionState.NONE
                    selectedCount == topics.size -> TopicSelectionState.ALL
                    selectedCount > 0 -> TopicSelectionState.PARTIAL
                    else -> TopicSelectionState.NONE
                }
                val course = courses.firstOrNull { subject in it.subjects }

                SubjectTopicCard(
                    course = course,
                    subject = subject,
                    topics = topics,
                    selectedTopicIds = selectedTopicIds,
                    selectionState = selectionState,
                    onToggleTopic = onToggleTopic,
                    cardIndex = index,
                )
            }
        }
    }
}


@Composable
fun BottomActionBar(
    canClear: Boolean,
    canApply: Boolean,
    selectedCount: Int,
    onClearAll: () -> Unit,
    onApply: () -> Unit,
) {
    Column {
        // Top edge line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            colorScheme.outline,
                            colorScheme.outline,
                            Color.Transparent
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Topic count pill
            if (selectedCount > 0) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(AccentBlue.copy(alpha = 0.12f))
                        .border(1.dp, AccentBlue.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = "$selectedCount topic${if (selectedCount != 1) "s" else ""}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AccentBlue,
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            val disabledTint = colorScheme.surfaceContainerHigh

            Row(
                Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .alpha(if (canApply) 1f else 0.35f)
                    .drawBehind {
                        val radius = size.width

                        val brush = if (canApply) {
                            Brush.radialGradient(
                                colors = listOf(neonColor(4), neonColor(7)),
                                center = Offset(size.width / 2, size.height / 2),
                                radius = radius
                            )
                        } else {
                            Brush.linearGradient(
                                listOf(
                                    disabledTint,
                                    disabledTint
                                )
                            )
                        }

                        drawRect(brush = brush)
                    }

                    .clickable(enabled = canApply, onClick = onApply)
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (canApply) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = BgDeep,
                        modifier = Modifier
                            .size(16.dp),
                    )
                }
                Text(
                    text = "Apply Filters",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (canApply) BgDeep else TextMuted,
                    letterSpacing = 0.2.sp,
                )
            }
        }
    }
}


enum class TopicSelectionState { ALL, PARTIAL, NONE }

@Composable
fun SubjectTopicCard(
    course: Course?,
    subject: Subject,
    topics: List<Topic>,
    selectedTopicIds: Set<Long>,
    selectionState: TopicSelectionState,
    onToggleTopic: (Long) -> Unit,
    modifier: Modifier = Modifier,
    cardIndex: Int = 0,
) {
    val accent = neonColor(subject.hashCode())

    val glowAlpha by animateFloatAsState(
        targetValue = when (selectionState) {
            TopicSelectionState.ALL -> 0.55f
            TopicSelectionState.PARTIAL -> 0.28f
            TopicSelectionState.NONE -> 0f
        },
        animationSpec = tween(380, easing = EaseOutCubic),
        label = "glow_alpha",
    )
    val borderAlpha by animateFloatAsState(
        targetValue = when (selectionState) {
            TopicSelectionState.ALL -> 1f
            TopicSelectionState.PARTIAL -> 0.45f
            TopicSelectionState.NONE -> 0.10f
        },
        animationSpec = tween(300),
        label = "border_alpha",
    )
    val selectedCount = topics.count { it.id in selectedTopicIds }

    Box(
        modifier = modifier
            .width(192.dp)
//            .drawBehind {
//                if (glowAlpha > 0f) {
//                    drawIntoCanvas { canvas ->
//                        val paint = Paint().apply {
//                            color = accent.copy(alpha = glowAlpha)
//                            asFrameworkPaint().apply {
//                                maskFilter = android.graphics.BlurMaskFilter(
//                                    8.dp.toPx(),
//                                    android.graphics.BlurMaskFilter.Blur.NORMAL
//                                )
//                            }
//                        }
//
//                        canvas.drawRoundRect(
//                            0f,
//                            0f,
//                            size.width,
//                            size.height,
//                            20.dp.toPx(),
//                            20.dp.toPx(),
//                            paint
//                        )
//                    }
//                }
//            }
            .clip(RoundedCornerShape(20.dp))
            .background(BgCard)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        accent.copy(alpha = borderAlpha * 0.9f),
                        accent.copy(alpha = borderAlpha * 0.7f),
                        accent.copy(alpha = borderAlpha * 0.25f),
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(200f, 320f),
                ),
                shape = RoundedCornerShape(20.dp),
            ),
    ) {
//        // Top accent bar
//        Box(
//            modifier = Modifier
//                .align(Alignment.TopStart)
//                .width(52.dp)
//                .height(3.dp)
//                .clip(RoundedCornerShape(bottomEnd = 3.dp))
//                .alpha(
//                    when (selectionState) {
//                        TopicSelectionState.ALL -> 1f
//                        TopicSelectionState.PARTIAL -> 0.55f
//                        TopicSelectionState.NONE -> 0.15f
//                    }
//                )
//                .background(
//                    Brush.horizontalGradient(listOf(accent, accent.copy(alpha = 0f)))
//                ),
//        )

        Column(
            modifier = Modifier.padding(
                start = 12.dp, end = 12.dp,
                top = 14.dp, bottom = 14.dp,
            ),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = subject.name,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        letterSpacing = (-0.4).sp,
                        color = colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 18.sp,
                    )
                    if (course != null) {
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = course.name.uppercase(),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.9.sp,
                            color = accent.copy(alpha = 0.75f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                if (selectionState != TopicSelectionState.NONE) {
                    Spacer(Modifier.width(6.dp))

                    SelectionBadge(
                        count = selectedCount,
                        total = topics.size,
                        accent = accent,
                        isAll = selectionState == TopicSelectionState.ALL,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Gradient divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                accent.copy(alpha = 0.4f),
                                Border.copy(alpha = 0.5f),
                                Color.Transparent,
                            )
                        )
                    ),
            )

            Spacer(Modifier.height(10.dp))

            // Topic chips
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                topics.forEach { topic ->
                    TopicChip(
                        label = topic.name,
                        isSelected = topic.id in selectedTopicIds,
                        accent = accent,
                        onClick = { onToggleTopic(topic.id) },
                    )
                }
            }
        }
    }
}


@Composable
private fun SelectionBadge(
    count: Int,
    total: Int,
    accent: Color,
    isAll: Boolean,
) {
    val scale by animateFloatAsState(
        targetValue = if (isAll) 1.08f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "badge_scale",
    )
    Box(
        modifier = Modifier
            .graphicsLayer { scaleX = scale; scaleY = scale },
//            .clip(CircleShape)
//            .background(
//                Brush.radialGradient(listOf(accent.copy(0.2f), accent.copy(0.08f)))
//            )
        contentAlignment = Alignment.TopCenter,
    ) {
        if (isAll) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(16.dp),
            )
        } else {
            Text(
                text = "$count/$total",
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = accent
            )
        }
    }
}


@Composable
private fun TopicChip(
    label: String,
    isSelected: Boolean,
    accent: Color,
    onClick: () -> Unit,
) {
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) accent.copy(alpha = 0.16f) else SurfaceOverlay,
        animationSpec = tween(250, easing = EaseOutCubic),
        label = "chip_bg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) accent.copy(alpha = 0.55f) else colorScheme.outline,
        animationSpec = tween(250),
        label = "chip_border",
    )
    val textColor by animateColorAsState(
        targetValue = if (isSelected) accent else colorScheme.onSurfaceVariant,
        animationSpec = tween(250),
        label = "chip_text",
    )
    val iconAlpha by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = tween(200),
        label = "icon_alpha",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .alpha(iconAlpha)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.25f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(9.dp),
            )
        }

        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
    }
}
