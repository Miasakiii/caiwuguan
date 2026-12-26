package com.caiwuguan.ai

import com.caiwuguan.data.db.dao.MerchantCategoryDao
import com.caiwuguan.data.db.dao.UserPreferenceDao
import com.caiwuguan.data.db.entity.UserPreferenceEntity
import com.caiwuguan.domain.model.BillType
import com.caiwuguan.domain.model.Category
import com.caiwuguan.domain.repository.BillRepository
import com.caiwuguan.util.toCategoryOrDefault
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * AI 记忆管理器
 * 负责学习用户偏好、管理分类别名、构建消费画像
 */
@Singleton
class AiMemoryManager @Inject constructor(
    private val userPreferenceDao: UserPreferenceDao,
    private val merchantCategoryDao: MerchantCategoryDao,
    private val billRepository: BillRepository
) {

    private val preferenceMutex = Mutex()

    companion object {
        // 偏好 Key 常量
        const val PREF_FOCUS_CATEGORIES = "focus_categories"  // 用户关注的分类
        const val PREF_SPENDING_STYLE = "spending_style"      // 消费风格
        const val PREF_SAVING_GOAL = "saving_goal"            // 存钱目标
        const val PREF_DETAIL_LEVEL = "detail_level"          // 详细程度偏好
    }

    /**
     * 获取所有学习到的用户偏好
     */
    suspend fun getPreferences(): Map<String, String> {
        return userPreferenceDao.getAll().first().associate { it.key to it.value }
    }

    /**
     * 学习新的用户偏好
     */
    suspend fun learnPreference(key: String, value: String) {
        userPreferenceDao.upsert(
            UserPreferenceEntity(key = key, value = value)
        )
    }

    /**
     * 获取商户→分类的别名映射
     */
    suspend fun getCategoryAliases(): Map<String, Category> {
        return merchantCategoryDao.getRecent(100).first()
            .groupBy { it.merchant }
            .mapValues { (_, records) ->
                val latest = records.maxWith(
                    compareBy<com.caiwuguan.data.db.entity.MerchantCategoryEntity> { it.learnedAt }
                        .thenBy { it.id }
                )
                latest.category.toCategoryOrDefault()
            }
    }

    /**
     * 基于历史学习推荐分类
     */
    suspend fun suggestCategory(merchant: String): Category? {
        val categoryName = merchantCategoryDao.getFavoriteCategory(merchant)
        return categoryName?.let { name ->
            Category.entries.find { it.name == name }
        }
    }

    /**
     * 构建用户消费画像
     */
    suspend fun buildSpendingProfile(): String {
        val sb = StringBuilder()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)

        try {
            // 计算近 3 个月数据
            val calendar = Calendar.getInstance()
            val now = System.currentTimeMillis()

            calendar.add(Calendar.MONTH, -3)
            calendar.set(Calendar.DAY_OF_MONTH, 1)
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            val threeMonthsAgo = calendar.timeInMillis

            // 获取近 3 个月账单
            val bills = billRepository.getBillsByDateRange(threeMonthsAgo, now).first()
            val expenses = bills.filter { it.type == BillType.EXPENSE }

            if (expenses.isEmpty()) {
                return "暂无足够数据生成消费画像"
            }

            // 月均支出
            val totalExpense = expenses.sumOf { it.amount }
            val earliestTimestamp = expenses.minOf { it.timestamp }
            val latestTimestamp = expenses.maxOf { it.timestamp }
            val startCal = Calendar.getInstance().apply { timeInMillis = earliestTimestamp }
            val endCal = Calendar.getInstance().apply { timeInMillis = latestTimestamp }
            val monthCount = maxOf(1,
                (endCal.get(Calendar.YEAR) - startCal.get(Calendar.YEAR)) * 12 +
                (endCal.get(Calendar.MONTH) - startCal.get(Calendar.MONTH)) + 1
            )
            val avgMonthly = totalExpense / monthCount
            sb.appendLine("月均支出：${formatAmount(avgMonthly)} 元")

            // 常用分类 Top3
            val categoryGroups = expenses.groupBy { it.category }
                .mapValues { it.value.sumOf { bill -> bill.amount } }
                .entries.sortedByDescending { it.value }
                .take(3)

            sb.appendLine("主要消费分类：")
            categoryGroups.forEach { (category, amount) ->
                val percent = (amount * 100.0 / totalExpense)
                sb.appendLine("  - ${category.displayName}：${formatAmount(amount)} 元（${"%.0f".format(percent)}%）")
            }

            // 消费频率
            val transactionCount = expenses.size
            val avgPerTransaction = totalExpense / transactionCount
            sb.appendLine("平均单笔消费：${formatAmount(avgPerTransaction)} 元")
            sb.appendLine("月均交易笔数：${transactionCount / monthCount} 笔")

            // 常用商户 Top3
            val merchantGroups = expenses.filter { it.merchant.isNotEmpty() }
                .groupBy { it.merchant }
                .mapValues { it.value.size }
                .entries.sortedByDescending { it.value }
                .take(3)

            if (merchantGroups.isNotEmpty()) {
                sb.appendLine("常去商户：${merchantGroups.joinToString("、") { it.key }}")
            }

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            sb.appendLine("（消费画像生成失败）")
        }

        return sb.toString()
    }

    /**
     * 构建记忆上下文供 AI 使用
     */
    suspend fun buildMemoryContext(): String {
        val sb = StringBuilder()

        // 用户偏好
        val preferences = getPreferences()
        if (preferences.isNotEmpty()) {
            sb.appendLine("【用户偏好】")
            preferences.forEach { (key, value) ->
                val label = when (key) {
                    PREF_FOCUS_CATEGORIES -> "关注分类"
                    PREF_SPENDING_STYLE -> "消费风格"
                    PREF_SAVING_GOAL -> "存钱目标"
                    PREF_DETAIL_LEVEL -> "详细程度"
                    else -> key
                }
                val displayValue = if (key == PREF_FOCUS_CATEGORIES) {
                    parseFocusCategories(value).joinToString("、")
                } else {
                    value
                }
                sb.appendLine("- $label：$displayValue")
            }
            sb.appendLine()
        }

        // 分类别名
        val aliases = getCategoryAliases()
        if (aliases.isNotEmpty()) {
            sb.appendLine("【已学习的商户分类】")
            aliases.entries.take(10).forEach { (merchant, category) ->
                sb.appendLine("- $merchant → ${category.displayName}")
            }
            if (aliases.size > 10) {
                sb.appendLine("- ...共 ${aliases.size} 条记录")
            }
            sb.appendLine()
        }

        // 消费画像
        sb.appendLine("【消费画像】")
        sb.appendLine(buildSpendingProfile())

        return sb.toString()
    }

    /**
     * 从用户消息中学习偏好
     */
    suspend fun learnFromMessage(message: String) {
        val lowerMessage = message.lowercase()

        // 学习关注分类：累积去重，避免只保留最后一次命中。
        val matchedCategories = Category.entries.filter { category ->
            lowerMessage.contains(category.displayName) &&
                (lowerMessage.contains("关注") || lowerMessage.contains("在意") || lowerMessage.contains("注意"))
        }
        if (matchedCategories.isNotEmpty()) {
            preferenceMutex.withLock {
                val existing = getPreferences()[PREF_FOCUS_CATEGORIES]
                val merged = (parseFocusCategories(existing) + matchedCategories.map { it.displayName })
                    .distinct()
                learnPreference(PREF_FOCUS_CATEGORIES, merged.joinToString("|"))
            }
        }

        // 学习存钱目标
        if (lowerMessage.contains("存钱") || lowerMessage.contains("省钱") || lowerMessage.contains("理财")) {
            learnPreference(PREF_SAVING_GOAL, "用户有存钱意愿")
        }

        // 学习详细程度偏好
        if (lowerMessage.contains("详细") || lowerMessage.contains("具体")) {
            learnPreference(PREF_DETAIL_LEVEL, "详细")
        } else if (lowerMessage.contains("简单") || lowerMessage.contains("简洁")) {
            learnPreference(PREF_DETAIL_LEVEL, "简洁")
        }
    }

    private fun parseFocusCategories(value: String?): List<String> =
        value?.split("|")?.map { it.trim() }?.filter { it.isNotEmpty() } ?: emptyList()

    private fun formatAmount(amountInCents: Long): String {
        return "%.2f".format(amountInCents / 100.0)
    }
}
