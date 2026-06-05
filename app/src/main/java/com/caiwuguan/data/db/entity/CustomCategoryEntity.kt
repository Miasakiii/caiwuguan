package com.caiwuguan.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "custom_categories")
data class CustomCategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,           // 分类名称
    val icon: String,           // 图标名称（Material Icons）
    val color: String,          // 颜色 hex，如 "#FF5722"
    val isExpense: Boolean,     // 适用于支出/收入
    val sortOrder: Int = 0,     // 排序顺序
    val isDefault: Boolean = false,  // 是否为系统默认分类
    val createdAt: Long = System.currentTimeMillis()
)
