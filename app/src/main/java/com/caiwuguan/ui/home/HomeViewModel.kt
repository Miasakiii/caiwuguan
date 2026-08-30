package com.caiwuguan.ui.home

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

enum class TimeRange {
    DAY, MONTH, YEAR
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: BillRepository
) : ViewModel() {

    // 首页聚焦「今天」：默认 DAY，日/月/年切换已移至统计页
    private val _timeRange = MutableStateFlow(TimeRange.DAY)
    val timeRange: StateFlow<TimeRange> = _timeRange.asStateFlow()

    private val _periodExpense = MutableStateFlow(0L)
    val periodExpense: StateFlow<Long> = _periodExpense.asStateFlow()

    private val _periodIncome = MutableStateFlow(0L)
    val periodIncome: StateFlow<Long> = _periodIncome.asStateFlow()

    // 本月汇总（首页 hero 卡内的次要信息）
    private val _monthExpense = MutableStateFlow(0L)
    val monthExpense: StateFlow<Long> = _monthExpense.asStateFlow()

    private val _monthIncome = MutableStateFlow(0L)
    val monthIncome: StateFlow<Long> = _monthIncome.asStateFlow()

    private val _recentBills = MutableStateFlow<List<Bill>>(emptyList())
    val recentBills: StateFlow<List<Bill>> = _recentBills.asStateFlow()

    private var loadJobs: List<Job> = emptyList()

    init {
        loadData()
        loadMonthData()
        viewModelScope.launch {
            repository.getRecentBills().collect {
                _recentBills.value = it
            }
        }
    }

    private fun loadMonthData() {
        val (start, end) = getDateRange(TimeRange.MONTH)
        viewModelScope.launch {
            repository.getTotalExpense(start, end).collect {
                _monthExpense.value = it
            }
        }
        viewModelScope.launch {
            repository.getTotalIncome(start, end).collect {
                _monthIncome.value = it
            }
        }
    }

    fun setTimeRange(range: TimeRange) {
        _timeRange.value = range
        loadData()
    }

    private fun loadData() {
        loadJobs.forEach { it.cancel() }
        val (start, end) = getDateRange(_timeRange.value)
        loadJobs = listOf(
            viewModelScope.launch {
                repository.getTotalExpense(start, end).collect {
                    _periodExpense.value = it
                }
            },
            viewModelScope.launch {
                repository.getTotalIncome(start, end).collect {
                    _periodIncome.value = it
                }
            }
        )
    }

    private fun getDateRange(range: TimeRange): Pair<Long, Long> {
        val cal = Calendar.getInstance()
        return when (range) {
            TimeRange.DAY -> {
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                val start = cal.timeInMillis
                cal.add(Calendar.DAY_OF_YEAR, 1)
                val end = cal.timeInMillis
                start to end
            }
            TimeRange.MONTH -> {
                cal.set(Calendar.DAY_OF_MONTH, 1)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                val start = cal.timeInMillis
                cal.add(Calendar.MONTH, 1)
                val end = cal.timeInMillis
                start to end
            }
            TimeRange.YEAR -> {
                cal.set(Calendar.MONTH, 0)
                cal.set(Calendar.DAY_OF_MONTH, 1)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                val start = cal.timeInMillis
                cal.add(Calendar.YEAR, 1)
                val end = cal.timeInMillis
                start to end
            }
        }
    }
}
