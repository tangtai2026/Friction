package com.tt.friction.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.tt.friction.data.DAY_MILLIS
import com.tt.friction.data.FrictionItem
import com.tt.friction.data.FrictionLog
import com.tt.friction.data.dailyStats
import com.tt.friction.data.shiftDays
import com.tt.friction.data.spanStat
import com.tt.friction.data.startOfDay
import com.tt.friction.data.startOfWeek
import com.tt.friction.data.statsByCategory
import com.tt.friction.data.statsByItem
import com.tt.friction.data.trendPercent
import com.tt.friction.data.weekdayLabel
import com.tt.friction.ui.components.BarChart
import com.tt.friction.ui.components.DonutChart
import com.tt.friction.ui.components.FrictionCard
import com.tt.friction.ui.components.ScreenHeader
import com.tt.friction.ui.components.formatMinutes
import com.tt.friction.ui.theme.Danger
import com.tt.friction.ui.theme.Green
import com.tt.friction.ui.theme.Track
import com.tt.friction.ui.theme.categoryColor

@Composable
fun InsightsScreen(items: List<FrictionItem>, logs: List<FrictionLog>) {
    val now = System.currentTimeMillis()
    val weekStart = startOfWeek(now)
    val lastWeekStart = shiftDays(weekStart, -7)
    val week = spanStat(logs.filter { it.occurredAt >= weekStart })
    val lastWeek = spanStat(logs.filter { it.occurredAt >= lastWeekStart && it.occurredAt < weekStart })

    val todayStart = startOfDay(now)
    val chartStart = shiftDays(todayStart, -6)
    val days = dailyStats(logs, chartStart, 7)
    val chartValues = days.mapIndexed { index, stat ->
        val label = if (index == days.lastIndex) "今天" else weekdayLabel(shiftDays(chartStart, index))
        label to stat.minutes
    }

    val monthLogs = logs.filter { it.occurredAt >= now - 30 * DAY_MILLIS }
    val month = spanStat(monthLogs)
    val byCategory = statsByCategory(monthLogs, items)
    val byItem = statsByItem(monthLogs, items)
    val maxItemMinutes = byItem.firstOrNull()?.minutes ?: 0

    val secondary = MaterialTheme.colorScheme.onSurfaceVariant

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { ScreenHeader("洞察") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SummaryCard(
                    title = "本周浪费",
                    value = "${week.minutes}",
                    caption = "共 ${week.count} 次",
                    modifier = Modifier.weight(1f),
                )
                val change = trendPercent(week.minutes, lastWeek.minutes)
                val changeColor = when {
                    change == null || change == 0 -> null
                    change > 0 -> Danger
                    else -> Green
                }
                SummaryCard(
                    title = "对比上周",
                    value = change?.let { if (it > 0) "+$it%" else "$it%" } ?: "—",
                    caption = if (change == null) "上周没有记录" else "上周 ${formatMinutes(lastWeek.minutes)}",
                    valueColor = changeColor,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        item {
            FrictionCard(Modifier.fillMaxWidth()) {
                Text("近 7 天", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(20.dp))
                BarChart(chartValues)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "单位：分钟",
                    style = MaterialTheme.typography.bodySmall,
                    color = secondary,
                )
            }
        }
        item {
            FrictionCard(Modifier.fillMaxWidth()) {
                Text("类别分布", style = MaterialTheme.typography.titleMedium)
                Text("近 30 天", style = MaterialTheme.typography.bodySmall, color = secondary)
                Spacer(Modifier.height(16.dp))
                if (byCategory.isEmpty()) {
                    Text("近 30 天还没有记录。", style = MaterialTheme.typography.bodyMedium, color = secondary)
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        DonutChart(
                            entries = byCategory.map { categoryColor(it.category) to it.minutes },
                            centerContent = {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${month.minutes}", style = MaterialTheme.typography.titleLarge)
                                    Text("分钟", style = MaterialTheme.typography.labelMedium, color = secondary)
                                }
                            },
                        )
                        Spacer(Modifier.width(20.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            byCategory.take(5).forEach { stat ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(10.dp).background(categoryColor(stat.category), CircleShape))
                                    Spacer(Modifier.width(8.dp))
                                    Text(stat.category, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                    Text("${stat.minutes} 分钟", style = MaterialTheme.typography.labelMedium, color = secondary)
                                }
                            }
                        }
                    }
                }
            }
        }
        item {
            FrictionCard(Modifier.fillMaxWidth()) {
                Text("最耗时的摩擦", style = MaterialTheme.typography.titleMedium)
                Text("近 30 天", style = MaterialTheme.typography.bodySmall, color = secondary)
                Spacer(Modifier.height(12.dp))
                if (byItem.isEmpty()) {
                    Text("近 30 天还没有记录。", style = MaterialTheme.typography.bodyMedium, color = secondary)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        byItem.take(5).forEachIndexed { index, stat ->
                            val fraction = stat.minutes.toFloat() / maxItemMinutes.coerceAtLeast(1)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${index + 1}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = secondary,
                                    modifier = Modifier.width(20.dp),
                                )
                                Column(Modifier.weight(1f)) {
                                    Text(stat.item.title, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "${formatMinutes(stat.minutes)} · ${stat.count} 次",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = secondary,
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    ProgressBar(fraction, categoryColor(stat.item.category))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryCard(
    title: String,
    value: String,
    caption: String,
    modifier: Modifier = Modifier,
    valueColor: Color? = null,
) {
    FrictionCard(modifier) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(12.dp))
        Text(value, style = MaterialTheme.typography.displaySmall, color = valueColor ?: MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.height(8.dp))
        Text(caption, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ProgressBar(fraction: Float, color: Color) {
    Box(Modifier.fillMaxWidth().height(6.dp).background(Track, CircleShape)) {
        Box(Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).height(6.dp).background(color, CircleShape))
    }
}
