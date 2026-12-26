package com.caiwuguan.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.caiwuguan.domain.model.Category
import com.caiwuguan.domain.model.CategoryStatWithComparison
import com.caiwuguan.domain.model.ChartMode
import com.caiwuguan.domain.model.MonthlySummary
import com.caiwuguan.domain.model.StatsOverview
import com.caiwuguan.domain.repository.BillRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val repository: BillRepository
) : ViewModel() {

    private val _currentYear = MutableStateFlow(Calendar.getInstance().get(Calendar.YEAR))
    val currentYear: StateFlow<Int> = _currentYear.asStateFlow()

    private val _currentMonth = MutableStateFlow(Calendar.getInstance().get(Calendar.MONTH) + 1)
    val currentMonth: StateFlow<Int> = _currentMonth.asStateFlow()

    private val _overview = MutableStateFlow(StatsOverview(0, 0, 0, 0))
    val overview: StateFlow<StatsOverview> = _overview.asStateFlow()

    private val _monthlySummaries = MutableStateFlow<List<MonthlySummary>>(emptyList())
    val monthlySummaries: StateFlow<List<MonthlySummary>> = _monthlySummaries.asStateFlow()

    private val _chartMode = MutableStateFlow(ChartMode.EXPENSE)
    val chartMode: StateFlow<ChartMode> = _chartMode.asStateFlow()

    private val _categoryStatsWithComparison = MutableStateFlow<List<CategoryStatWithComparison>>(emptyList())
    val categoryStatsWithComparison: StateFlow<List<CategoryStatWithComparison>> = _categoryStatsWithComparison.asStateFlow()

    private val _dailyTrend = MutableStateFlow<Map<Int, Long>>(emptyMap())
    val dailyTrend: StateFlow<Map<Int, Long>> = _dailyTrend.asStateFlow()

    private var loadJobs: List<Job> = emptyList()

    init { loadAll() }

    fun previousMonth() {
        val totalMonths = _currentYear.value * 12 + _currentMonth.value - 2
        _currentYear.value = totalMonths / 12
        _currentMonth.value = totalMonths % 12 + 1
        loadAll()
    }

    fun nextMonth() {
        val totalMonths = _currentYear.value * 12 + _currentMonth.value
        _currentYear.value = totalMonths / 12
        _currentMonth.value = totalMonths % 12 + 1
        loadAll()
    }

    fun setChartMode(mode: ChartMode) {
        _chartMode.value = mode
    }

    private val now = Calendar.getInstance()

    /** 当前查看的是否是本月（非本月时页面显示"回到本月"入口） */
    val isCurrentMonth: Boolean
        get() = _currentYear.value == now.get(Calendar.YEAR) &&
                _currentMonth.value == now.get(Calendar.MONTH) + 1

    /** 跳到任意月份（月份选择器用），与账单页行为一致 */
    fun selectMonth(year: Int, month: Int) {
        if (year == _currentYear.value && month == _currentMonth.value) return
        _currentYear.value = year
        _currentMonth.value = month
        loadAll()
    }

    /** 回到本月 */
    fun resetToCurrentMonth() = selectMonth(now.get(Calendar.YEAR), now.get(Calendar.MONTH) + 1)

    private fun loadAll() {
        loadJobs.forEach { it.cancel() }
        loadJobs = listOf(
            viewModelScope.launch { loadMonthOverview() },
            viewModelScope.launch { loadYearlyData() },
            viewModelScope.launch { loadCategoryWithComparison() },
            viewModelScope.launch { loadDailyTrend() }
        )
    }

    private suspend fun loadMonthOverview() {
        val (start, end) = getMonthRange(_currentYear.value, _currentMonth.value)
        val expense = repository.getTotalExpense(start, end).first()
        val income = repository.getTotalIncome(start, end).first()

        val (yearStart, yearEnd) = getYearRange(_currentYear.value)
        val yearlyExpense = repository.getTotalExpense(yearStart, yearEnd).first()
        val elapsedMonths = calculateElapsedMonths(_currentYear.value, _currentMonth.value)
        val monthlyAvg = if (elapsedMonths > 0) yearlyExpense / elapsedMonths else 0L

        _overview.value = StatsOverview(
            expense = expense,
            income = income,
            balance = income - expense,
            monthlyAvgExpense = monthlyAvg
        )
    }

    private suspend fun loadYearlyData() {
        val (yearStart, yearEnd) = getYearRange(_currentYear.value)
        val breakdown = repository.getMonthlyBreakdownByType(yearStart, yearEnd)
        _monthlySummaries.value = (1..12).map { month ->
            val expense = breakdown.expenseByMonth[month] ?: 0L
            val income = breakdown.incomeByMonth[month] ?: 0L
            MonthlySummary(month, expense, income, income - expense)
        }
    }

    private suspend fun loadCategoryWithComparison() {
        val (currStart, currEnd) = getMonthRange(_currentYear.value, _currentMonth.value)
        val (prevStart, prevEnd) = getPreviousMonthRange(_currentYear.value, _currentMonth.value)

        val currBreakdown = repository.getCategoryBreakdownOnce(currStart, currEnd)
        val prevBreakdown = repository.getCategoryBreakdownOnce(prevStart, prevEnd)
        val total = currBreakdown.values.sum().toFloat()

        _categoryStatsWithComparison.value = currBreakdown.map { (cat, amount) ->
            val prevAmount = prevBreakdown[cat] ?: 0L
            val change = amount - prevAmount
            val rate = if (prevAmount > 0) change.toFloat() / prevAmount else null
            CategoryStatWithComparison(
                category = cat,
                total = amount,
                percentage = if (total > 0) amount / total else 0f,
                previousTotal = prevAmount,
                monthOverMonthChange = change,
                monthOverMonthRate = rate
            )
        }.sortedByDescending { it.total }
    }

    private suspend fun loadDailyTrend() {
        val (start, end) = getMonthRange(_currentYear.value, _currentMonth.value)
        repository.getBillsByDateRange(start, end).collect { bills ->
            _dailyTrend.value = bills
                .filter { it.type == com.caiwuguan.domain.model.BillType.EXPENSE }
                .groupBy {
                    val c = Calendar.getInstance().apply { timeInMillis = it.timestamp }
                    c.get(Calendar.DAY_OF_MONTH)
                }.mapValues { (_, list) -> list.sumOf { it.amount } }
        }
    }

    private fun getMonthRange(year: Int, month: Int): Pair<Long, Long> {
        val cal = Calendar.getInstance()
        cal.set(year, month - 1, 1, 0, 0, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val start = cal.timeInMillis
        cal.add(Calendar.MONTH, 1)
        val end = cal.timeInMillis
        return start to end
    }

    private fun getYearRange(year: Int): Pair<Long, Long> {
        val cal = Calendar.getInstance()
        cal.set(year, 0, 1, 0, 0, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val start = cal.timeInMillis
        cal.set(year, 11, 31, 23, 59, 59)
        cal.set(Calendar.MILLISECOND, 999)
        val end = cal.timeInMillis
        return start to end
    }

    private fun getPreviousMonthRange(year: Int, month: Int): Pair<Long, Long> {
        val cal = Calendar.getInstance()
        cal.set(year, month - 1, 1, 0, 0, 0)
        cal.set(Calendar.MILLISECOND, 0)
        cal.add(Calendar.MONTH, -1)
        val start = cal.timeInMillis
        cal.add(Calendar.MONTH, 1)
        val end = cal.timeInMillis
        return start to end
    }

    private fun calculateElapsedMonths(year: Int, month: Int): Int {
        val now = Calendar.getInstance()
        return if (year == now.get(Calendar.YEAR)) {
            now.get(Calendar.MONTH) + 1
        } else {
            12
        }
    }
}
