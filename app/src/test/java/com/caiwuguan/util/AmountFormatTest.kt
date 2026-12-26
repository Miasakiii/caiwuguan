package com.caiwuguan.util

import org.junit.Assert.assertEquals
import org.junit.Test

class AmountFormatTest {

    @Test
    fun `format keeps two decimals`() {
        assertEquals("0.00", AmountFormat.format(0))
        assertEquals("0.05", AmountFormat.format(5))
        assertEquals("0.50", AmountFormat.format(50))
        assertEquals("35.00", AmountFormat.format(3500))
    }

    @Test
    fun `format adds thousands separators`() {
        assertEquals("999.99", AmountFormat.format(99999))
        assertEquals("1,000.00", AmountFormat.format(100000))
        assertEquals("1,234.56", AmountFormat.format(123456))
        assertEquals("12,345,678.90", AmountFormat.format(1234567890))
    }

    @Test
    fun `format puts sign before number`() {
        assertEquals("-1.50", AmountFormat.format(-150))
        assertEquals("-1,234.56", AmountFormat.format(-123456))
    }

    @Test
    fun `formatWithSymbol puts sign before symbol`() {
        assertEquals("¥1,234.56", AmountFormat.formatWithSymbol(123456))
        assertEquals("-¥1.50", AmountFormat.formatWithSymbol(-150))
    }

    @Test
    fun `formatWithSymbol handles Long MIN_VALUE without double sign`() {
        assertEquals(
            "-¥92,233,720,368,547,758.08",
            AmountFormat.formatWithSymbol(Long.MIN_VALUE)
        )
    }

    @Test
    fun `compactYuan switches to 万 at ten thousand`() {
        assertEquals("0", AmountFormat.compactYuan(0))
        assertEquals("1234", AmountFormat.compactYuan(123400))
        assertEquals("9999", AmountFormat.compactYuan(999900))
        assertEquals("1万", AmountFormat.compactYuan(1_000_000))
        assertEquals("1.2万", AmountFormat.compactYuan(1_234_500))
        assertEquals("123.5万", AmountFormat.compactYuan(123_456_700))
    }
}
