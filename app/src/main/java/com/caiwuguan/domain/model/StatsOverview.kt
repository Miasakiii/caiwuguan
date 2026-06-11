package com.caiwuguan.domain.model

data class StatsOverview(
    val expense: Long,
    val income: Long,
    val balance: Long,
    val monthlyAvgExpense: Long
)
