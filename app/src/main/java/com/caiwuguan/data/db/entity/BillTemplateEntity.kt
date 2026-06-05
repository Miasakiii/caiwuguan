package com.caiwuguan.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bill_templates")
data class BillTemplateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,           // 模板名称，如"早餐"
    val amount: Long,           // 金额（分）
    val isExpense: Boolean,     // 支出/收入
    val category: String,       // 分类
    val merchant: String,       // 商户
    val note: String,           // 备注
    val useCount: Int = 0,      // 使用次数（排序用）
    val createdAt: Long = System.currentTimeMillis()
)
