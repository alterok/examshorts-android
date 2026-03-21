package com.examshorts.android.presentation.feed

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.examshorts.android.core.theme.AccentAmber
import com.examshorts.android.core.theme.AccentCitric
import com.examshorts.android.core.theme.AccentElectric
import com.examshorts.android.core.theme.AccentMint
import com.examshorts.android.core.theme.AccentRed
import com.examshorts.android.core.theme.BgCard
import com.examshorts.android.core.theme.BgCardAlt
import com.examshorts.android.core.theme.BgDeep
import com.examshorts.android.core.theme.GlowBlue
import com.examshorts.android.core.theme.TextMuted
import com.examshorts.android.core.theme.TextPrimary
import com.examshorts.android.core.theme.TextSecondary
import com.examshorts.android.domain.model.FeedFilters
import com.examshorts.android.domain.model.Question
import com.examshorts.android.domain.model.QuestionOption
import com.examshorts.android.presentation.components.PreviewData.sampleCatalog
import com.examshorts.android.presentation.components.PreviewData.sampleQuestions
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
fun FeedScreen(
    onOpenFilters: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FeedViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val pagingItems = viewModel.feed.collectAsLazyPagingItems()

    FeedScreenContent(
        state = uiState,
        pagingItems = pagingItems,
        onOpenFilters = onOpenFilters,
        onRefresh = { pagingItems.refresh() },
        onDismissError = viewModel::clearError,
        modifier = modifier,
        onOptionSelected = viewModel::onOptionSelected
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun FeedScreenContent(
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

                    pagingItems.itemSnapshotList.isEmpty() -> {
                        FeedEmptyState()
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
                containerColor = BgCardAlt,
                contentColor = TextPrimary,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Composable
private fun FeedTopBar(
    onRefresh: () -> Unit,
    onOpenFilters: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Logo mark
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(AccentElectric, AccentMint),
                        start = Offset(0f, 0f),
                        end = Offset(36f, 36f),
                    )
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "E",
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 18.sp,
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column {
            Text(
                text = "Exam Shorts",
                color = TextPrimary,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                letterSpacing = (-0.5).sp,
            )
            Text(
                text = "Just swipe to learn",
                color = TextSecondary,
                fontSize = 11.sp,
                letterSpacing = 0.5.sp,
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Refresh pill button
        Box(
            modifier = Modifier
                .height(32.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF1A2236))
                .border(1.dp, Color(0xFF2A3550), RoundedCornerShape(20.dp))
                .clickable(onClick = onRefresh)
                .padding(horizontal = 12.dp, vertical = 0.dp),
        ) {
            Text(
                modifier = Modifier.align(Alignment.Center),
                text = "Refresh",
                color = AccentElectric,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Filter icon button
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF1A2236))
                .border(1.dp, Color(0xFF2A3550), RoundedCornerShape(12.dp))
                .clickable(onClick = onOpenFilters),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Settings,
                contentDescription = "Filters",
                tint = AccentElectric,
                modifier = Modifier.size(20.dp),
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
                    colors = listOf(
                        Color.Transparent,
                        Color(0xFF2A3550),
                        Color(0xFF2A3550),
                        Color.Transparent,
                    )
                )
            )
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FeedPager(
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
            beyondViewportPageCount = 5,
        ) { pageIndex ->
            val pageOffset = (
                    (pagerState.currentPage - pageIndex) +
                            pagerState.currentPageOffsetFraction
                    ).coerceIn(-1f, 1f)

            pagingItems[pageIndex]?.let { question ->
                QuizFeedCard(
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


@Composable
private fun QuizFeedCard(
    question: Question,
    pageIndex: Int,
    pageOffset: Float,
    modifier: Modifier = Modifier,
    onOptionSelected: (Long, QuestionOption) -> Unit
) {
    var selectedOptionId = question.attempt?.selectedOptionId
    var isRevealed by remember(question.questionId) { mutableStateOf(question.attempt != null) }

    val scope = rememberCoroutineScope()

    // Card entrance animation
    val scale by animateFloatAsState(
        targetValue = if (pageOffset == 0f) 1f else 0.95f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "card_scale",
    )
    val alpha by animateFloatAsState(
        targetValue = 1f - abs(pageOffset) * 0.4f,
        label = "card_alpha",
    )

    val accentColors =
        listOf(AccentElectric, AccentCitric, AccentAmber, Color(0xFFAB7FF8))
    val accent = accentColors[pageIndex % accentColors.size]

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
            }
            .padding(horizontal = 16.dp, vertical = 16.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(BgCard)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.4f),
                        Color(0xFF2A3550).copy(alpha = 0.6f),
                        Color.Transparent,
                    )
                ),
                shape = RoundedCornerShape(28.dp),
            )
            .animateContentSize(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.Top,
        ) {

            CardHeader(
                questionNumber = pageIndex + 1,
                subject = question.courseName?.plus(" • ${question.subjectName}") ?: "General",
                difficulty = question.difficulty.name,
                accent = accent,
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = question.text,
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 25.sp,
                maxLines = 7,
                letterSpacing = (-0.2).sp,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(20.dp))

            //options
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                question.options.forEachIndexed { idx, option ->
                    OptionItem(
                        label = ('A' + idx).toString(),
                        text = option.text,
                        state = when {
                            !isRevealed && selectedOptionId == option.id -> OptionState.Selected
                            !isRevealed -> OptionState.Default
                            option.isCorrect -> OptionState.Correct
                            selectedOptionId == option.id -> OptionState.Wrong
                            else -> OptionState.Dimmed
                        },
                        accent = accent,
                        onClick = {
                            if (!isRevealed) {
                                onOptionSelected(question.questionId, option)
                                scope.launch {
                                    delay(200)
                                    isRevealed = true
                                }
                            }
                        },
                    )
                }
            }


            if (isRevealed) {
                Spacer(Modifier.height(20.dp))

                ExplanationChip(
                    text = question.explanation,
                    accent = accent,
                )
            }
        }
    }
}

