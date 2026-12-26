package com.caiwuguan.ai

import com.caiwuguan.ai.deepseek.DeepSeekClient
import com.caiwuguan.ai.deepseek.DeepSeekException
import com.caiwuguan.domain.model.InsightType
import com.caiwuguan.domain.model.Severity
import com.caiwuguan.domain.repository.BillRepository
import com.caiwuguan.domain.repository.BudgetRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AiInsightGeneratorTest {

    private lateinit var deepSeekClient: DeepSeekClient
    private lateinit var billRepository: BillRepository
    private lateinit var budgetRepository: BudgetRepository
    private lateinit var aiMemoryManager: AiMemoryManager
    private lateinit var generator: AiInsightGenerator

    @Before
    fun setup() {
        deepSeekClient = mockk()
        billRepository = mockk()
        budgetRepository = mockk()
        aiMemoryManager = mockk()

        every { billRepository.getTotalExpense(any(), any()) } returns flowOf(0L)
        every { billRepository.getTotalIncome(any(), any()) } returns flowOf(0L)
        every { billRepository.getCategoryBreakdown(any(), any()) } returns flowOf(emptyMap())
        every { billRepository.getRecentBills(any(), any(), any()) } returns flowOf(emptyList())
        every { budgetRepository.getByPeriod(any(), any()) } returns flowOf(emptyList())
        coEvery { aiMemoryManager.buildMemoryContext() } returns ""

        generator = AiInsightGenerator(
            deepSeekClient,
            billRepository,
            budgetRepository,
            aiMemoryManager
        )
    }

    @Test
    fun `valid json produces insights and uses safe severity fallback`() = runTest {
        coEvery { deepSeekClient.chat(any(), any(), any()) } returns Result.success(
            """
            [
              {"type":"MONTHLY_REPORT","title":"月报","content":"内容","severity":"UNKNOWN"},
              {"type":"NOT_A_TYPE","title":"忽略","content":"忽略","severity":"INFO"}
            ]
            """.trimIndent()
        )

        val result = generator.generateMonthlyInsights(2026, 12)

        assertTrue(result is MonthlyInsightsResult.Success)
        val insight = (result as MonthlyInsightsResult.Success).insights.single()
        assertEquals(InsightType.MONTHLY_REPORT, insight.type)
        assertEquals(Severity.INFO, insight.severity)
        coVerify { deepSeekClient.chat(any(), 2048, true) }
        coVerify { billRepository.getRecentBills(10, any(), any()) }
    }

    @Test
    fun `empty array is successful no insights`() = runTest {
        coEvery { deepSeekClient.chat(any(), any(), any()) } returns Result.success("[]")

        val result = generator.generateMonthlyInsights(2026, 12)

        assertTrue(result is MonthlyInsightsResult.Success)
        assertTrue((result as MonthlyInsightsResult.Success).insights.isEmpty())
    }

    @Test
    fun `malformed json is parse failure`() = runTest {
        coEvery { deepSeekClient.chat(any(), any(), any()) } returns Result.success("not-json")

        val result = generator.generateMonthlyInsights(2026, 12)

        assertEquals(
            MonthlyInsightsResult.Failure(InsightGenerationError.PARSE),
            result
        )
    }

    @Test
    fun `auth failure is not retried as generic api error`() = runTest {
        coEvery { deepSeekClient.chat(any(), any(), any()) } returns Result.failure(
            DeepSeekException("invalid key", httpCode = 401)
        )

        val result = generator.generateMonthlyInsights(2026, 12)

        assertEquals(
            MonthlyInsightsResult.Failure(InsightGenerationError.AUTH),
            result
        )
    }

    @Test
    fun `fenced json is accepted`() = runTest {
        coEvery { deepSeekClient.chat(any(), any(), any()) } returns Result.success(
            """
            ```json
            [{"type":"BUDGET_ALERT","title":"预算","content":"注意","severity":"WARNING"}]
            ```
            """.trimIndent()
        )

        val result = generator.generateMonthlyInsights(2026, 12)

        assertTrue(result is MonthlyInsightsResult.Success)
        assertEquals(InsightType.BUDGET_ALERT, (result as MonthlyInsightsResult.Success).insights.single().type)
    }
}
