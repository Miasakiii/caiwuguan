package com.caiwuguan.domain.repository

import com.caiwuguan.domain.model.AiInsight
import kotlinx.coroutines.flow.Flow

interface AiInsightRepository {
    fun getAll(): Flow<List<AiInsight>>
    fun getByYearMonth(year: Int, month: Int): Flow<List<AiInsight>>
    fun getUnread(): Flow<List<AiInsight>>
    fun getUnreadCount(): Flow<Int>
    suspend fun insert(insight: AiInsight): Long
    suspend fun insertAll(insights: List<AiInsight>): List<Long>
    suspend fun markAsRead(id: Long)
    suspend fun markAllAsRead()
    suspend fun delete(insight: AiInsight)
    suspend fun deleteOlderThan(year: Int, month: Int)
}