@Composable
private fun CardHeader(
    questionNumber: Int,
    subject: String,
    difficulty: String?,
    accent: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Question number badge
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.15f))
                .border(1.dp, accent.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            Text(
                text = "Q$questionNumber",
                color = accent,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                letterSpacing = 0.5.sp,
            )
        }


        // Difficulty
        if (difficulty != null) {
            DifficultyBadge(level = difficulty)
        }

        Spacer(Modifier.weight(1f))

        // Subject tag
        SubjectTag(label = subject)
    }
}

@Composable
private fun SubjectTag(label: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier

            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF1E2D45).copy(0.67f))
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Text(
            text = label.uppercase(),
            color = TextSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
//            letterSpacing = 1.sp,
        )
    }
}

@Composable
private fun DifficultyBadge(level: String) {
    val (color, label) = when (level.lowercase()) {
        "easy" -> AccentMint to "Easy"
        "hard" -> AccentRed to "Hard"
        else -> AccentAmber to "Med"
    }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.15f))
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color.copy(0.85f))
        )
        Text(
            text = label.uppercase(),
            color = color.copy(0.85f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

private enum class OptionState { Default, Selected, Correct, Wrong, Dimmed }

@Composable
private fun OptionItem(
    label: String,
    text: String,
    state: OptionState,
    accent: Color,
    onClick: () -> Unit,
) {
    val animSpec = spring<Color>(dampingRatio = Spring.DampingRatioMediumBouncy)

    val bgColor by animateColorAsState(
        targetValue = when (state) {
            OptionState.Default -> Color(0xFF151E30)
            OptionState.Selected -> accent.copy(alpha = 0.15f)
            OptionState.Correct -> AccentMint.copy(alpha = 0.18f)
            OptionState.Wrong -> AccentRed.copy(alpha = 0.18f)
            OptionState.Dimmed -> Color(0xFF0F1624)
        },
        animationSpec = animSpec,
        label = "bg",
    )
    val borderColor by animateColorAsState(
        targetValue = when (state) {
            OptionState.Default -> Color(0xFF2A3550)
            OptionState.Selected -> accent.copy(alpha = 0.6f)
            OptionState.Correct -> AccentMint
            OptionState.Wrong -> AccentRed
            OptionState.Dimmed -> Color(0xFF1A2236)
        },
        animationSpec = animSpec,
        label = "border",
    )
    val textColor by animateColorAsState(
        targetValue = when (state) {
            OptionState.Default -> TextPrimary
            OptionState.Selected -> accent
            OptionState.Correct -> AccentMint
            OptionState.Wrong -> AccentRed
            OptionState.Dimmed -> TextMuted
        },
        animationSpec = animSpec,
        label = "text",
    )
    val labelBg by animateColorAsState(
        targetValue = when (state) {
            OptionState.Default -> Color(0xFF1E2A40)
            OptionState.Selected -> accent.copy(alpha = 0.25f)
            OptionState.Correct -> AccentMint.copy(alpha = 0.25f)
            OptionState.Wrong -> AccentRed.copy(alpha = 0.25f)
            OptionState.Dimmed -> Color(0xFF141D2E)
        },
        animationSpec = animSpec,
        label = "labelBg",
    )

    val scale by animateFloatAsState(
        targetValue = if (state == OptionState.Selected) 1.01f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "scale",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Label circle
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(labelBg),
            contentAlignment = Alignment.Center,
        ) {
            when (state) {
                OptionState.Correct ->
                    Icon(
                        Icons.Outlined.CheckCircle,
                        null,
                        tint = AccentMint,
                        modifier = Modifier.size(18.dp)
                    )

                OptionState.Wrong ->
                    Icon(
                        Icons.Outlined.Close,
                        null,
                        tint = AccentRed,
                        modifier = Modifier.size(18.dp)
                    )

                else ->
                    Text(
                        text = label,
                        color = textColor,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                    )
            }
        }

        Text(
            text = text,
            color = textColor,
            fontSize = 14.sp,
            fontWeight = if (state == OptionState.Correct || state == OptionState.Wrong)
                FontWeight.SemiBold else FontWeight.Normal,
            lineHeight = 20.sp,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ExplanationChip(text: String, accent: Color) {
    var expanded by remember { mutableStateOf(true) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.08f),
                        Color(0xFF0F1624).copy(alpha = 0.95f),
                    )
                )
            )
            .border(
                1.dp,
                accent.copy(alpha = 0.25f),
                RoundedCornerShape(16.dp),
            )
            .clickable { expanded = !expanded }
            .padding(14.dp)
            .animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(accent),
            )
            Text(
                text = "Explanation",
                color = accent,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 0.5.sp,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = if (expanded) "Hide" else "Show",
                color = TextSecondary,
                fontSize = 11.sp,
            )
        }
        if (expanded) {
            Text(
                text = text,
                color = TextSecondary,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                maxLines = 5,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SwipeHint(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "swipe_hint")
    val offsetY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bounce",
    )
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "alpha",
    )
    Row(
        modifier = modifier
            .graphicsLayer { translationY = offsetY }
            .alpha(alpha)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF1A2236))
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.KeyboardArrowUp,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = "Swipe for more",
            color = TextMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun FeedScrollHints(
    currentPage: Int,
    totalPages: Int,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (currentPage > 0) {
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowUp,
                contentDescription = null,
                tint = TextMuted.copy(alpha = 0.6f),
                modifier = Modifier.size(20.dp),
            )
        }
        if (currentPage < totalPages - 1) {
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = TextMuted.copy(alpha = 0.6f),
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun FeedProgressDots(
    currentPage: Int,
    totalPages: Int,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        repeat(totalPages) { idx ->
            val isActive = idx == currentPage
            val dotSize by animateDpAsState(
                targetValue = if (isActive) 20.dp else 4.dp,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "dot_size",
            )
            val dotAlpha by animateFloatAsState(
                targetValue = if (isActive) 1f else 0.3f,
                label = "dot_alpha",
            )
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(dotSize)
                    .alpha(dotAlpha)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (isActive) AccentElectric else TextMuted),
            )
        }
    }
}

