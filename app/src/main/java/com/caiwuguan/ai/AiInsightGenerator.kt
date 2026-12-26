package com.caiwuguan.ai

import com.caiwuguan.ai.deepseek.ChatMessage
import com.caiwuguan.ai.deepseek.DeepSeekClient
import com.caiwuguan.ai.deepseek.DeepSeekException
import com.caiwuguan.domain.model.AiInsight
import com.caiwuguan.domain.model.BillType
import com.caiwuguan.domain.repository.BillRepository
import com.caiwuguan.domain.repository.BudgetRepository
import com.caiwuguan.util.toInsightTypeOrNull
import com.caiwuguan.util.toSeverityOrDefault
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
private data class InsightJson(
    val type: String,
    val title: String,
    val content: String,
    val severity: String = "INFO"
)

sealed interface MonthlyInsightsResult {
    data class Success(val insights: List<AiInsight>) : MonthlyInsightsResult
    data class Failure(val error: InsightGenerationError) : MonthlyInsightsResult
}

enum class InsightGenerationError {
    NETWORK,
    API,
    AUTH,
    PARSE,
    DATA
}

/**
 * AI 洞察生成器
 * 调用 DeepSeek 分析财务数据，生成月度报告、异常检测、环比分析等洞察
 */
@Singleton
class AiInsightGenerator @Inject constructor(
    private val deepSeekClient: DeepSeekClient,
    private val billRepository: BillRepository,
    private val budgetRepository: BudgetRepository,
    private val aiMemoryManager: AiMemoryManager
) {

    private val json = Json { ignoreUnknownKeys = true }

    companion object {
        private val SYSTEM_PROMPT = """
你是一个智能财务分析师，名为"小财"。请根据用户提供的财务数据，生成深度分析洞察。

你需要返回一个 JSON 数组，每个元素包含：
- type: 洞察类型（MONTHLY_REPORT / ANOMALY_DETECTION / MONTH_OVER_MONTH / BUDGET_ALERT / SPENDING_TREND / PERSONALIZED_TIP）
- title: 简短标题（15字以内）
- content: Markdown 格式的详细分析内容
- severity: 严重程度（INFO / WARNING / ALERT）

分析要求：
1. 使用中文
2. 金额保留两位小数
3. 指出具体的数字和趋势
4. 给出可操作的建议
5. 重点分析：异常大额支出、分类变化趋势、预算执行情况
6. 根据用户偏好生成个性化建议（如有）
7. 每种类型最多生成 1 条，总共不超过 6 条

示例返回：
[
  {"type": "MONTHLY_REPORT", "title": "5月消费报告", "content": "## 5月消费概况\n\n本月总支出 **3,580.00 元**...", "severity": "INFO"},
  {"type": "ANOMALY_DETECTION", "title": "发现异常大额支出", "content": "检测到 **餐饮** 分类有一笔 580.00 元的异常支出...", "severity": "WARNING"},
  {"type": "PERSONALIZED_TIP", "title": "餐饮省钱小贴士", "content": "根据您的消费习惯...", "severity": "INFO"}
]

只返回 JSON 数组，不要有其他文字。
        """.trimIndent()
    }

    /**
     * 生成指定月份的 AI 洞察。
     * 合法空数组表示本月无洞察；网络、API、解析或数据错误通过 Failure 区分，便于 Worker 重试。
     */
    suspend fun generateMonthlyInsights(year: Int, month: Int): MonthlyInsightsResult {
        return try {
            val context = buildFinancialContext(year, month)
            val messages = listOf(
                ChatMessage(role = "system", content = SYSTEM_PROMPT),
                ChatMessage(role = "user", content = context)
            )

            deepSeekClient.chat(
                messages = messages,
                maxTokens = 2048,
                jsonMode = true
            ).fold(
                onSuccess = { content ->
                    parseInsights(content, year, month).fold(
                        onSuccess = { MonthlyInsightsResult.Success(it) },
                        onFailure = { MonthlyInsightsResult.Failure(InsightGenerationError.PARSE) }
                    )
                },
                onFailure = { error ->
                    MonthlyInsightsResult.Failure(mapError(error))
                }
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            MonthlyInsightsResult.Failure(InsightGenerationError.DATA)
        }
    }

    private fun mapError(error: Throwable): InsightGenerationError = when {
        error is DeepSeekException && (error.httpCode == 401 || error.httpCode == 403) -> InsightGenerationError.AUTH
        error is DeepSeekException -> InsightGenerationError.API
        error is IOException -> InsightGenerationError.NETWORK
        else -> InsightGenerationError.DATA
    }

    /**
     * 构建财务数据上下文
     */
    private suspend fun buildFinancialContext(year: Int, month: Int): String {
        val sb = StringBuilder()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)

        // 添加记忆上下文
        val memoryContext = aiMemoryManager.buildMemoryContext()
        if (memoryContext.isNotEmpty()) {
            sb.append(memoryContext)
            sb.appendLine()
        }

        // 计算本月时间范围
        val calendar = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val monthStart = calendar.timeInMillis

        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        val monthEnd = calendar.timeInMillis

        // 计算上月时间范围
        calendar.set(Calendar.YEAR, year)
        calendar.set(Calendar.MONTH, month - 2) // 上月
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val lastMonthStart = calendar.timeInMillis

        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        val lastMonthEnd = calendar.timeInMillis

        sb.appendLine("=== ${year}年${month}月 财务数据 ===")

        // 本月收支
        val monthExpense = billRepository.getTotalExpense(monthStart, monthEnd).first()
        val monthIncome = billRepository.getTotalIncome(monthStart, monthEnd).first()
        sb.appendLine()
        sb.appendLine("【本月收支】")
        sb.appendLine("- 总支出：${formatAmount(monthExpense)} 元")
        sb.appendLine("- 总收入：${formatAmount(monthIncome)} 元")
        sb.appendLine("- 净收支：${formatAmount(monthIncome - monthExpense)} 元")

        // 上月收支（环比）
        val lastMonthExpense = billRepository.getTotalExpense(lastMonthStart, lastMonthEnd).first()
        val lastMonthIncome = billRepository.getTotalIncome(lastMonthStart, lastMonthEnd).first()
        sb.appendLine()
        sb.appendLine("【上月收支（环比参考）】")
        sb.appendLine("- 上月支出：${formatAmount(lastMonthExpense)} 元")
        sb.appendLine("- 上月收入：${formatAmount(lastMonthIncome)} 元")

        if (lastMonthExpense > 0) {
            val changePercent = ((monthExpense - lastMonthExpense) * 100.0 / lastMonthExpense)
            sb.appendLine("- 支出环比：${if (changePercent >= 0) "+" else ""}${"%.1f".format(changePercent)}%")
        }

        // 分类支出
        val categoryBreakdown = billRepository.getCategoryBreakdown(monthStart, monthEnd).first()
        if (categoryBreakdown.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine("【本月支出分类】")
            categoryBreakdown.entries
                .sortedByDescending { it.value }
                .forEach { (category, amount) ->
                    val percent = if (monthExpense > 0) (amount * 100.0 / monthExpense) else 0.0
                    sb.appendLine("- ${category.displayName}：${formatAmount(amount)} 元（${"%.1f".format(percent)}%）")
                }
        }

        // 上月分类（环比）
        val lastCategoryBreakdown = billRepository.getCategoryBreakdown(lastMonthStart, lastMonthEnd).first()
        if (lastCategoryBreakdown.isNotEmpty() && categoryBreakdown.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine("【分类环比变化】")
            categoryBreakdown.entries
                .sortedByDescending { it.value }
                .take(5)
                .forEach { (category, amount) ->
                    val lastAmount = lastCategoryBreakdown[category] ?: 0L
                    if (lastAmount > 0) {
                        val change = ((amount - lastAmount) * 100.0 / lastAmount)
                        sb.appendLine("- ${category.displayName}：${if (change >= 0) "+" else ""}${"%.1f".format(change)}%")
                    }
                }
        }

        // 预算对比
        try {
            val budgets = budgetRepository.getByPeriod(year, month).first()
            if (budgets.isNotEmpty()) {
                sb.appendLine()
                sb.appendLine("【预算执行情况】")
                budgets.forEach { budget ->
                    val spent = categoryBreakdown[budget.category] ?: 0L
                    val percent = if (budget.amount > 0) (spent * 100.0 / budget.amount) else 0.0
                    val status = when {
                        percent >= 100 -> "⚠️ 已超支"
                        percent >= 80 -> "⚡ 接近预算"
                        else -> "✅ 正常"
                    }
                    sb.appendLine("- ${budget.category.displayName}：已花 ${formatAmount(spent)} / 预算 ${formatAmount(budget.amount)} 元（${"%.0f".format(percent)}%）$status")
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // 无预算数据
        }

        // 最近交易（限定为目标月份，避免历史分析混入全局最新数据）
        val recentBills = billRepository.getRecentBills(10, monthStart, monthEnd).first()
        if (recentBills.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine("【本月最近交易】")
            recentBills.forEach { bill ->
                val type = if (bill.type == BillType.EXPENSE) "支出" else "收入"
                val date = dateFormat.format(Date(bill.timestamp))
                val merchant = if (bill.merchant.isNotEmpty()) " (${bill.merchant})" else ""
                sb.appendLine("- [$date] $type ${formatAmount(bill.amount)} 元 ${bill.category.displayName}$merchant")
            }
        }

        return sb.toString()
    }

    /**
     * 解析 AI 返回的 JSON 洞察列表
     */
    private fun parseInsights(content: String, year: Int, month: Int): Result<List<AiInsight>> = runCatching {
        val jsonStr = content.trim().let {
            if (it.startsWith("```")) {
                it.lines().drop(1).dropLast(1).joinToString("\n")
            } else {
                it
            }
        }

        val insightJsons = json.decodeFromString<List<InsightJson>>(jsonStr)
        insightJsons.mapNotNull { insightJson ->
            val type = insightJson.type.toInsightTypeOrNull() ?: return@mapNotNull null
            AiInsight(
                type = type,
                title = insightJson.title,
                content = insightJson.content,
                severity = insightJson.severity.toSeverityOrDefault(),
                year = year,
                month = month
            )
        }
    }

    private fun formatAmount(amountInCents: Long): String {
        return "%.2f".format(amountInCents / 100.0)
    }

    /**
     * 生成年度消费评语
     */
    suspend fun generateAnnualComment(
        year: Int,
        totalExpense: Long,
        totalIncome: Long,
        topCategory: String,
        consumptionType: String
    ): String {
        val prompt = """
请为用户生成一段温馨的年度消费评语（100字以内），要求：
- 语气亲切、鼓励
- 包含具体数据
- 给出简短建议

数据：
- 年份：$year
- 总支出：${formatAmount(totalExpense)} 元
- 总收入：${formatAmount(totalIncome)} 元
- 最大消费类别：$topCategory
- 消费标签：$consumptionType

请直接返回评语文本，不需要 JSON 格式。
        """.trimIndent()

        return try {
            val messages = listOf(
                ChatMessage("system", "你是一个温暖的财务助手，擅长用简洁温馨的语言总结用户的年度消费。"),
                ChatMessage("user", prompt)
            )
            deepSeekClient.chat(messages).getOrNull()?.trim()
                ?: "继续努力，让每一分钱都花得值得！"
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            "继续努力，让每一分钱都花得值得！"
        }
    }
}
