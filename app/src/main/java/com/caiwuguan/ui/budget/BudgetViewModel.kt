package com.caiwuguan.ui.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.caiwuguan.data.db.dao.BillDao
import com.caiwuguan.domain.model.Budget
import com.caiwuguan.domain.model.Category
import com.caiwuguan.domain.repository.BudgetRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class BudgetItem(
    val budget: Budget,
    val spent: Long,
    val remaining: Long
) {
    val progress: Float get() = if (budget.amount > 0) (spent.toFloat() / budget.amount).coerceIn(0f, 1f) else 0f
    val isOverBudget: Boolean get() = spent > budget.amount
}

@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val budgetRepository: BudgetRepository,
    private val billDao: BillDao
) : ViewModel() {

    private val calendar = Calendar.getInstance()
    private val currentYear = calendar.get(Calendar.YEAR)
    private val currentMonth = calendar.get(Calendar.MONTH) + 1

    private val _selectedYear = MutableStateFlow(currentYear)
    val selectedYear: StateFlow<Int> = _selectedYear.asStateFlow()

    private val _selectedMonth = MutableStateFlow(currentMonth)
    val selectedMonth: StateFlow<Int> = _selectedMonth.asStateFlow()

    private val _showAddDialog = MutableStateFlow(false)
    val showAddDialog: StateFlow<Boolean> = _showAddDialog.asStateFlow()

    private val _editingBudget = MutableStateFlow<Budget?>(null)
    val editingBudget: StateFlow<Budget?> = _editingBudget.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    val budgets: StateFlow<List<BudgetItem>> = combine(
        _selectedYear,
        _selectedMonth
    ) { year, month ->
        year to month
    }.combine(budgetRepository.getAll()) { (year, month), budgets ->
        val filtered = budgets.filter { it.year == year && it.month == month }
        filtered.map { budget ->
            val dayStart = Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month - 1)
                set(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis

            val dayEnd = Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month - 1)
                set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
                set(Calendar.MILLISECOND, 999)
            }.timeInMillis

            val spent = billDao.getExpenseByCategory(budget.category.name, dayStart, dayEnd) ?: 0L
            BudgetItem(budget = budget, spent = spent, remaining = budget.amount - spent)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectMonth(year: Int, month: Int) {
        _selectedYear.value = year
        _selectedMonth.value = month
    }

    fun showAddDialog() {
        _editingBudget.value = null
        _showAddDialog.value = true
    }

    fun showEditDialog(budget: Budget) {
        _editingBudget.value = budget
        _showAddDialog.value = true
    }

    fun dismissDialog() {
        _showAddDialog.value = false
        _editingBudget.value = null
    }

    fun saveBudget(category: Category, amount: Long) {
        if (amount <= 0L || _isSaving.value) return

        // 在挂起前快照状态，避免查询/保存期间用户取消对话框导致编辑态丢失。
        val editing = _editingBudget.value
        val budget = Budget(
            id = editing?.id ?: 0,
            category = category,
            amount = amount,
            year = _selectedYear.value,
            month = _selectedMonth.value,
            createdAt = editing?.createdAt ?: System.currentTimeMillis()
        )

        _isSaving.value = true
        viewModelScope.launch {
            try {
                budgetRepository.save(budget)
                dismissDialog()
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun deleteBudget(budget: Budget) {
        viewModelScope.launch {
            budgetRepository.delete(budget)
        }
    }
}
