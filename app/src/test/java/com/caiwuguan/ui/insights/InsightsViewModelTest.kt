package com.caiwuguan.ui.insights

import com.caiwuguan.ai.AiInsightGenerator
import com.caiwuguan.ai.InsightGenerationError
import com.caiwuguan.ai.MonthlyInsightsResult
import com.caiwuguan.domain.model.AiInsight
import com.caiwuguan.domain.model.InsightType
import com.caiwuguan.domain.repository.AiInsightRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class InsightsViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var repository: AiInsightRepository
    private lateinit var generator: AiInsightGenerator
    private lateinit var viewModel: InsightsViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
        repository = mockk(relaxed = true)
        generator = mockk()
        every { repository.getByYearMonth(any(), any()) } returns flowOf(emptyList())
        viewModel = InsightsViewModel(repository, generator)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `rapid generate clicks only run once`() = runTest(dispatcher) {
        coEvery { generator.generateMonthlyInsights(any(), any()) } returns
            MonthlyInsightsResult.Success(emptyList())

        viewModel.refreshInsights()
        viewModel.refreshInsights()
        advanceUntilIdle()

        coVerify(exactly = 1) { generator.generateMonthlyInsights(any(), any()) }
        assertFalse(viewModel.isGenerating.value)
    }

    @Test
    fun `failure is exposed and empty success does not write`() = runTest(dispatcher) {
        coEvery { generator.generateMonthlyInsights(any(), any()) } returns
            MonthlyInsightsResult.Failure(InsightGenerationError.NETWORK)

        viewModel.refreshInsights()
        advanceUntilIdle()

        assertEquals(InsightGenerationError.NETWORK, viewModel.generationError.value)
        coVerify(exactly = 0) { repository.replaceMonthlyInsights(any(), any(), any()) }
    }

    @Test
    fun `successful insights replace same month`() = runTest(dispatcher) {
        val insight = AiInsight(
            type = InsightType.MONTHLY_REPORT,
            title = "月报",
            content = "内容",
            year = viewModel.currentYear.value,
            month = viewModel.currentMonth.value
        )
        coEvery { generator.generateMonthlyInsights(any(), any()) } returns
            MonthlyInsightsResult.Success(listOf(insight))

        viewModel.refreshInsights()
        advanceUntilIdle()

        coVerify(exactly = 1) {
            repository.replaceMonthlyInsights(
                viewModel.currentYear.value,
                viewModel.currentMonth.value,
                listOf(insight)
            )
        }
        assertNull(viewModel.generationError.value)
    }
}
