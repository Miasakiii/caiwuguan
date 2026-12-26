package com.caiwuguan.ui.bill

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.caiwuguan.domain.model.Bill
import com.caiwuguan.domain.repository.BillRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class BillListViewModel @Inject constructor(
    private val repository: BillRepository
) : ViewModel() {

    private val _bills = MutableStateFlow<List<Bill>>(emptyList())
    val bills: StateFlow<List<Bill>> = _bills.asStateFlow()

    private val _currentYear = MutableStateFlow(Calendar.getInstance().get(Calendar.YEAR))
    val currentYear: StateFlow<Int> = _currentYear.asStateFlow()

    private val _currentMonth = MutableStateFlow(Calendar.getInstance().get(Calendar.MONTH) + 1)
    val currentMonth: StateFlow<Int> = _currentMonth.asStateFlow()

    private val _lastDeletedBill = MutableStateFlow<Bill?>(null)
    val lastDeletedBill: StateFlow<Bill?> = _lastDeletedBill.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadMonth()
    }

    fun previousMonth() {
        val totalMonths = _currentYear.value * 12 + _currentMonth.value - 2
        _currentYear.value = totalMonths / 12
        _currentMonth.value = totalMonths % 12 + 1
        loadMonth()
    }

    fun nextMonth() {
        val totalMonths = _currentYear.value * 12 + _currentMonth.value
        _currentYear.value = totalMonths / 12
        _currentMonth.value = totalMonths % 12 + 1
        loadMonth()
    }

    /** 相对当前月份偏移 [delta] 个月（手势切月用），自动跨年 */
    fun shiftMonth(delta: Int) {
        if (delta == 0) return
        val totalMonths = _currentYear.value * 12 + _currentMonth.value - 1 + delta
        _currentYear.value = totalMonths / 12
        _currentMonth.value = totalMonths % 12 + 1
        loadMonth()
    }

    private val now = Calendar.getInstance()

    /** 当前查看的是否是本月（非本月时页面显示"回到本月"入口） */
    val isCurrentMonth: Boolean
        get() = _currentYear.value == now.get(Calendar.YEAR) &&
                _currentMonth.value == now.get(Calendar.MONTH) + 1

    /** 跳到任意月份（月份选择器用），自动跨年 */
    fun selectMonth(year: Int, month: Int) {
        if (year == _currentYear.value && month == _currentMonth.value) return
        _currentYear.value = year
        _currentMonth.value = month
        loadMonth()
    }

    /** 回到本月 */
    fun resetToCurrentMonth() = selectMonth(now.get(Calendar.YEAR), now.get(Calendar.MONTH) + 1)

    fun deleteBill(bill: Bill) {
        viewModelScope.launch {
            _lastDeletedBill.value = bill
            repository.deleteBill(bill)
        }
    }

    fun undoDelete() {
        viewModelScope.launch {
            _lastDeletedBill.value?.let { bill ->
                repository.insertBill(bill)
                _lastDeletedBill.value = null
            }
        }
    }

    fun clearLastDeleted() {
        _lastDeletedBill.value = null
    }

    private fun loadMonth() {
        loadJob?.cancel()
        val cal = Calendar.getInstance()
        cal.set(_currentYear.value, _currentMonth.value - 1, 1, 0, 0, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val start = cal.timeInMillis
        cal.add(Calendar.MONTH, 1)
        val end = cal.timeInMillis

        loadJob = viewModelScope.launch {
            repository.getBillsByDateRange(start, end).collect {
                _bills.value = it
            }
        }
    }
}
