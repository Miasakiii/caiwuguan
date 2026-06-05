package com.caiwuguan.domain.repository

import com.caiwuguan.domain.model.BillTemplate
import kotlinx.coroutines.flow.Flow

interface BillTemplateRepository {
    fun getAll(): Flow<List<BillTemplate>>
    fun getTopUsed(limit: Int): Flow<List<BillTemplate>>
    suspend fun getById(id: Long): BillTemplate?
    suspend fun insert(template: BillTemplate): Long
    suspend fun update(template: BillTemplate)
    suspend fun deleteById(id: Long)
    suspend fun incrementUseCount(id: Long)
}
