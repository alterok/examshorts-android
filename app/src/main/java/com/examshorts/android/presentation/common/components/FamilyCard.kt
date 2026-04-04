package com.examshorts.android.presentation.common.components

import android.R.attr.x
import android.R.attr.y
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun FamilyCard() {
    Box(
        modifier = Modifier
            .padding(24.dp)
            .clip(
                FamilyCardShape(
                    cornerRadius = 40f,
                    headerHeight = 140f,
                    curveWidth = 140f
                )
            )
            .background(Color(0xFF00BCD4))
            .fillMaxWidth()
            .height(256.dp)
    ) {

//        Column(modifier = Modifier.padding(20.dp)) {
//            Text(
//                text = "Family Program",
//                fontSize = 20.sp,
//                color = Color.Black
//            )
//
//            Text(
//                text = "Family task",
//                fontSize = 14.sp,
//                color = Color.DarkGray
//            )
//        }
    }
}

@Preview(showBackground = true, uiMode = UI_MODE_NIGHT_YES)
@Composable
fun PreviewFamilyCard() {
    FamilyCard()
}

class FamilyCardShape(
    private val cornerRadius: Float = 40f,
    private val headerHeight: Float = 120f,
    private val curveWidth: Float = 120f
) : Shape {

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {

        val path = Path()

        val width = size.width
        val height = size.height

        path.apply {
            moveTo(0f + cornerRadius, 0f)

            //top line
            lineTo(width - cornerRadius, 0f)

            lineTo(width, cornerRadius)

            lineTo(width, height)

            lineTo(0f, height)

            lineTo(0f, 0f + cornerRadius)

            close()
        }

        return Outline.Generic(path)
    }
}