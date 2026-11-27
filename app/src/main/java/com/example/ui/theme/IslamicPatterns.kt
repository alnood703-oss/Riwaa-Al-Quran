package com.example.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws a subtle Islamic geometric 8-pointed star (Rub el Hizb) lattice pattern behind content.
 */
@Composable
fun IslamicGeometricBackground(
    modifier: Modifier = Modifier,
    patternAlpha: Float = 0.055f,
    content: @Composable BoxScope.() -> Unit
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val bgColor = MaterialTheme.colorScheme.background

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        bgColor,
                        secondaryColor.copy(alpha = 0.04f),
                        bgColor
                    )
                )
            )
            val cellSize = 72.dp.toPx()
            val cols = (size.width / cellSize).toInt() + 2
            val rows = (size.height / cellSize).toInt() + 2
            val stroke = Stroke(width = 1.dp.toPx())
            val starColor = primaryColor.copy(alpha = patternAlpha)

            for (row in 0 until rows) {
                for (col in 0 until cols) {
                    val cx = col * cellSize + if (row % 2 == 1) cellSize / 2f else 0f
                    val cy = row * cellSize
                    drawEightPointStar(
                        center = Offset(cx, cy),
                        outerRadius = cellSize * 0.28f,
                        innerRadius = cellSize * 0.14f,
                        color = starColor,
                        stroke = stroke
                    )
                }
            }
        }
        content()
    }
}

private fun DrawScope.drawEightPointStar(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    color: Color,
    stroke: Stroke
) {
    val path = Path()
    val points = 16
    for (i in 0 until points) {
        val angle = (i * PI / 8.0).toFloat()
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val x = center.x + r * cos(angle)
        val y = center.y + r * sin(angle)
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = color, style = stroke)
}

@Composable
fun GoldOrnamentDivider(
    modifier: Modifier = Modifier
) {
    val gold = LuxuryGold.copy(alpha = 0.55f)
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(16.dp)
    ) {
        val cy = size.height / 2f
        val cx = size.width / 2f
        val lineEndOffset = 22.dp.toPx()

        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, gold),
                startX = 0f,
                endX = cx - lineEndOffset
            ),
            start = Offset(0f, cy),
            end = Offset(cx - lineEndOffset, cy),
            strokeWidth = 1.dp.toPx()
        )
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(gold, Color.Transparent),
                startX = cx + lineEndOffset,
                endX = size.width
            ),
            start = Offset(cx + lineEndOffset, cy),
            end = Offset(size.width, cy),
            strokeWidth = 1.dp.toPx()
        )
        drawEightPointStar(
            center = Offset(cx, cy),
            outerRadius = 6.dp.toPx(),
            innerRadius = 3.dp.toPx(),
            color = gold,
            stroke = Stroke(width = 1.2.dp.toPx())
        )
    }
}
