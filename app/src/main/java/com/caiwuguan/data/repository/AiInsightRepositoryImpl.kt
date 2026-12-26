package com.caiwuguan.data.repository

import com.caiwuguan.data.db.dao.AiInsightDao
import com.caiwuguan.data.db.entity.AiInsightEntity
import com.caiwuguan.domain.model.AiInsight
import com.caiwuguan.domain.repository.AiInsightRepository
import com.caiwuguan.util.toInsightTypeOrDefault
import com.caiwuguan.util.toSeverityOrDefault
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AiInsightRepositoryImpl @Inject constructor(
    private val aiInsightDao: AiInsightDao
) : AiInsightRepository {

    override fun getAll(): Flow<List<AiInsight>> =
        aiInsightDao.getAll().map { list -> list.map { it.toDomain() } }

    override fun getByYearMonth(year: Int, month: Int): Flow<List<AiInsight>> =
        aiInsightDao.getByYearMonth(year, month).map { list -> list.map { it.toDomain() } }

    override fun getUnread(): Flow<List<AiInsight>> =
        aiInsightDao.getUnread().map { list -> list.map { it.toDomain() } }

    override fun getUnreadCount(): Flow<Int> =
        aiInsightDao.getUnreadCount()

    override suspend fun insert(insight: AiInsight): Long =
        aiInsightDao.insert(insight.toEntity())

    override suspend fun insertAll(insights: List<AiInsight>): List<Long> =
        aiInsightDao.insertAll(insights.map { it.toEntity() })

    override suspend fun replaceMonthlyInsights(year: Int, month: Int, insights: List<AiInsight>) {
        require(insights.all { it.year == year && it.month == month }) {
            "Insight period does not match target month"
        }
        aiInsightDao.replaceMonthlyInsights(year, month, insights.map { it.toEntity() })
    }

    override suspend fun markAsRead(id: Long) =
        aiInsightDao.markAsRead(id)

    override suspend fun markAllAsRead() =
        aiInsightDao.markAllAsRead()

    override suspend fun delete(insight: AiInsight) =
        aiInsightDao.delete(insight.toEntity())

    override suspend fun deleteOlderThan(year: Int, month: Int) =
        aiInsightDao.deleteOlderThan(year, month)

    private fun AiInsightEntity.toDomain() = AiInsight(
        id = id,
        type = type.toInsightTypeOrDefault(),
        title = title,
        content = content,
        severity = severity.toSeverityOrDefault(),
        year = year,
        month = month,
        isRead = isRead,
        createdAt = createdAt
    )

    private fun AiInsight.toEntity() = AiInsightEntity(
        id = id,
        type = type.name,
        title = title,
        content = content,
        severity = severity.name,
        year = year,
        month = month,
        isRead = isRead,
        createdAt = createdAt
    )
}
