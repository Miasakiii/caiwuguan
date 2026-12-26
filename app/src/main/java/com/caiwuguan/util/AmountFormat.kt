package com.caiwuguan.util

import java.util.Locale

/**
 * 金额展示格式化（内部金额单位为分）。
 *
 * 展示层统一走这里：带千分位、固定两位小数，如 123456 -> "1,234.56"。
 * 输入框用的纯数字串（需要能被 BigDecimal 解析）不要用这个函数。
 */
object AmountFormat {

    /** "1,234.56"；负数前置负号 */
    fun format(cents: Long): String {
        val negative = cents < 0
        val abs = java.lang.Math.abs(cents)
        // 用无符号除法：Long.MIN_VALUE 取反仍是负数，按无符号解释才得到正确 magnitude
        val yuan = java.lang.Long.divideUnsigned(abs, 100)
        val fen = java.lang.Long.remainderUnsigned(abs, 100)
        val sign = if (negative) "-" else ""
        return "$sign${groupThousands(yuan)}.${fen.toString().padStart(2, '0')}"
    }

    /** "¥1,234.56"；负数为 "-¥1,234.56" */
    fun formatWithSymbol(cents: Long, symbol: String = "¥"): String {
        val formatted = format(cents)
        return if (formatted.startsWith("-")) {
            "-$symbol${formatted.substring(1)}"
        } else {
            "$symbol$formatted"
        }
    }

    /**
     * 图表坐标轴用的紧凑格式：万元以下取整（"1234"），万元以上保留一位小数（"1.2万"）。
     * 不带货币符号。
     */
    fun compactYuan(cents: Long): String {
        val yuan = cents / 100
        return if (yuan >= 10_000) {
            val wan = yuan / 10_000.0
            // 恰好整数万时不带小数
            if (wan == wan.toLong().toDouble()) "${wan.toLong()}万" else "${String.format(Locale.ROOT, "%.1f", wan)}万"
        } else {
            yuan.toString()
        }
    }

    private fun groupThousands(value: Long): String {
        val digits = value.toString()
        if (digits.length <= 3) return digits
        val sb = StringBuilder()
        val firstGroupLength = digits.length % 3
        if (firstGroupLength > 0) {
            sb.append(digits, 0, firstGroupLength)
        }
        var i = firstGroupLength
        while (i < digits.length) {
            if (sb.isNotEmpty()) sb.append(',')
            sb.append(digits, i, i + 3)
            i += 3
        }
        return sb.toString()
    }
}
