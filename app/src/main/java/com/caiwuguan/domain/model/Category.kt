package com.caiwuguan.domain.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.ui.graphics.vector.ImageVector

enum class Category(val displayName: String, val icon: String) {
    FOOD("餐饮", "🍜"),
    TRANSPORT("交通", "🚗"),
    SHOPPING("购物", "🛒"),
    ENTERTAINMENT("娱乐", "🎮"),
    HOUSING("住房", "🏠"),
    MEDICAL("医疗", "💊"),
    EDUCATION("教育", "📚"),
    TRANSFER("转账", "💸"),
    RED_PACKET("红包", "🧧"),
    SALARY("工资", "💰"),
    INVESTMENT("投资", "📈"),
    OTHER("其他", "📦");

    companion object {
        /**
         * 获取分类对应的 Material Icon
         */
        fun getMaterialIcon(category: Category): ImageVector {
            return when (category) {
                FOOD -> Icons.Filled.Restaurant
                TRANSPORT -> Icons.Filled.DirectionsCar
                SHOPPING -> Icons.Filled.ShoppingCart
                ENTERTAINMENT -> Icons.Filled.SportsEsports
                HOUSING -> Icons.Filled.Home
                MEDICAL -> Icons.Filled.LocalHospital
                EDUCATION -> Icons.Filled.MenuBook
                TRANSFER -> Icons.Filled.SwapHoriz
                RED_PACKET -> Icons.Filled.CardGiftcard
                SALARY -> Icons.Filled.AccountBalanceWallet
                INVESTMENT -> Icons.Filled.TrendingUp
                OTHER -> Icons.Filled.MoreHoriz
            }
        }
    }
}
