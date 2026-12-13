package com.tt.friction.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.tt.friction.ui.theme.Green
import com.tt.friction.ui.theme.Track

/** 柱状图：柱顶标数值，柱下标日期。 */
@Composable
fun BarChart(
    values: List<Pair<String, Int>>,
    modifier: Modifier = Modifier,
    barColor: Color = Green,
) {
    val maxValue = values.maxOf { it.second }.coerceAtLeast(1)
    Column(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            values.forEach { (_, value) ->
                Column(
                    Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = if (value > 0) "$value" else "",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(4.dp))
                    val fraction = if (value > 0) value.toFloat() / maxValue else 0.05f
                    Canvas(Modifier.fillMaxWidth(0.55f).height(120.dp * fraction)) {
                        drawRoundRect(barColor, cornerRadius = CornerRadius(size.width / 2f))
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth()) {
            values.forEach { (label, _) ->
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** 环形图；没有数据时只显示灰色轨道。 */
@Composable
fun DonutChart(
    entries: List<Pair<Color, Int>>,
    modifier: Modifier = Modifier,
    centerContent: @Composable () -> Unit,
) {
    val total = entries.sumOf { it.second }
    Box(modifier.size(150.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize().padding(12.dp)) {
            val stroke = Stroke(width = 16.dp.toPx())
            val inset = stroke.width / 2
            val arcSize = Size(size.width - stroke.width, size.height - stroke.width)
            val topLeft = Offset(inset, inset)
            drawArc(Track, 0f, 360f, useCenter = false, style = stroke, topLeft = topLeft, size = arcSize)
            if (total > 0) {
                var start = -90f
                entries.filter { it.second > 0 }.forEach { (color, value) ->
                    val sweep = value.toFloat() / total * 360f
                    drawArc(
                        color = color,
                        startAngle = start + 2f,
                        sweepAngle = (sweep - 4f).coerceAtLeast(1f),
                        useCenter = false,
                        style = stroke,
                        topLeft = topLeft,
                        size = arcSize,
                    )
                    start += sweep
                }
            }
        }
        centerContent()
    }
}
