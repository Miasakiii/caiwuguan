package com.caiwuguan.util

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale

object DateUtils {

    private val DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    private val DATETIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
    private val TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm")
    private val FRIENDLY_MONTH_DAY = DateTimeFormatter.ofPattern("M月d日")
    private val FRIENDLY_FULL_DATE = DateTimeFormatter.ofPattern("yyyy年M月d日")
    private val DAY_HEADER_FORMAT = DateTimeFormatter.ofPattern("M月d日 EEEE", Locale.CHINESE)
    private val zoneId = ZoneId.systemDefault()

    /**
     * 获取某一月的第一天时间戳
     */
    fun getMonthStart(year: Int = Calendar.getInstance().get(Calendar.YEAR),
                      month: Int = Calendar.getInstance().get(Calendar.MONTH)): Long {
        val cal = Calendar.getInstance()
        cal.set(year, month, 1, 0, 0, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    /**
     * 获取某一月的最后一天时间戳
     */
    fun getMonthEnd(year: Int = Calendar.getInstance().get(Calendar.YEAR),
                    month: Int = Calendar.getInstance().get(Calendar.MONTH)): Long {
        val cal = Calendar.getInstance()
        cal.set(year, month + 1, 0, 23, 59, 59)
        cal.set(Calendar.MILLISECOND, 999)
        return cal.timeInMillis
    }

    /**
     * 获取今天的开始时间戳
     */
    fun getDayStart(timestamp: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = timestamp
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    /**
     * 获取今天的结束时间戳
     */
    fun getDayEnd(timestamp: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = timestamp
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
        return cal.timeInMillis
    }

    /**
     * 判断是否是今天
     */
    fun isToday(timestamp: Long): Boolean {
        val cal = Calendar.getInstance()
        cal.timeInMillis = timestamp
        val today = Calendar.getInstance()
        return cal.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                cal.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)
    }

    /**
     * 判断是否是本月
     */
    fun isThisMonth(timestamp: Long): Boolean {
        val cal = Calendar.getInstance()
        cal.timeInMillis = timestamp
        val now = Calendar.getInstance()
        return cal.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                cal.get(Calendar.MONTH) == now.get(Calendar.MONTH)
    }

    /**
     * 判断是否是昨天
     */
    fun isYesterday(timestamp: Long): Boolean {
        val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
        return cal.get(Calendar.YEAR) == yesterday.get(Calendar.YEAR) &&
                cal.get(Calendar.DAY_OF_YEAR) == yesterday.get(Calendar.DAY_OF_YEAR)
    }

    /**
     * 格式化日期为字符串
     */
    fun formatDate(timestamp: Long): String {
        return if (isToday(timestamp)) {
            "今天"
        } else {
            DATE_FORMAT.format(Instant.ofEpochMilli(timestamp).atZone(zoneId))
        }
    }

    /**
     * 格式化时间为字符串
     */
    fun formatTime(timestamp: Long): String {
        return TIME_FORMAT.format(Instant.ofEpochMilli(timestamp).atZone(zoneId))
    }

    /**
     * 格式化日期时间为字符串
     */
    fun formatDateTime(timestamp: Long): String {
        return DATETIME_FORMAT.format(Instant.ofEpochMilli(timestamp).atZone(zoneId))
    }

    /**
     * 账单列表的分组标题："今天 · 12月25日 星期五" / "昨天 · …"，更早的日期只显示"月日 星期"。
     */
    fun formatDayHeader(timestamp: Long): String {
        val date = Instant.ofEpochMilli(timestamp).atZone(zoneId).toLocalDate()
        val base = DAY_HEADER_FORMAT.format(date)
        val today = LocalDate.now(zoneId)
        return when (date) {
            today -> "今天 · $base"
            today.minusDays(1) -> "昨天 · $base"
            else -> base
        }
    }

    /**
     * 表单里展示用的日期文案：今天 / 昨天 / M月d日（跨年时带年份）
     */
    fun formatFriendlyDate(timestamp: Long): String {
        if (isToday(timestamp)) return "今天"
        if (isYesterday(timestamp)) return "昨天"
        val date = Instant.ofEpochMilli(timestamp).atZone(zoneId)
        val thisYear = Calendar.getInstance().get(Calendar.YEAR)
        return if (date.year == thisYear) {
            FRIENDLY_MONTH_DAY.format(date)
        } else {
            FRIENDLY_FULL_DATE.format(date)
        }
    }

    /**
     * Material3 DatePicker 用"UTC 零点毫秒"表示选中的那一天。
     * 把本地时间戳换成 DatePicker 需要的初值，避免东八区的凌晨被显示成前一天。
     */
    fun toPickerMillis(timestamp: Long): Long {
        return Instant.ofEpochMilli(timestamp).atZone(zoneId).toLocalDate()
            .atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }

    /**
     * 把 DatePicker 返回的 [pickerUtcMillis] 所指的日期套到 [timestamp] 上，保留原有的时分秒。
     * 直接使用 DatePicker 的返回值会把时间变成 UTC 零点（东八区即 08:00）。
     */
    fun withDateOf(timestamp: Long, pickerUtcMillis: Long): Long {
        val date = Instant.ofEpochMilli(pickerUtcMillis).atZone(ZoneOffset.UTC).toLocalDate()
        val time = Instant.ofEpochMilli(timestamp).atZone(zoneId).toLocalTime()
        return date.atTime(time).atZone(zoneId).toInstant().toEpochMilli()
    }

    /**
     * 获取月份名称
     */
    fun getMonthName(month: Int): String {
        val months = arrayOf("一月", "二月", "三月", "四月", "五月", "六月",
            "七月", "八月", "九月", "十月", "十一月", "十二月")
        return months.getOrElse(month) { "未知" }
    }

    /**
     * 获取两个日期之间的月份列表
     */
    fun getMonthsBetween(startTimestamp: Long, endTimestamp: Long): List<Pair<Int, Int>> {
        val result = mutableListOf<Pair<Int, Int>>()
        val startCal = Calendar.getInstance().apply { timeInMillis = startTimestamp }
        val endCal = Calendar.getInstance().apply { timeInMillis = endTimestamp }

        while (startCal.get(Calendar.YEAR) < endCal.get(Calendar.YEAR) ||
               startCal.get(Calendar.MONTH) <= endCal.get(Calendar.MONTH)) {
            result.add(Pair(startCal.get(Calendar.YEAR), startCal.get(Calendar.MONTH)))
            startCal.add(Calendar.MONTH, 1)
            if (startCal.get(Calendar.YEAR) > endCal.get(Calendar.YEAR)) break
        }
        return result
    }
}
