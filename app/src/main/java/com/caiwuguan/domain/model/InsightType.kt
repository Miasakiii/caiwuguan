package com.caiwuguan.domain.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.Warning
import androidx.compose.ui.graphics.vector.ImageVector

enum class InsightType(val displayName: String, val icon: String) {
    MONTHLY_REPORT("月度报告", "📊"),
    ANOMALY_DETECTION("异常检测", "⚠️"),
    DUPLICATE_DETECTION("重复检测", "🔄"),
    MONTH_OVER_MONTH("环比分析", "📈"),
    BUDGET_ALERT("预算预警", "💰"),
    SPENDING_TREND("消费趋势", "📉"),
    PERSONALIZED_TIP("个性化建议", "💡");

    companion object {
        fun getMaterialIcon(type: InsightType): ImageVector {
            return when (type) {
                MONTHLY_REPORT -> Icons.Filled.Assessment
                ANOMALY_DETECTION -> Icons.Filled.Warning
                DUPLICATE_DETECTION -> Icons.Filled.ContentCopy
                MONTH_OVER_MONTH -> Icons.Filled.CompareArrows
                BUDGET_ALERT -> Icons.Filled.Warning
                SPENDING_TREND -> Icons.Filled.TrendingDown
                PERSONALIZED_TIP -> Icons.Filled.Lightbulb
            }
        }
    }
}
