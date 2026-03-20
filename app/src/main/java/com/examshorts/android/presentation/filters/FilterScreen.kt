package com.examshorts.android.presentation.filters

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.examshorts.android.core.theme.ExamShortsTheme
import com.examshorts.android.domain.model.Course
import com.examshorts.android.domain.model.FeedFilters
import com.examshorts.android.domain.model.Subject
import com.examshorts.android.domain.model.Topic
import com.examshorts.android.presentation.components.PreviewData
import com.examshorts.android.presentation.filters.components.FilterChipItem

// ─────────────────────────────────────────────────────────────────────────────
// Design Tokens
// ─────────────────────────────────────────────────────────────────────────────
private val BgDeep         = Color(0xFF080C14)
private val BgCard         = Color(0xFF0E1420)
private val SurfaceOverlay = Color(0xFF1A2235)
private val BgSection      = Color(0xFF0B1019)
private val AccentBlue     = Color(0xFF4F8EF7)
private val AccentMint     = Color(0xFF34D399)
private val AccentViolet   = Color(0xFFAB7FF8)
private val AccentAmber    = Color(0xFFFBBF24)
private val AccentCoral    = Color(0xFFFC5C7D)
private val AccentSky      = Color(0xFF38BDF8)
private val TextPrimary    = Color(0xFFF0F4FF)
private val TextSecondary  = Color(0xFF8B96B0)
private val TextMuted      = Color(0xFF4A5568)
private val Border         = Color(0xFF1E2D45)

private val CardAccents = listOf(
    AccentBlue, AccentMint, AccentViolet,
    AccentAmber, AccentCoral, AccentSky,
)

// ─────────────────────────────────────────────────────────────────────────────
// Entry point (unchanged wiring)
// ─────────────────────────────────────────────────────────────────────────────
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

