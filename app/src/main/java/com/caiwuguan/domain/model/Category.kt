package com.caiwuguan.domain.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.TrendingUp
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
                FOOD -> Icons.Outlined.Restaurant
                TRANSPORT -> Icons.Outlined.DirectionsCar
                SHOPPING -> Icons.Outlined.ShoppingCart
                ENTERTAINMENT -> Icons.Outlined.SportsEsports
                HOUSING -> Icons.Outlined.Home
                MEDICAL -> Icons.Outlined.LocalHospital
                EDUCATION -> Icons.Outlined.MenuBook
                TRANSFER -> Icons.Outlined.SwapHoriz
                RED_PACKET -> Icons.Outlined.CardGiftcard
                SALARY -> Icons.Outlined.AccountBalanceWallet
                INVESTMENT -> Icons.Outlined.TrendingUp
                OTHER -> Icons.Outlined.MoreHoriz
            }
        }
    }
}
