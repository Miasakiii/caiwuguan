package com.caiwuguan.data.db.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_7_8 = object : Migration(7, 8) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS custom_categories (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                name TEXT NOT NULL,
                icon TEXT NOT NULL,
                color TEXT NOT NULL,
                isExpense INTEGER NOT NULL,
                sortOrder INTEGER NOT NULL DEFAULT 0,
                isDefault INTEGER NOT NULL DEFAULT 0,
                createdAt INTEGER NOT NULL
            )
        """.trimIndent())

        // 预插入默认支出分类
        val expenseCategories = listOf(
            Triple("餐饮", "Restaurant", "#FF5722"),
            Triple("交通", "DirectionsCar", "#2196F3"),
            Triple("购物", "ShoppingCart", "#9C27B0"),
            Triple("娱乐", "SportsEsports", "#FF9800"),
            Triple("住房", "Home", "#795548"),
            Triple("医疗", "LocalHospital", "#F44336"),
            Triple("教育", "MenuBook", "#3F51B5")
        )
        expenseCategories.forEachIndexed { index, (name, icon, color) ->
            db.execSQL("""
                INSERT INTO custom_categories (name, icon, color, isExpense, sortOrder, isDefault, createdAt)
                VALUES ('$name', '$icon', '$color', 1, $index, 1, ${System.currentTimeMillis()})
            """.trimIndent())
        }

        // 预插入默认收入/中性分类
        val incomeCategories = listOf(
            Triple("工资", "AccountBalanceWallet", "#4CAF50"),
            Triple("投资", "TrendingUp", "#00BCD4"),
            Triple("转账", "SwapHoriz", "#607D8B"),
            Triple("红包", "CardGiftcard", "#E91E63")
        )
        incomeCategories.forEachIndexed { index, (name, icon, color) ->
            db.execSQL("""
                INSERT INTO custom_categories (name, icon, color, isExpense, sortOrder, isDefault, createdAt)
                VALUES ('$name', '$icon', '$color', 0, $index, 1, ${System.currentTimeMillis()})
            """.trimIndent())
        }

        // 其他分类（支出+收入通用）
        db.execSQL("""
            INSERT INTO custom_categories (name, icon, color, isExpense, sortOrder, isDefault, createdAt)
            VALUES ('其他', 'MoreHoriz', '#9E9E9E', 1, 100, 1, ${System.currentTimeMillis()})
        """.trimIndent())
        db.execSQL("""
            INSERT INTO custom_categories (name, icon, color, isExpense, sortOrder, isDefault, createdAt)
            VALUES ('其他', 'MoreHoriz', '#9E9E9E', 0, 100, 1, ${System.currentTimeMillis()})
        """.trimIndent())
    }
}
