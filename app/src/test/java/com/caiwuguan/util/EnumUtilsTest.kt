package com.caiwuguan.util

import com.caiwuguan.domain.model.InsightType
import com.caiwuguan.domain.model.Severity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EnumUtilsTest {

    @Test
    fun `insight type conversion is safe`() {
        assertEquals(InsightType.MONTHLY_REPORT, "MONTHLY_REPORT".toInsightTypeOrDefault())
        assertEquals(InsightType.PERSONALIZED_TIP, "UNKNOWN".toInsightTypeOrDefault())
        assertNull("UNKNOWN".toInsightTypeOrNull())
    }

    @Test
    fun `severity conversion is safe`() {
        assertEquals(Severity.WARNING, "WARNING".toSeverityOrDefault())
        assertEquals(Severity.INFO, "UNKNOWN".toSeverityOrDefault())
        assertNull("UNKNOWN".toSeverityOrNull())
    }
}
