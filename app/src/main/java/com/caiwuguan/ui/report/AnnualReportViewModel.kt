package com.caiwuguan.ui.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.caiwuguan.ai.AiInsightGenerator
import com.caiwuguan.data.db.dao.BillDao
import com.caiwuguan.data.db.dao.MerchantAmount
import com.caiwuguan.data.db.entity.BillEntity
import com.caiwuguan.domain.model.CategoryAmount
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class AnnualReportState(
    val year: Int = Calendar.getInstance().get(Calendar.YEAR),
    val totalExpense: Long = 0,
    val totalIncome: Long = 0,
    val balance: Long = 0,
    val billCount: Int = 0,
    val dailyAverage: Long = 0,
    val maxSingleExpense: BillEntity? = null,
    val categoryBreakdown: List<CategoryAmount> = emptyList(),
    val monthlyTrend: List<Long> = emptyList(),
    val topMerchants: List<MerchantAmount> = emptyList(),
    val topCategory: String = "",
    val consumptionType: String = "",
    val aiComment: String = "",
    val isLoading: Boolean = true
)

@HiltViewModel
class AnnualReportViewModel @Inject constructor(
    private val billDao: BillDao,
    private val aiInsightGenerator: AiInsightGenerator
) : ViewModel() {

    private val _state = MutableStateFlow(AnnualReportState())
    val state: StateFlow<AnnualReportState> = _state.asStateFlow()

    init {
        loadReport()
    }

    fun loadReport() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)

            val year = _state.value.year
            val calendar = Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, 0)
                set(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val yearStart = calendar.timeInMillis
            calendar.set(Calendar.MONTH, 11)
            calendar.set(Calendar.DAY_OF_MONTH, 31)
            calendar.set(Calendar.HOUR_OF_DAY, 23)
            calendar.set(Calendar.MINUTE, 59)
            calendar.set(Calendar.SECOND, 59)
            calendar.set(Calendar.MILLISECOND, 999)
            val yearEnd = calendar.timeInMillis

            // 并行加载数据
            val expenseDeferred = async { billDao.getYearlyExpense(yearStart, yearEnd).first() ?: 0L }
            val incomeDeferred = async { billDao.getYearlyIncome(yearStart, yearEnd).first() ?: 0L }
            val countDeferred = async { billDao.getBillCount(yearStart, yearEnd).first() }
            val maxDeferred = async { billDao.getMaxSingleExpense(yearStart, yearEnd).first() }
            val categoryDeferred = async { billDao.getYearlyCategoryStats(yearStart, yearEnd).first() }
            val merchantsDeferred = async { billDao.getTopMerchantsFiltered(yearStart, yearEnd, 5) }

            // 月度趋势 - 使用单条 SQL 查询全年数据
            val monthlyTrendData = async { billDao.getMonthlyTrendForYear(yearStart, yearEnd) }

            val totalExpense = expenseDeferred.await()
            val totalIncome = incomeDeferred.await()
            val billCount = countDeferred.await()
            val maxExpense = maxDeferred.await()
            val categories = categoryDeferred.await()
            val merchants = merchantsDeferred.await()

            // 将按月聚合数据转为 12 个月的列表
            val monthlyMap = monthlyTrendData.await().associate { it.month to it.totalAmount }
            val monthlyTrend = (1..12).map { month -> monthlyMap[month] ?: 0L }

            // 缓存 Calendar 实例避免跨午夜问题
            val now = Calendar.getInstance()
            val daysInYear = if (year == now.get(Calendar.YEAR)) {
                now.get(Calendar.DAY_OF_YEAR)
            } else {
                if (year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)) 366 else 365
            }

            val topCategory = categories.firstOrNull()?.category ?: "其他"
            val consumptionType = getConsumptionType(topCategory, totalExpense)

            _state.value = AnnualReportState(
                year = year,
                totalExpense = totalExpense,
                totalIncome = totalIncome,
                balance = totalIncome - totalExpense,
                billCount = billCount,
                dailyAverage = if (daysInYear > 0) totalExpense / daysInYear else 0,
                maxSingleExpense = maxExpense,
                categoryBreakdown = categories,
                monthlyTrend = monthlyTrend,
                topMerchants = merchants,
                topCategory = topCategory,
                consumptionType = consumptionType,
                isLoading = false
            )

            // 异步加载 AI 评语
            try {
                val comment = aiInsightGenerator.generateAnnualComment(
                    year, totalExpense, totalIncome, topCategory, consumptionType
                )
                _state.value = _state.value.copy(aiComment = comment)
            } catch (_: Exception) {
                _state.value = _state.value.copy(aiComment = "继续努力，让每一分钱都花得值得！")
            }
        }
    }

    private fun getConsumptionType(topCategory: String, totalExpense: Long): String {
        // topCategory 存储的是 Category 枚举 name（如 "FOOD"、"SHOPPING"）
        return when (topCategory) {
            "FOOD" -> "🍜 美食达人"
            "TRANSPORT" -> "🚗 出行专家"
            "SHOPPING" -> "🛍️ 购物狂人"
            "ENTERTAINMENT" -> "🎮 娱乐先锋"
            "HOUSING" -> "🏠 居家能手"
            "MEDICAL" -> "💊 健康守护者"
            "EDUCATION" -> "📚 学习达人"
            "SALARY" -> "💰 理财达人"
            "INVESTMENT" -> "📈 投资达人"
            else -> if (totalExpense < 1000000) "💰 节俭标兵" else "🌈 生活家"
        }
    }
}
