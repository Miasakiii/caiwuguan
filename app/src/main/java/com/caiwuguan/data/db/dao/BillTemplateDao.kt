package com.caiwuguan.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.caiwuguan.data.db.entity.BillTemplateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BillTemplateDao {

    @Query("SELECT * FROM bill_templates ORDER BY useCount DESC, createdAt DESC")
    fun getAll(): Flow<List<BillTemplateEntity>>

    @Query("SELECT * FROM bill_templates ORDER BY useCount DESC LIMIT :limit")
    fun getTopUsed(limit: Int): Flow<List<BillTemplateEntity>>

    @Query("SELECT * FROM bill_templates WHERE id = :id")
    suspend fun getById(id: Long): BillTemplateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(template: BillTemplateEntity): Long

    @Update
    suspend fun update(template: BillTemplateEntity)

    @Query("DELETE FROM bill_templates WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE bill_templates SET useCount = useCount + 1 WHERE id = :id")
    suspend fun incrementUseCount(id: Long)
}
