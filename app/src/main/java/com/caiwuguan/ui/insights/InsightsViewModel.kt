package com.caiwuguan.ui.insights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.caiwuguan.ai.AiInsightGenerator
import com.caiwuguan.ai.InsightGenerationError
import com.caiwuguan.ai.MonthlyInsightsResult
import com.caiwuguan.domain.model.AiInsight
import com.caiwuguan.domain.repository.AiInsightRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class InsightsViewModel @Inject constructor(
    private val aiInsightRepository: AiInsightRepository,
    private val aiInsightGenerator: AiInsightGenerator
) : ViewModel() {

    private val _currentYear = MutableStateFlow(Calendar.getInstance().get(Calendar.YEAR))
    val currentYear: StateFlow<Int> = _currentYear.asStateFlow()

    private val _currentMonth = MutableStateFlow(Calendar.getInstance().get(Calendar.MONTH) + 1)
    val currentMonth: StateFlow<Int> = _currentMonth.asStateFlow()

    private val _insights = MutableStateFlow<List<AiInsight>>(emptyList())
    val insights: StateFlow<List<AiInsight>> = _insights.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _generationError = MutableStateFlow<InsightGenerationError?>(null)
    val generationError: StateFlow<InsightGenerationError?> = _generationError.asStateFlow()

    private var loadJob: Job? = null
    private var generationJob: Job? = null

    init {
        loadInsights()
    }

    fun previousMonth() {
        cancelGeneration()
        val month = _currentMonth.value
        val year = _currentYear.value
        if (month == 1) {
            _currentYear.value = year - 1
            _currentMonth.value = 12
        } else {
            _currentMonth.value = month - 1
        }
        loadInsights()
    }

    fun nextMonth() {
        cancelGeneration()
        val month = _currentMonth.value
        val year = _currentYear.value
        if (month == 12) {
            _currentYear.value = year + 1
            _currentMonth.value = 1
        } else {
            _currentMonth.value = month + 1
        }
        loadInsights()
    }

    fun refreshInsights() {
        if (!_isGenerating.compareAndSet(false, true)) return

        val year = _currentYear.value
        val month = _currentMonth.value
        _generationError.value = null
        generationJob = viewModelScope.launch {
            try {
                when (val result = aiInsightGenerator.generateMonthlyInsights(year, month)) {
                    is MonthlyInsightsResult.Success -> {
                        if (result.insights.isNotEmpty()) {
                            aiInsightRepository.replaceMonthlyInsights(year, month, result.insights)
                        }
                    }

                    is MonthlyInsightsResult.Failure -> {
                        _generationError.value = result.error
                    }
                }
            } finally {
                _isGenerating.value = false
                generationJob = null
            }
        }
    }

    private fun cancelGeneration() {
        generationJob?.cancel()
        generationJob = null
        _isGenerating.value = false
        _generationError.value = null
    }

    fun markAsRead(id: Long) {
        viewModelScope.launch {
            aiInsightRepository.markAsRead(id)
        }
    }

    fun markAllAsRead() {
        viewModelScope.launch {
            aiInsightRepository.markAllAsRead()
        }
    }

    fun deleteInsight(insight: AiInsight) {
        viewModelScope.launch {
            aiInsightRepository.delete(insight)
        }
    }

    private fun loadInsights() {
        loadJob?.cancel()
        val year = _currentYear.value
        val month = _currentMonth.value
        loadJob = viewModelScope.launch {
            aiInsightRepository.getByYearMonth(year, month)
                .collect { _insights.value = it }
        }
    }
}
