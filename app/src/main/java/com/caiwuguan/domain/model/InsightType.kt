package com.caiwuguan.domain.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material.icons.outlined.TrendingDown
import androidx.compose.material.icons.outlined.Warning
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
                MONTHLY_REPORT -> Icons.Outlined.Assessment
                ANOMALY_DETECTION -> Icons.Outlined.Warning
                DUPLICATE_DETECTION -> Icons.Outlined.ContentCopy
                MONTH_OVER_MONTH -> Icons.Outlined.CompareArrows
                BUDGET_ALERT -> Icons.Outlined.Warning
                SPENDING_TREND -> Icons.Outlined.TrendingDown
                PERSONALIZED_TIP -> Icons.Outlined.Lightbulb
            }
        }
    }
}
