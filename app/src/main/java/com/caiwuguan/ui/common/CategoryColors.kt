package com.caiwuguan.ui.common

import androidx.compose.ui.graphics.Color
import com.caiwuguan.domain.model.Category

object CategoryColors {

    // ===== 浅色模式 =====

    private val categoryBackgroundMap = mapOf(
        Category.FOOD to Color(0xFFFFF3E0),
        Category.TRANSPORT to Color(0xFFE3F2FD),
        Category.SHOPPING to Color(0xFFFCE4EC),
        Category.ENTERTAINMENT to Color(0xFFF3E5F5),
        Category.HOUSING to Color(0xFFE8F5E9),
        Category.MEDICAL to Color(0xFFFFEBEE),
        Category.EDUCATION to Color(0xFFE0F7FA),
        Category.TRANSFER to Color(0xFFEEEEEE),
        Category.RED_PACKET to Color(0xFFFFF8E1),
        Category.SALARY to Color(0xFFE8F5E9),
        Category.INVESTMENT to Color(0xFFE8EAF6),
        Category.OTHER to Color(0xFFF5F5F5)
    )

    private val categoryForegroundMap = mapOf(
        Category.FOOD to Color(0xFFE65100),
        Category.TRANSPORT to Color(0xFF1565C0),
        Category.SHOPPING to Color(0xFFAD1457),
        Category.ENTERTAINMENT to Color(0xFF7B1FA2),
        Category.HOUSING to Color(0xFF2E7D32),
        Category.MEDICAL to Color(0xFFC62828),
        Category.EDUCATION to Color(0xFF00838F),
        Category.TRANSFER to Color(0xFF616161),
        Category.RED_PACKET to Color(0xFFF9A825),
        Category.SALARY to Color(0xFF388E3C),
        Category.INVESTMENT to Color(0xFF3F51B5),
        Category.OTHER to Color(0xFF757575)
    )

    // ===== 深色模式 =====

    private val darkBackgroundMap = mapOf(
        Category.FOOD to Color(0xFF3E2723),
        Category.TRANSPORT to Color(0xFF0D47A1),
        Category.SHOPPING to Color(0xFF880E4F),
        Category.ENTERTAINMENT to Color(0xFF4A148C),
        Category.HOUSING to Color(0xFF1B5E20),
        Category.MEDICAL to Color(0xFFB71C1C),
        Category.EDUCATION to Color(0xFF006064),
        Category.TRANSFER to Color(0xFF424242),
        Category.RED_PACKET to Color(0xFFE65100),
        Category.SALARY to Color(0xFF2E7D32),
        Category.INVESTMENT to Color(0xFF283593),
        Category.OTHER to Color(0xFF616161)
    )

    private val darkForegroundMap = mapOf(
        Category.FOOD to Color(0xFFFFCC80),
        Category.TRANSPORT to Color(0xFF90CAF9),
        Category.SHOPPING to Color(0xFFF48FB1),
        Category.ENTERTAINMENT to Color(0xFFCE93D8),
        Category.HOUSING to Color(0xFFA5D6A7),
        Category.MEDICAL to Color(0xFFEF9A9A),
        Category.EDUCATION to Color(0xFF80DEEA),
        Category.TRANSFER to Color(0xFFBDBDBD),
        Category.RED_PACKET to Color(0xFFFFE0B2),
        Category.SALARY to Color(0xFFA5D6A7),
        Category.INVESTMENT to Color(0xFF9FA8DA),
        Category.OTHER to Color(0xFFBDBDBD)
    )

    // ===== 图表/统计用的鲜艳色 =====

    private val chartColorMap = mapOf(
        Category.FOOD to Color(0xFFFF5722),
        Category.TRANSPORT to Color(0xFF2196F3),
        Category.SHOPPING to Color(0xFFFF9800),
        Category.ENTERTAINMENT to Color(0xFF9C27B0),
        Category.HOUSING to Color(0xFF4CAF50),
        Category.MEDICAL to Color(0xFFF44336),
        Category.EDUCATION to Color(0xFF03A9F4),
        Category.TRANSFER to Color(0xFF607D8B),
        Category.RED_PACKET to Color(0xFFE91E63),
        Category.SALARY to Color(0xFF8BC34A),
        Category.INVESTMENT to Color(0xFF795548),
        Category.OTHER to Color(0xFF9E9E9E)
    )

    fun getBackground(category: Category): Color {
        return categoryBackgroundMap[category] ?: Color(0xFFF5F5F5)
    }

    fun getForeground(category: Category): Color {
        return categoryForegroundMap[category] ?: Color(0xFF757575)
    }

    fun getDarkBackground(category: Category): Color {
        return darkBackgroundMap[category] ?: Color(0xFF424242)
    }

    fun getDarkForeground(category: Category): Color {
        return darkForegroundMap[category] ?: Color(0xFFBDBDBD)
    }

    /**
     * 图表/统计用的鲜艳色（不随主题变化）
     */
    fun getChartColor(category: Category): Color {
        return chartColorMap[category] ?: Color(0xFF9E9E9E)
    }
}
