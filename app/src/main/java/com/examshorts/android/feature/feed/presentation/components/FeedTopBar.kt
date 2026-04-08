package com.examshorts.android.feature.feed.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.examshorts.android.BuildConfig
import com.examshorts.android.core.designsystem.theme.AccentBlue
import com.examshorts.android.core.designsystem.theme.AccentElectric
import com.examshorts.android.core.designsystem.theme.AccentViolet
import com.examshorts.android.core.designsystem.theme.TextPrimary
import com.examshorts.android.core.designsystem.theme.TextSecondary
import com.examshorts.android.core.designsystem.theme.shapes
import com.examshorts.android.core.designsystem.components.shimmer


@Composable
fun FeedTopBar(
    onRefresh: () -> Unit,
    onOpenFilters: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Logo mark
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(shapes.small)
                .background(
                    Brush.linearGradient(
                        colors = listOf(AccentBlue, AccentViolet),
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

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                Text(
                    text = "ExamShorts",
                    color = TextPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    letterSpacing = 0.sp,
                )

                if (BuildConfig.FLAVOR != "prod") {
                    Text(
                        text = BuildConfig.FLAVOR.uppercase(),
                        fontSize = 10.sp,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(shapes.extraSmall)
                            .background(Color.Red.copy(0.75f), shape = shapes.extraSmall)
                            .shimmer(durationMillis = 1500)
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                text = "Just swipe up to learn",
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
                imageVector = Icons.Rounded.FilterList,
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

@Preview(showBackground = true, uiMode = UI_MODE_NIGHT_YES)
@Composable
fun PreviewFeedTopBar() {
    FeedTopBar({}) { }
}