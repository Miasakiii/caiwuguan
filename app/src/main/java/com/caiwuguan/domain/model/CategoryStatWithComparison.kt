package com.caiwuguan.domain.model

data class CategoryStatWithComparison(
    val category: Category,
    val total: Long,
    val percentage: Float,
    val previousTotal: Long,
    val monthOverMonthChange: Long,
    val monthOverMonthRate: Float?
)