@Composable
private fun FeedLoadingState() {
    val infiniteTransition = rememberInfiniteTransition(label = "loading")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse",
    )
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .scale(pulse)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(AccentElectric, AccentMint),
                        )
                    ),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(32.dp),
                )
            }
            Text(
                text = "Loading questions…",
                color = TextSecondary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun FeedEmptyState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(40.dp),
        ) {
            Text(text = "📭", fontSize = 48.sp)
            Text(
                text = "No questions yet",
                color = TextPrimary,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
            )
            Text(
                text = "Try changing your filters or refresh.",
                color = TextSecondary,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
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
fun FeedScreenPreview() {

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

    FeedScreenContent(
        state = FeedUiState(
            isLoading = false,
            selectedFilters = FeedFilters(
                sampleCatalog.categories.map { it.id }.toSet(),
                sampleCatalog.courses.map { it.id }.toSet(),
                sampleCatalog.subjects.map { it.id }.toSet(),
                sampleCatalog.topics.map { it.id }.toSet(),
            )
        ),
        pagingItems = pagingItems.collectAsLazyPagingItems(),
        onOpenFilters = {},
        onRefresh = {},
        onDismissError = {},
        modifier = Modifier.fillMaxSize(),
        onOptionSelected = { a, b -> }
    )
}