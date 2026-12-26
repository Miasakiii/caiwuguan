package com.caiwuguan.ui.bill

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BillFormInputTest {

    // ========== sanitizeAmountInput ==========

    @Test
    fun `sanitize keeps at most two decimals`() {
        assertEquals("12.34", sanitizeAmountInput("12.345"))
        assertEquals("0.56", sanitizeAmountInput("0.567"))
    }

    @Test
    fun `sanitize drops non numeric characters`() {
        assertEquals("12.5", sanitizeAmountInput("1a2.5元"))
        assertEquals("", sanitizeAmountInput("abc"))
    }

    @Test
    fun `sanitize keeps only the first dot`() {
        assertEquals("12.35", sanitizeAmountInput("12..35"))
    }

    @Test
    fun `sanitize expands a leading dot`() {
        assertEquals("0.5", sanitizeAmountInput(".5"))
    }

    // ========== toValidCents / centsToInput ==========

    @Test
    fun `toValidCents converts yuan string to cents`() {
        assertEquals(1234L, "12.34".toValidCents())
        assertEquals(100L, "1".toValidCents())
        assertEquals(5L, "0.05".toValidCents())
    }

    @Test
    fun `toValidCents rejects zero blank and garbage`() {
        assertNull("0".toValidCents())
        assertNull("0.00".toValidCents())
        assertNull("".toValidCents())
        assertNull("abc".toValidCents())
    }

    @Test
    fun `centsToInput produces parseable yuan string`() {
        assertEquals("35.00", centsToInput(3500))
        assertEquals("1234.56", centsToInput(123456))
        assertEquals(123456L, centsToInput(123456).toValidCents())
    }
}
