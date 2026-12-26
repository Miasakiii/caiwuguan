package com.caiwuguan.util

import org.junit.Assert.*
import org.junit.Test
import java.util.Calendar

class DateUtilsTest {

    // ========== getMonthStart / getMonthEnd ==========

    @Test
    fun `getMonthStart returns first day of month at midnight`() {
        val result = DateUtils.getMonthStart(2025, Calendar.JUNE)
        val cal = Calendar.getInstance().apply { timeInMillis = result }

        assertEquals(2025, cal.get(Calendar.YEAR))
        assertEquals(Calendar.JUNE, cal.get(Calendar.MONTH))
        assertEquals(1, cal.get(Calendar.DAY_OF_MONTH))
        assertEquals(0, cal.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, cal.get(Calendar.MINUTE))
        assertEquals(0, cal.get(Calendar.SECOND))
        assertEquals(0, cal.get(Calendar.MILLISECOND))
    }

    @Test
    fun `getMonthEnd returns last day of month at 23_59_59_999`() {
        val result = DateUtils.getMonthEnd(2025, Calendar.JUNE)
        val cal = Calendar.getInstance().apply { timeInMillis = result }

        assertEquals(2025, cal.get(Calendar.YEAR))
        assertEquals(Calendar.JUNE, cal.get(Calendar.MONTH))
        assertEquals(30, cal.get(Calendar.DAY_OF_MONTH))
        assertEquals(23, cal.get(Calendar.HOUR_OF_DAY))
        assertEquals(59, cal.get(Calendar.MINUTE))
        assertEquals(59, cal.get(Calendar.SECOND))
        assertEquals(999, cal.get(Calendar.MILLISECOND))
    }

    @Test
    fun `getMonthStart for February in leap year`() {
        val result = DateUtils.getMonthStart(2024, Calendar.FEBRUARY)
        val cal = Calendar.getInstance().apply { timeInMillis = result }

        assertEquals(1, cal.get(Calendar.DAY_OF_MONTH))
    }

    @Test
    fun `getMonthEnd for February in leap year returns 29th`() {
        val result = DateUtils.getMonthEnd(2024, Calendar.FEBRUARY)
        val cal = Calendar.getInstance().apply { timeInMillis = result }

        assertEquals(29, cal.get(Calendar.DAY_OF_MONTH))
    }

    @Test
    fun `getMonthEnd for February in non-leap year returns 28th`() {
        val result = DateUtils.getMonthEnd(2025, Calendar.FEBRUARY)
        val cal = Calendar.getInstance().apply { timeInMillis = result }

        assertEquals(28, cal.get(Calendar.DAY_OF_MONTH))
    }

    @Test
    fun `getMonthStart is before getMonthEnd`() {
        val start = DateUtils.getMonthStart(2025, Calendar.MARCH)
        val end = DateUtils.getMonthEnd(2025, Calendar.MARCH)
        assertTrue(start < end)
    }

    // ========== getDayStart / getDayEnd ==========

    @Test
    fun `getDayStart returns midnight of given timestamp`() {
        val noon = Calendar.getInstance().apply {
            set(2025, Calendar.JUNE, 15, 12, 30, 45)
            set(Calendar.MILLISECOND, 500)
        }.timeInMillis

        val result = DateUtils.getDayStart(noon)
        val cal = Calendar.getInstance().apply { timeInMillis = result }

        assertEquals(2025, cal.get(Calendar.YEAR))
        assertEquals(Calendar.JUNE, cal.get(Calendar.MONTH))
        assertEquals(15, cal.get(Calendar.DAY_OF_MONTH))
        assertEquals(0, cal.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, cal.get(Calendar.MINUTE))
        assertEquals(0, cal.get(Calendar.SECOND))
        assertEquals(0, cal.get(Calendar.MILLISECOND))
    }

