package com.healthora.app.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * A compact bar + line chart for displaying health vitals over time.
 * [values]   – list of Float data points (most recent last)
 * [barColor] – gradient end colour for the bars
 * [labels]   – optional x-axis date labels (abbreviated)
 */
@Composable
fun HealthChart(
    values: List<Float>,
    barColor: Color,
    modifier: Modifier = Modifier,
    chartHeight: Dp = 120.dp,
    labels: List<String> = emptyList()
) {
    if (values.isEmpty()) return

    val textMeasurer = rememberTextMeasurer()
    val maxVal = values.max().coerceAtLeast(1f)

    Canvas(modifier = modifier
        .fillMaxWidth()
        .height(chartHeight)
    ) {
        val barCount   = values.size
        val totalW     = size.width
        val totalH     = size.height
        val labelH     = if (labels.isNotEmpty()) 22f else 0f
        val chartH     = totalH - labelH
        val barW       = (totalW / barCount) * 0.55f
        val gap        = (totalW / barCount) * 0.45f
        val linePoints = mutableListOf<Offset>()

        values.forEachIndexed { i, v ->
            val x       = i * (barW + gap) + gap / 2f
            val barH    = (v / maxVal) * chartH * 0.85f
            val top     = chartH - barH
            val centerX = x + barW / 2f

            // Bar
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(barColor.copy(alpha = 0.9f), barColor.copy(alpha = 0.3f)),
                    startY = top,
                    endY = chartH
                ),
                topLeft     = Offset(x, top),
                size        = Size(barW, barH),
                cornerRadius = CornerRadius(6f, 6f)
            )

            linePoints.add(Offset(centerX, top))

            // Label
            if (labels.size > i) {
                val labelText  = labels[i]
                val measured   = textMeasurer.measure(
                    labelText,
                    style = TextStyle(color = Color.White.copy(0.45f), fontSize = 9.sp)
                )
                drawText(
                    textMeasurer = textMeasurer,
                    text         = labelText,
                    topLeft      = Offset(centerX - measured.size.width / 2f, chartH + 4f),
                    style        = TextStyle(color = Color.White.copy(0.45f), fontSize = 9.sp)
                )
            }
        }

        // Trend line connecting bar tops
        if (linePoints.size >= 2) {
            val path = Path().apply {
                moveTo(linePoints.first().x, linePoints.first().y)
                for (pt in linePoints.drop(1)) lineTo(pt.x, pt.y)
            }
            drawPath(
                path   = path,
                color  = barColor.copy(alpha = 0.7f),
                style  = Stroke(width = 2.5f)
            )
            linePoints.forEach { pt ->
                drawCircle(color = barColor, radius = 4f, center = pt)
                drawCircle(color = Color.White, radius = 2f, center = pt)
            }
        }
    }
}