// ─────────────────────────────────────────────────────────────────────────────
// Screen Content
// ─────────────────────────────────────────────────────────────────────────────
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
    val isCourseSelected   = state.selectedFilters.courseIds.isNotEmpty()
    val canApply           = state.selectedFilters.topicIds.isNotEmpty()
    val canClear           = state.selectedFilters.hasAnySelection()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BgDeep),
    ) {
        // Ambient glow at top
        Box(
            modifier = Modifier
                .size(300.dp)
                .align(Alignment.TopCenter)
                .offset(y = (-80).dp)
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                AccentBlue.copy(alpha = 0.12f),
                                Color.Transparent,
                            )
                        )
                    )
                }
        )

        Column(modifier = Modifier.fillMaxSize()) {

            // ── Top bar ───────────────────────────────────────────────────────
            FilterTopBar(
                canClear = canClear,
                canApply = canApply,
                onBack = onBack,
                onClearAll = onClearAll,
                onApply = onApply,
            )

            // ── Scrollable body ───────────────────────────────────────────────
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
                    enter = fadeIn(tween(300)) + expandVertically(tween(350, easing = EaseOutCubic)),
                    exit  = fadeOut(tween(200)) + shrinkVertically(tween(250)),
                ) {
                    CourseCardSection(
                        stepNumber = 2,
                        title = "Course",
                        items = state.catalog.courses
                            .filter { it.categoryId in state.selectedFilters.categoryIds }
                            .map { FilterChipItem(it.id, it.name) },
                        selectedIds = state.selectedFilters.courseIds,
                        onToggle = onToggleCourse,
                    )
                }

                // Subjects & Topics (animated appearance)
                AnimatedVisibility(
                    visible = isCourseSelected,
                    enter = fadeIn(tween(300)) + expandVertically(tween(400, easing = EaseOutCubic)),
                    exit  = fadeOut(tween(200)) + shrinkVertically(tween(250)),
                ) {
                    SubjectTopicSection(
                        courses = state.catalog.courses,
                        subjects = state.catalog.subjects
                            .filter { it.courseId in state.selectedFilters.courseIds },
                        allTopics = state.catalog.topics,
                        selectedTopicIds = state.selectedFilters.topicIds,
                        onToggleTopic = onToggleTopic,
                    )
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

        // Snackbar
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 80.dp),
        )

        // Loading overlay
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BgDeep.copy(alpha = 0.88f)),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    CircularProgressIndicator(color = AccentBlue, strokeWidth = 2.dp)
                    Text("Loading filters…", color = TextSecondary, fontSize = 13.sp)
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Top Bar
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun FilterTopBar(
    canClear: Boolean,
    canApply: Boolean,
    onBack: () -> Unit,
    onClearAll: () -> Unit,
    onApply: () -> Unit,
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Back button
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceOverlay)
                    .border(1.dp, Border, RoundedCornerShape(12.dp))
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Filters",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    letterSpacing = (-0.5).sp,
                    color = TextPrimary,
                )
                Text(
                    text = "Select topics to practise",
                    fontSize = 11.sp,
                    color = TextSecondary,
                    letterSpacing = 0.2.sp,
                )
            }

            // Clear text button
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .alpha(if (canClear) 1f else 0.35f)
                    .background(SurfaceOverlay)
                    .border(1.dp, Border, RoundedCornerShape(20.dp))
                    .clickable(enabled = canClear, onClick = onClearAll)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Text(
                    text = "Clear",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AccentCoral,
                )
            }
        }

        // Divider
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, Border, Border, Color.Transparent)
                    )
                )
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Category card row
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun CategoryCardSection(
    stepNumber: Int,
    title: String,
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
        SectionHeader(stepNumber = stepNumber, title = title)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
        ) {
            itemsIndexed(items = items, key = { _, it -> it.id }) { index, item ->
                val isSelected = item.id in selectedIds
                SelectionCard(
                    label = item.title,
                    isSelected = isSelected,
                    cardIndex = index,
                    onClick = { onToggle(item.id) },
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Course card row
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun CourseCardSection(
    stepNumber: Int,
    title: String,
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
        SectionHeader(stepNumber = stepNumber, title = title)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
        ) {
            itemsIndexed(items = items, key = { _, it -> it.id }) { index, item ->
                val isSelected = item.id in selectedIds
                SelectionCard(
                    label = item.title,
                    isSelected = isSelected,
                    cardIndex = index,
                    onClick = { onToggle(item.id) },
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Generic single-item selection card (used by Category + Course rows)
// Same card shell as SubjectTopicCard — accent bar, glow border, badge, chip.
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun SelectionCard(
    label: String,
    isSelected: Boolean,
    cardIndex: Int,
    onClick: () -> Unit,
) {
    val accent = CardAccents[cardIndex % CardAccents.size]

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

    Box(
        modifier = Modifier
            .width(150.dp)
            .drawBehind {
                if (glowAlpha > 0f) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accent.copy(alpha = glowAlpha * 0.22f),
                                Color.Transparent,
                            ),
                            center = Offset(size.width / 2f, 0f),
                            radius = size.width * 0.9f,
                        ),
                        radius = size.width * 0.9f,
                        center = Offset(size.width / 2f, 0f),
                    )
                }
            }
            .clip(RoundedCornerShape(20.dp))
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
                    end = Offset(150f, 120f),
                ),
                shape = RoundedCornerShape(20.dp),
            )
            .clickable(onClick = onClick),
    ) {
        // Top accent bar
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .width(44.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(bottomEnd = 3.dp))
                .alpha(if (isSelected) 1f else 0.15f)
                .background(
                    Brush.horizontalGradient(listOf(accent, accent.copy(alpha = 0f)))
                ),
        )

        Column(
            modifier = Modifier.padding(
                start = 12.dp, end = 12.dp,
                top = 14.dp, bottom = 14.dp,
            ),
        ) {
            // Header row: label + badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = label,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    letterSpacing = (-0.4).sp,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 18.sp,
                    modifier = Modifier.weight(1f),
                )

                if (isSelected) {
                    Spacer(Modifier.width(6.dp))
                    val scale by animateFloatAsState(
                        targetValue = 1.08f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "badge_scale",
                    )
                    Box(
                        modifier = Modifier
                            .graphicsLayer { scaleX = scale; scaleY = scale }
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(listOf(accent, accent.copy(0.7f)))
                            )
                            .border(1.dp, accent.copy(0.8f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(12.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Gradient divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                accent.copy(alpha = if (isSelected) 0.4f else 0.12f),
                                Border.copy(alpha = 0.4f),
                                Color.Transparent,
                            )
                        )
                    ),
            )

            Spacer(Modifier.height(10.dp))

            // Single selection chip
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) accent.copy(alpha = 0.16f) else SurfaceOverlay,
                animationSpec = tween(250, easing = EaseOutCubic),
                label = "chip_bg",
            )
            val borderColor by animateColorAsState(
                targetValue = if (isSelected) accent.copy(alpha = 0.55f) else Border,
                animationSpec = tween(250),
                label = "chip_border",
            )
            val textColor by animateColorAsState(
                targetValue = if (isSelected) accent else TextSecondary,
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
                    .padding(horizontal = 9.dp, vertical = 8.dp),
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
                    text = if (isSelected) "Selected" else "Tap to select",
                    fontSize = 11.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Shared section header (step dot + title + fading line)
// ─────────────────────────────────────────────────────────────────────────────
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
            color = TextPrimary,
            letterSpacing = 0.3.sp,
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(Brush.horizontalGradient(listOf(Border, Color.Transparent)))
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Subjects & Topics horizontal scroll section
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun SubjectTopicSection(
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

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
        ) {
            itemsIndexed(items = subjects, key = { _, s -> s.id }) { index, subject ->
                val topics = allTopics.filter { it.subjectId == subject.id }
                val selectedCount = topics.count { it.id in selectedTopicIds }
                val selectionState = when {
                    topics.isEmpty()                          -> TopicSelectionState.NONE
                    selectedCount == topics.size              -> TopicSelectionState.ALL
                    selectedCount > 0                         -> TopicSelectionState.PARTIAL
                    else                                      -> TopicSelectionState.NONE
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

// ─────────────────────────────────────────────────────────────────────────────
// Bottom Action Bar
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun BottomActionBar(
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
                        listOf(Color.Transparent, Border, Border, Color.Transparent)
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(BgDeep)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Topic count pill
            if (selectedCount > 0) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(AccentBlue.copy(alpha = 0.12f))
                        .border(1.dp, AccentBlue.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = "$selectedCount topic${if (selectedCount != 1) "s" else ""}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AccentBlue,
                    )
                }
            } else {
                Spacer(Modifier.weight(1f))
            }

            Spacer(Modifier.weight(1f))

            // Apply button
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .alpha(if (canApply) 1f else 0.35f)
                    .background(
                        if (canApply)
                            Brush.linearGradient(
                                colors = listOf(AccentBlue, AccentMint),
                                start = Offset(0f, 0f),
                                end = Offset(200f, 0f),
                            )
                        else
                            Brush.linearGradient(listOf(SurfaceOverlay, SurfaceOverlay))
                    )
                    .clickable(enabled = canApply, onClick = onApply)
                    .padding(horizontal = 28.dp, vertical = 13.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (canApply) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                    Text(
                        text = "Apply Filters",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (canApply) Color.White else TextMuted,
                        letterSpacing = 0.2.sp,
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Subject Topic Card
// ─────────────────────────────────────────────────────────────────────────────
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
    val accent = CardAccents[cardIndex % CardAccents.size]

    val glowAlpha by animateFloatAsState(
        targetValue = when (selectionState) {
            TopicSelectionState.ALL     -> 0.55f
            TopicSelectionState.PARTIAL -> 0.28f
            TopicSelectionState.NONE    -> 0f
        },
        animationSpec = tween(380, easing = EaseOutCubic),
        label = "glow_alpha",
    )
    val borderAlpha by animateFloatAsState(
        targetValue = when (selectionState) {
            TopicSelectionState.ALL     -> 1f
            TopicSelectionState.PARTIAL -> 0.45f
            TopicSelectionState.NONE    -> 0.10f
        },
        animationSpec = tween(300),
        label = "border_alpha",
    )
    val selectedCount = topics.count { it.id in selectedTopicIds }

    Box(
        modifier = modifier
            .width(200.dp)
            .drawBehind {
                if (glowAlpha > 0f) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accent.copy(alpha = glowAlpha * 0.22f),
                                Color.Transparent,
                            ),
                            center = Offset(size.width / 2f, 0f),
                            radius = size.width * 0.9f,
                        ),
                        radius = size.width * 0.9f,
                        center = Offset(size.width / 2f, 0f),
                    )
                }
            }
            .clip(RoundedCornerShape(20.dp))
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
                shape = RoundedCornerShape(20.dp),
            ),
    ) {
        // Top accent bar
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .width(52.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(bottomEnd = 3.dp))
                .alpha(
                    when (selectionState) {
                        TopicSelectionState.ALL     -> 1f
                        TopicSelectionState.PARTIAL -> 0.55f
                        TopicSelectionState.NONE    -> 0.15f
                    }
                )
                .background(
                    Brush.horizontalGradient(listOf(accent, accent.copy(alpha = 0f)))
                ),
        )

        Column(
            modifier = Modifier.padding(
                start = 12.dp, end = 12.dp,
                top = 14.dp, bottom = 14.dp,
            ),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = subject.name,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        letterSpacing = (-0.4).sp,
                        color = TextPrimary,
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

// ─────────────────────────────────────────────────────────────────────────────
// Selection Badge
// ─────────────────────────────────────────────────────────────────────────────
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
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .size(28.dp)
            .clip(CircleShape)
            .background(
                if (isAll)
                    Brush.radialGradient(listOf(accent, accent.copy(0.7f)))
                else
                    Brush.radialGradient(listOf(accent.copy(0.2f), accent.copy(0.08f)))
            )
            .border(1.dp, accent.copy(if (isAll) 0.8f else 0.4f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (isAll) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(14.dp),
            )
        } else {
            Text(
                text = "$count",
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = accent,
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Topic Chip
// ─────────────────────────────────────────────────────────────────────────────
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
        targetValue = if (isSelected) accent.copy(alpha = 0.55f) else Border,
        animationSpec = tween(250),
        label = "chip_border",
    )
    val textColor by animateColorAsState(
        targetValue = if (isSelected) accent else TextSecondary,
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

// ─────────────────────────────────────────────────────────────────────────────
// Preview
// ─────────────────────────────────────────────────────────────────────────────
@Preview(showBackground = true, heightDp = 900, uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun FilterScreenContentPreview() {
    ExamShortsTheme {
        FilterScreenContent(
            state = FilterUiState(
                isLoading = false,
                catalog = PreviewData.sampleCatalog,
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