    @Test
    fun `getDayEnd returns end of day of given timestamp`() {
        val morning = Calendar.getInstance().apply {
            set(2025, Calendar.JUNE, 15, 8, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val result = DateUtils.getDayEnd(morning)
        val cal = Calendar.getInstance().apply { timeInMillis = result }

        assertEquals(15, cal.get(Calendar.DAY_OF_MONTH))
        assertEquals(23, cal.get(Calendar.HOUR_OF_DAY))
        assertEquals(59, cal.get(Calendar.MINUTE))
        assertEquals(59, cal.get(Calendar.SECOND))
        assertEquals(999, cal.get(Calendar.MILLISECOND))
    }

    @Test
    fun `getDayStart is before getDayEnd for same input`() {
        val timestamp = System.currentTimeMillis()
        assertTrue(DateUtils.getDayStart(timestamp) < DateUtils.getDayEnd(timestamp))
    }

    // ========== isToday ==========

    @Test
    fun `isToday returns true for current timestamp`() {
        // 使用当前时间，午夜边界时仍为 true
        assertTrue(DateUtils.isToday(System.currentTimeMillis()))
    }

    @Test
    fun `isToday returns false for past date`() {
        // 使用 2025-01-01 正午，确保远离午夜边界
        val pastDate = Calendar.getInstance().apply {
            set(2025, Calendar.JANUARY, 1, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        assertFalse(DateUtils.isToday(pastDate))
    }

    @Test
    fun `isToday returns false for future date`() {
        // 使用 2099-12-31 正午，确保远离午夜边界
        val futureDate = Calendar.getInstance().apply {
            set(2099, Calendar.DECEMBER, 31, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        assertFalse(DateUtils.isToday(futureDate))
    }

    // ========== isThisMonth ==========

    @Test
    fun `isThisMonth returns true for current timestamp`() {
        assertTrue(DateUtils.isThisMonth(System.currentTimeMillis()))
    }

    @Test
    fun `isThisMonth returns false for past month`() {
        // 使用 2025-01-15 正午，确保不在当前月
        val pastMonth = Calendar.getInstance().apply {
            set(2025, Calendar.JANUARY, 15, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        assertFalse(DateUtils.isThisMonth(pastMonth))
    }

    // ========== formatDate ==========

    @Test
    fun `formatDate returns 今天 for today`() {
        val today = System.currentTimeMillis()
        assertEquals("今天", DateUtils.formatDate(today))
    }

    @Test
    fun `formatDate returns yyyy-MM-dd for past date`() {
        val pastDate = Calendar.getInstance().apply {
            set(2025, Calendar.JANUARY, 1, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val result = DateUtils.formatDate(pastDate)
        assertEquals("2025-01-01", result)
    }

    // ========== formatTime ==========

    @Test
    fun `formatTime returns HH_mm format`() {
        val timestamp = Calendar.getInstance().apply {
            set(2025, Calendar.JUNE, 15, 14, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val result = DateUtils.formatTime(timestamp)
        assertEquals("14:30", result)
    }

    // ========== formatDateTime ==========

    @Test
    fun `formatDateTime returns yyyy-MM-dd HH_mm format`() {
        val timestamp = Calendar.getInstance().apply {
            set(2025, Calendar.JUNE, 15, 9, 5, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val result = DateUtils.formatDateTime(timestamp)
        assertEquals("2025-06-15 09:05", result)
    }

    // ========== getMonthName ==========

    @Test
    fun `getMonthName returns Chinese month names`() {
        assertEquals("一月", DateUtils.getMonthName(0))
        assertEquals("六月", DateUtils.getMonthName(5))
        assertEquals("十二月", DateUtils.getMonthName(11))
    }

    @Test
    fun `getMonthName returns 未知 for invalid month`() {
        assertEquals("未知", DateUtils.getMonthName(-1))
        assertEquals("未知", DateUtils.getMonthName(12))
    }

    // ========== getMonthsBetween ==========

    @Test
    fun `getMonthsBetween returns single month when same month`() {
        val start = Calendar.getInstance().apply {
            set(2025, Calendar.JUNE, 1)
        }.timeInMillis
        val end = Calendar.getInstance().apply {
            set(2025, Calendar.JUNE, 30)
        }.timeInMillis

        val result = DateUtils.getMonthsBetween(start, end)
        assertEquals(1, result.size)
        assertEquals(Pair(2025, Calendar.JUNE), result[0])
    }

    @Test
    fun `getMonthsBetween returns correct months across year boundary`() {
        val start = Calendar.getInstance().apply {
            set(2024, Calendar.NOVEMBER, 1)
        }.timeInMillis
        val end = Calendar.getInstance().apply {
            set(2025, Calendar.FEBRUARY, 1)
        }.timeInMillis

        val result = DateUtils.getMonthsBetween(start, end)
        assertEquals(4, result.size)
        assertEquals(Pair(2024, Calendar.NOVEMBER), result[0])
        assertEquals(Pair(2024, Calendar.DECEMBER), result[1])
        assertEquals(Pair(2025, Calendar.JANUARY), result[2])
        assertEquals(Pair(2025, Calendar.FEBRUARY), result[3])
    }

    @Test
    fun `getMonthsBetween includes both start and end month`() {
        val start = Calendar.getInstance().apply {
            set(2025, Calendar.MARCH, 15)
        }.timeInMillis
        val end = Calendar.getInstance().apply {
            set(2025, Calendar.MAY, 20)
        }.timeInMillis

        val result = DateUtils.getMonthsBetween(start, end)
        assertEquals(3, result.size)
        assertEquals(Pair(2025, Calendar.MARCH), result.first())
        assertEquals(Pair(2025, Calendar.MAY), result.last())
    }

    // ========== getMonthEnd 跨年 ==========

    @Test
    fun `getMonthEnd for December returns Dec 31`() {
        val result = DateUtils.getMonthEnd(2025, Calendar.DECEMBER)
        val cal = Calendar.getInstance().apply { timeInMillis = result }

        assertEquals(Calendar.DECEMBER, cal.get(Calendar.MONTH))
        assertEquals(31, cal.get(Calendar.DAY_OF_MONTH))
        assertEquals(23, cal.get(Calendar.HOUR_OF_DAY))
        assertEquals(59, cal.get(Calendar.MINUTE))
    }

    // ========== getMonthsBetween 边界 ==========

    @Test
    fun `getMonthsBetween returns empty when start after end`() {
        val start = Calendar.getInstance().apply {
            set(2025, Calendar.MAY, 1)
        }.timeInMillis
        val end = Calendar.getInstance().apply {
            set(2025, Calendar.MARCH, 1)
        }.timeInMillis

        val result = DateUtils.getMonthsBetween(start, end)
        assertTrue(result.isEmpty())
    }

    // ========== formatDayHeader ==========

    @Test
    fun `formatDayHeader prefixes 今天 for today`() {
        assertTrue(DateUtils.formatDayHeader(System.currentTimeMillis()).startsWith("今天 · "))
    }

    @Test
    fun `formatDayHeader prefixes 昨天 for yesterday`() {
        val yesterday = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -1)
            set(Calendar.HOUR_OF_DAY, 12)
        }.timeInMillis
        assertTrue(DateUtils.formatDayHeader(yesterday).startsWith("昨天 · "))
    }

    @Test
    fun `formatDayHeader has no prefix for older dates`() {
        val older = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -10)
            set(Calendar.HOUR_OF_DAY, 12)
        }.timeInMillis
        assertFalse(DateUtils.formatDayHeader(older).startsWith("今天"))
        assertFalse(DateUtils.formatDayHeader(older).startsWith("昨天"))
    }

    // ========== isYesterday / formatFriendlyDate ==========

    @Test
    fun `isYesterday returns true for previous day`() {
        val yesterday = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -1)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
        }.timeInMillis

        assertTrue(DateUtils.isYesterday(yesterday))
        assertEquals("昨天", DateUtils.formatFriendlyDate(yesterday))
    }

    @Test
    fun `isYesterday returns false for today`() {
        assertFalse(DateUtils.isYesterday(System.currentTimeMillis()))
    }

    @Test
    fun `formatFriendlyDate returns M月d日 within the same year`() {
        // 1 月初时"今年的日期"可能恰好是今天或昨天，这种边界下跳过
        val now = Calendar.getInstance()
        org.junit.Assume.assumeFalse(
            now.get(Calendar.MONTH) == Calendar.JANUARY && now.get(Calendar.DAY_OF_MONTH) <= 3
        )
        val earlierThisYear = Calendar.getInstance().apply {
            set(now.get(Calendar.YEAR), Calendar.JANUARY, 2, 12, 0, 0)
        }.timeInMillis

        assertEquals("1月2日", DateUtils.formatFriendlyDate(earlierThisYear))
    }

    @Test
    fun `formatFriendlyDate includes year for other years`() {
        val date = Calendar.getInstance().apply {
            set(2020, Calendar.JANUARY, 2, 12, 0, 0)
        }.timeInMillis

        assertEquals("2020年1月2日", DateUtils.formatFriendlyDate(date))
    }

    // ========== toPickerMillis / withDateOf ==========

    @Test
    fun `picker round trip keeps the same instant`() {
        val original = Calendar.getInstance().apply {
            set(2025, Calendar.JUNE, 15, 14, 30, 45)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        assertEquals(original, DateUtils.withDateOf(original, DateUtils.toPickerMillis(original)))
    }

    @Test
    fun `withDateOf changes the date but keeps time of day`() {
        val original = Calendar.getInstance().apply {
            set(2025, Calendar.JUNE, 15, 14, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val otherDay = Calendar.getInstance().apply {
            set(2025, Calendar.JULY, 1, 3, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val result = DateUtils.withDateOf(original, DateUtils.toPickerMillis(otherDay))
        val cal = Calendar.getInstance().apply { timeInMillis = result }

        assertEquals(Calendar.JULY, cal.get(Calendar.MONTH))
        assertEquals(1, cal.get(Calendar.DAY_OF_MONTH))
        assertEquals(14, cal.get(Calendar.HOUR_OF_DAY))
        assertEquals(30, cal.get(Calendar.MINUTE))
    }

    @Test
    fun `withDateOf maps UTC midnight to local date start when time is midnight`() {
        // DatePicker 对 2025-06-15 的返回值是 UTC 零点；原有时间是 00:00 时结果应为本地 6 月 15 日零点
        val midnightSomeDay = Calendar.getInstance().apply {
            set(2025, Calendar.MARCH, 20, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val pickerUtcMidnight = java.time.LocalDate.of(2025, 6, 15)
            .atStartOfDay(java.time.ZoneOffset.UTC).toInstant().toEpochMilli()

        val result = DateUtils.withDateOf(midnightSomeDay, pickerUtcMidnight)
        val cal = Calendar.getInstance().apply { timeInMillis = result }

        assertEquals(2025, cal.get(Calendar.YEAR))
        assertEquals(Calendar.JUNE, cal.get(Calendar.MONTH))
        assertEquals(15, cal.get(Calendar.DAY_OF_MONTH))
        assertEquals(0, cal.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, cal.get(Calendar.MINUTE))
    }
}
