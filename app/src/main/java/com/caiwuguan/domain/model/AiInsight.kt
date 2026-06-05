package com.caiwuguan.domain.model

data class AiInsight(
    val id: Long = 0,
    val type: InsightType,
    val title: String,
    val content: String,
    val severity: Severity = Severity.INFO,
    val year: Int,
    val month: Int,
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

enum class Severity {
    INFO,
    WARNING,
    ALERT
}
