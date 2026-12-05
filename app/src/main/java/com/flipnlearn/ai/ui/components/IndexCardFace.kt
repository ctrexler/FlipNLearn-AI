package com.flipnlearn.ai.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

private val IndexCardPaper = Color(0xFFFFFDF7)
private val IndexCardInk = Color(0xFF1D2129)
private val IndexCardBorder = Color(0xFFBFC5D0)
private val IndexCardTopRule = Color(0xFFE07A7A)
private val IndexCardLine = Color(0xFFD8E5F3)

/**
 * Classic squared-off ruled index card face shared between the deck stack preview
 * and the interactive study screen.
 */
@Composable
fun IndexCardFace(
    text: String,
    isBackSide: Boolean = false,
    isCompact: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RectangleShape,
        color = if (isBackSide) Color(0xFFF6F8FC) else IndexCardPaper,
        shadowElevation = if (isCompact) 2.dp else 4.dp,
        border = BorderStroke(1.dp, IndexCardBorder)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val topRuleY = if (isCompact) 22.dp.toPx() else 42.dp.toPx()
                drawLine(
                    color = IndexCardTopRule,
                    start = Offset(0f, topRuleY),
                    end = Offset(size.width, topRuleY),
                    strokeWidth = if (isCompact) 1.dp.toPx() else 1.5.dp.toPx()
                )

                val lineSpacing = if (isCompact) 14.dp.toPx() else 24.dp.toPx()
                var y = topRuleY + lineSpacing
                while (y < size.height - 6.dp.toPx()) {
                    drawLine(
                        color = IndexCardLine,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                    y += lineSpacing
                }
            }

            Text(
                text = text,
                style = if (isCompact) {
                    MaterialTheme.typography.titleSmall
                } else {
                    MaterialTheme.typography.headlineSmall
                },
                fontWeight = if (isBackSide) FontWeight.Normal else FontWeight.SemiBold,
                color = IndexCardInk,
                textAlign = TextAlign.Center,
                maxLines = if (isCompact) 3 else 10,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(
                        horizontal = if (isCompact) 14.dp else 24.dp,
                        vertical = if (isCompact) 10.dp else 20.dp
                    )
            )
        }
    }
}
