package com.caiwuguan.ui.budget

import com.caiwuguan.data.db.dao.BillDao
import com.caiwuguan.domain.model.Budget
import com.caiwuguan.domain.model.Category
import com.caiwuguan.domain.repository.BudgetRepository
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
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BudgetViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var budgetRepository: BudgetRepository
    private lateinit var billDao: BillDao
    private lateinit var viewModel: BudgetViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
        budgetRepository = mockk(relaxed = true)
        billDao = mockk(relaxed = true)
        every { budgetRepository.getAll() } returns flowOf(emptyList())
        coEvery { budgetRepository.save(any()) } returns 1L
        viewModel = BudgetViewModel(budgetRepository, billDao)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `rapid duplicate save clicks only persist once`() = runTest(dispatcher) {
        viewModel.showAddDialog()

        viewModel.saveBudget(Category.FOOD, 1200L)
        viewModel.saveBudget(Category.FOOD, 1200L)
        advanceUntilIdle()

        coVerify(exactly = 1) { budgetRepository.save(match { it.category == Category.FOOD && it.amount == 1200L }) }
        assertFalse(viewModel.isSaving.value)
        assertFalse(viewModel.showAddDialog.value)
    }

    @Test
    fun `save snapshots editing budget before coroutine starts`() = runTest(dispatcher) {
        val editing = Budget(
            id = 42L,
            category = Category.FOOD,
            amount = 1000L,
            year = 2026,
            month = 12
        )
        viewModel.showEditDialog(editing)

        viewModel.saveBudget(Category.TRANSPORT, 2500L)
        viewModel.dismissDialog()
        advanceUntilIdle()

        coVerify(exactly = 1) {
            budgetRepository.save(match {
                it.id == 42L && it.category == Category.TRANSPORT && it.amount == 2500L
            })
        }
        assertEquals(false, viewModel.showAddDialog.value)
    }
}
