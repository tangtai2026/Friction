package com.tt.friction.data

import java.util.Calendar
import kotlin.math.roundToInt

const val DAY_MILLIS = 24L * 60 * 60 * 1000

/** 一段时间内的总耗时与次数。 */
data class SpanStat(val minutes: Int = 0, val count: Int = 0)

data class CategoryStat(val category: String, val minutes: Int, val count: Int)

data class ItemStat(val item: FrictionItem, val minutes: Int, val count: Int)

private fun calendar(millis: Long): Calendar = Calendar.getInstance().apply { timeInMillis = millis }

fun startOfDay(millis: Long): Long = calendar(millis).apply {
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.timeInMillis

/** 本周周一 00:00。 */
fun startOfWeek(millis: Long): Long {
    val cal = calendar(startOfDay(millis))
    val offset = (cal.get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY + 7) % 7
    cal.add(Calendar.DAY_OF_MONTH, -offset)
    return cal.timeInMillis
}

fun shiftDays(dayStart: Long, days: Int): Long = calendar(dayStart).apply {
    add(Calendar.DAY_OF_MONTH, days)
}.timeInMillis

fun weekdayLabel(dayStart: Long): String =
    "周" + "日一二三四五六"[calendar(dayStart).get(Calendar.DAY_OF_WEEK) - 1]

fun spanStat(logs: List<FrictionLog>): SpanStat = SpanStat(logs.sumOf { it.minutes }, logs.size)

/** 从 start 起连续 days 天，每天一段。 */
fun dailyStats(logs: List<FrictionLog>, start: Long, days: Int): List<SpanStat> {
    val result = List(days) { SpanStat() }.toMutableList()
    logs.forEach { log ->
        if (log.occurredAt < start) return@forEach
        val index = ((log.occurredAt - start) / DAY_MILLIS).toInt()
        if (index < days) {
            val current = result[index]
            result[index] = SpanStat(current.minutes + log.minutes, current.count + 1)
        }
    }
    return result
}

fun statsByCategory(logs: List<FrictionLog>, items: List<FrictionItem>): List<CategoryStat> {
    val categoryOf = items.associate { it.id to it.category }
    val acc = LinkedHashMap<String, CategoryStat>()
    logs.forEach { log ->
        val category = categoryOf[log.itemId] ?: return@forEach
        val current = acc[category]
        acc[category] = CategoryStat(
            category,
            (current?.minutes ?: 0) + log.minutes,
            (current?.count ?: 0) + 1,
        )
    }
    return acc.values.sortedByDescending { it.minutes }
}

fun statsByItem(logs: List<FrictionLog>, items: List<FrictionItem>): List<ItemStat> {
    val itemOf = items.associateBy { it.id }
    val acc = LinkedHashMap<Long, ItemStat>()
    logs.forEach { log ->
        val item = itemOf[log.itemId] ?: return@forEach
        val current = acc[log.itemId]
        acc[log.itemId] = ItemStat(
            item,
            (current?.minutes ?: 0) + log.minutes,
            (current?.count ?: 0) + 1,
        )
    }
    return acc.values.sortedByDescending { it.minutes }
}

/** 相对上一段的百分比变化；上一段为 0 时无法比较，返回 null。 */
fun trendPercent(current: Int, previous: Int): Int? =
    if (previous == 0) null else ((current - previous) * 100f / previous).roundToInt()
