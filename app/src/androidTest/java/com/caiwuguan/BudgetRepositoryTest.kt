package com.caiwuguan

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.caiwuguan.data.db.database.AppDatabase
import com.caiwuguan.data.repository.BudgetRepositoryImpl
import com.caiwuguan.domain.model.Budget
import com.caiwuguan.domain.model.Category
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BudgetRepositoryTest {

    private lateinit var database: AppDatabase
    private lateinit var repository: BudgetRepositoryImpl

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
        repository = BudgetRepositoryImpl(database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun saveNewBudgetInsertsOneRow() = runTest {
        val id = repository.save(
            Budget(category = Category.FOOD, amount = 1000L, year = 2026, month = 12)
        )

        val budgets = repository.getByPeriod(2026, 12).first()
        assertEquals(1, budgets.size)
        assertEquals(id, budgets.single().id)
        assertEquals(1000L, budgets.single().amount)
    }

    @Test
    fun saveSameCategoryUpdatesExistingRow() = runTest {
        val firstId = repository.save(
            Budget(category = Category.FOOD, amount = 1000L, year = 2026, month = 12)
        )
        val secondId = repository.save(
            Budget(category = Category.FOOD, amount = 2000L, year = 2026, month = 12)
        )

        val budgets = repository.getByPeriod(2026, 12).first()
        assertEquals(firstId, secondId)
        assertEquals(1, budgets.size)
        assertEquals(2000L, budgets.single().amount)
    }

    @Test
    fun editingIntoExistingCategoryMergesWithoutDuplicate() = runTest {
        val foodId = repository.save(
            Budget(category = Category.FOOD, amount = 1000L, year = 2026, month = 12)
        )
        val transportId = repository.save(
            Budget(category = Category.TRANSPORT, amount = 1500L, year = 2026, month = 12)
        )

        val mergedId = repository.save(
            Budget(
                id = foodId,
                category = Category.TRANSPORT,
                amount = 2500L,
                year = 2026,
                month = 12
            )
        )

        val budgets = repository.getByPeriod(2026, 12).first()
        assertEquals(transportId, mergedId)
        assertEquals(1, budgets.size)
        assertEquals(Category.TRANSPORT, budgets.single().category)
        assertEquals(2500L, budgets.single().amount)
    }
}
