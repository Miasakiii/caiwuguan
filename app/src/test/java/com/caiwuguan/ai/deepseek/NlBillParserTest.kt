package com.caiwuguan.ai.deepseek

import com.caiwuguan.domain.model.BillType
import com.caiwuguan.domain.model.Category
import org.junit.Assert.assertEquals
import org.junit.Test

class NlBillParserTest {

    private val parser = NlBillParser(
        deepSeekClient = io.mockk.mockk(relaxed = true)
    )

    @Test
    fun `toAmount avoids floating point truncation for 0_29`() {
        assertEquals(29L, parser.toAmount(0.29))
    }

    @Test
    fun `toAmount converts common decimal amounts accurately`() {
        assertEquals(3510L, parser.toAmount(35.1))
        assertEquals(1999L, parser.toAmount(19.99))
        assertEquals(10000L, parser.toAmount(100.0))
        assertEquals(0L, parser.toAmount(0.0))
    }

    @Test
    fun `toBillType maps Chinese and English values`() {
        assertEquals(BillType.EXPENSE, parser.toBillType("expense"))
        assertEquals(BillType.EXPENSE, parser.toBillType("支出"))
        assertEquals(BillType.INCOME, parser.toBillType("income"))
        assertEquals(BillType.INCOME, parser.toBillType("收入"))
        assertEquals(BillType.EXPENSE, parser.toBillType("unknown"))
    }

    @Test
    fun `toCategory parses case-insensitively with fallback`() {
        assertEquals(Category.FOOD, parser.toCategory("food"))
        assertEquals(Category.TRANSPORT, parser.toCategory("TRANSPORT"))
        assertEquals(Category.OTHER, parser.toCategory("nonexistent"))
    }
}
