package com.caiwuguan.data.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "ai_insights",
    indices = [
        Index(value = ["type"]),
        Index(value = ["year", "month"]),
        Index(value = ["createdAt"])
    ]
)
data class AiInsightEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val type: String,
    val title: String,
    val content: String,
    val severity: String = "INFO",
    val year: Int,
    val month: Int,
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
