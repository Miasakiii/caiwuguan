package com.caiwuguan.domain.model

data class MonthlySummary(
    val month: Int,
    val expense: Long,
    val income: Long,
    val balance: Long
)
