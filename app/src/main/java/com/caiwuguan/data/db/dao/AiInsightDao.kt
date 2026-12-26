package com.caiwuguan.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.caiwuguan.data.db.entity.AiInsightEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AiInsightDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(insight: AiInsightEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(insights: List<AiInsightEntity>): List<Long>

    @Update
    suspend fun update(insight: AiInsightEntity)

    @Delete
    suspend fun delete(insight: AiInsightEntity)

    @Query("SELECT * FROM ai_insights ORDER BY createdAt DESC")
    fun getAll(): Flow<List<AiInsightEntity>>

    @Query("SELECT * FROM ai_insights WHERE year = :year AND month = :month ORDER BY createdAt DESC")
    fun getByYearMonth(year: Int, month: Int): Flow<List<AiInsightEntity>>

    @Query("SELECT * FROM ai_insights WHERE year = :year AND month = :month ORDER BY createdAt DESC")
    suspend fun getByYearMonthOnce(year: Int, month: Int): List<AiInsightEntity>

    @Query("SELECT * FROM ai_insights WHERE type = :type ORDER BY createdAt DESC")
    fun getByType(type: String): Flow<List<AiInsightEntity>>

    @Query("SELECT * FROM ai_insights WHERE id = :id")
    fun getById(id: Long): Flow<AiInsightEntity?>

    @Query("SELECT * FROM ai_insights WHERE isRead = 0 ORDER BY createdAt DESC")
    fun getUnread(): Flow<List<AiInsightEntity>>

    @Query("UPDATE ai_insights SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: Long)

    @Query("UPDATE ai_insights SET isRead = 1")
    suspend fun markAllAsRead()

    @Query("SELECT COUNT(*) FROM ai_insights WHERE isRead = 0")
    fun getUnreadCount(): Flow<Int>

    @Query("DELETE FROM ai_insights WHERE year = :year AND month = :month AND type IN (:types)")
    suspend fun deleteByTypes(year: Int, month: Int, types: List<String>)

    @Transaction
    suspend fun replaceMonthlyInsights(
        year: Int,
        month: Int,
        insights: List<AiInsightEntity>
    ) {
        val unique = insights.distinctBy { it.type }
        if (unique.isEmpty()) return

        val existing = getByYearMonthOnce(year, month).associateBy { it.type }
        val preserved = unique.map { insight ->
            val old = existing[insight.type]
            if (old != null) {
                insight.copy(id = old.id, isRead = old.isRead, createdAt = old.createdAt)
            } else {
                insight
            }
        }

        deleteByTypes(year, month, unique.map { it.type })
        insertAll(preserved)
    }

    @Query("DELETE FROM ai_insights WHERE year < :year OR (year = :year AND month < :month)")
    suspend fun deleteOlderThan(year: Int, month: Int)
}
