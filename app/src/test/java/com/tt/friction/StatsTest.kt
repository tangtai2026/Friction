package com.tt.friction

import com.tt.friction.data.FrictionItem
import com.tt.friction.data.FrictionLog
import com.tt.friction.data.dailyStats
import com.tt.friction.data.shiftDays
import com.tt.friction.data.spanStat
import com.tt.friction.data.startOfDay
import com.tt.friction.data.startOfWeek
import com.tt.friction.data.statsByCategory
import com.tt.friction.data.trendPercent
import com.tt.friction.data.weekdayLabel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Calendar

class StatsTest {

    private fun time(year: Int, month: Int, day: Int, hour: Int = 10): Long = Calendar.getInstance().apply {
        set(year, month - 1, day, hour, 0, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    private fun log(itemId: Long, minutes: Int, at: Long) = FrictionLog(0, itemId, minutes, at)

    @Test
    fun startOfWeek_isMondayMidnight() {
        // 2026-12-08 是周二。
        val monday = time(2026, 12, 7, 0)
        assertEquals(monday, startOfWeek(time(2026, 12, 8)))
        assertEquals(monday, startOfWeek(time(2026, 12, 7, 0)))
        assertEquals(monday, startOfWeek(time(2026, 12, 13, 23))) // 周日仍属于同一周
        assertEquals("周一", weekdayLabel(monday))
    }

    @Test
    fun dailyStats_groupsByDay() {
        val start = startOfDay(time(2026, 12, 7))
        val logs = listOf(
            log(1, 10, start),
            log(1, 5, shiftDays(start, 1) + 60 * 60 * 1000),
            log(2, 20, shiftDays(start, 6) + 3_600_000),
            log(1, 99, start - 1), // 范围之外
        )
        val days = dailyStats(logs, start, 7)
        assertEquals(7, days.size)
        assertEquals(10, days[0].minutes)
        assertEquals(1, days[0].count)
        assertEquals(5, days[1].minutes)
        assertEquals(20, days[6].minutes)
        assertEquals(0, days[3].count)
    }

    @Test
    fun stats_groupAndSort() {
        val items = listOf(
            FrictionItem(1, "整理邮件", "工作", 15, true, 0),
            FrictionItem(2, "合并表格", "数据处理", 30, true, 0),
            FrictionItem(3, "回复咨询", "工作", 10, true, 0),
        )
        val logs = listOf(
            log(1, 15, 100),
            log(1, 15, 200),
            log(2, 30, 300),
            log(3, 10, 400),
        )
        assertEquals(70, spanStat(logs).minutes)
        assertEquals(4, spanStat(logs).count)

        val byCategory = statsByCategory(logs, items)
        assertEquals(listOf("工作", "数据处理"), byCategory.map { it.category })
        assertEquals(40, byCategory[0].minutes)
        assertEquals(3, byCategory[0].count)
    }

    @Test
    fun trendPercent_handlesEmptyPrevious() {
        assertEquals(22, trendPercent(61, 50))
        assertEquals(-100, trendPercent(0, 50))
        assertNull(trendPercent(10, 0))
    }
}
