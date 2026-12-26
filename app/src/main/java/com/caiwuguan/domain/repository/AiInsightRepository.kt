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

    /** 同月同类型替换，其他类型与历史月份保留；空列表不操作。 */
    suspend fun replaceMonthlyInsights(year: Int, month: Int, insights: List<AiInsight>)
    suspend fun markAsRead(id: Long)
    suspend fun markAllAsRead()
    suspend fun delete(insight: AiInsight)
    suspend fun deleteOlderThan(year: Int, month: Int)
}
