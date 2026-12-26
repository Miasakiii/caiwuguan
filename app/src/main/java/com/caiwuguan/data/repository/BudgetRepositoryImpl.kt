package com.caiwuguan.data.repository

import androidx.room.withTransaction
import com.caiwuguan.data.db.dao.BudgetDao
import com.caiwuguan.data.db.database.AppDatabase
import com.caiwuguan.data.db.entity.BudgetEntity
import com.caiwuguan.domain.model.Budget
import com.caiwuguan.domain.repository.BudgetRepository
import com.caiwuguan.util.toCategoryOrDefault
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BudgetRepositoryImpl @Inject constructor(
    private val database: AppDatabase
) : BudgetRepository {

    private val budgetDao: BudgetDao = database.budgetDao()

    override fun getAll(): Flow<List<Budget>> =
        budgetDao.getAll().map { list -> list.map { it.toDomain() } }

    override fun getByPeriod(year: Int, month: Int): Flow<List<Budget>> =
        budgetDao.getByPeriod(year, month).map { list -> list.map { it.toDomain() } }

    override suspend fun insert(budget: Budget): Long =
        budgetDao.insert(budget.toEntity())

    override suspend fun update(budget: Budget) =
        budgetDao.update(budget.toEntity())

    override suspend fun delete(budget: Budget) =
        budgetDao.delete(budget.toEntity())

    override suspend fun save(budget: Budget): Long = database.withTransaction {
        val periodBudgets = budgetDao.getByPeriodOnce(budget.year, budget.month)
        val conflict = periodBudgets.firstOrNull {
            it.category == budget.category.name && it.id != budget.id
        }

        when {
            budget.id != 0L && conflict != null -> {
                budgetDao.deleteById(budget.id)
                budgetDao.update(conflict.copy(amount = budget.amount))
                conflict.id
            }

            budget.id != 0L -> {
                val existing = periodBudgets.firstOrNull { it.id == budget.id }
                if (existing != null) {
                    budgetDao.update(
                        existing.copy(
                            category = budget.category.name,
                            amount = budget.amount
                        )
                    )
                    budget.id
                } else {
                    budgetDao.insert(budget.toEntity())
                }
            }

            else -> {
                val existing = periodBudgets.firstOrNull { it.category == budget.category.name }
                if (existing != null) {
                    budgetDao.update(existing.copy(amount = budget.amount))
                    existing.id
                } else {
                    budgetDao.insert(budget.toEntity())
                }
            }
        }
    }

    private fun BudgetEntity.toDomain() = Budget(
        id = id,
        category = category.toCategoryOrDefault(),
        amount = amount,
        period = period,
        year = year,
        month = month,
        createdAt = createdAt
    )

    private fun Budget.toEntity() = BudgetEntity(
        id = id,
        category = category.name,
        amount = amount,
        period = period,
        year = year,
        month = month,
        createdAt = createdAt
    )
}
