package com.caiwuguan.domain.model

data class BillTemplate(
    val id: Long = 0,
    val name: String,
    val amount: Long,
    val isExpense: Boolean,
    val category: String,
    val merchant: String,
    val note: String,
    val useCount: Int = 0
)
