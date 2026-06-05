package com.caiwuguan.data.repository

import com.caiwuguan.data.db.dao.BillTemplateDao
import com.caiwuguan.data.db.entity.BillTemplateEntity
import com.caiwuguan.domain.model.BillTemplate
import com.caiwuguan.domain.repository.BillTemplateRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BillTemplateRepositoryImpl @Inject constructor(
    private val dao: BillTemplateDao
) : BillTemplateRepository {

    override fun getAll(): Flow<List<BillTemplate>> {
        return dao.getAll().map { list -> list.map { it.toDomain() } }
    }

    override fun getTopUsed(limit: Int): Flow<List<BillTemplate>> {
        return dao.getTopUsed(limit).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getById(id: Long): BillTemplate? {
        return dao.getById(id)?.toDomain()
    }

    override suspend fun insert(template: BillTemplate): Long {
        return dao.insert(template.toEntity())
    }

    override suspend fun update(template: BillTemplate) {
        dao.update(template.toEntity())
    }

    override suspend fun deleteById(id: Long) {
        dao.deleteById(id)
    }

    override suspend fun incrementUseCount(id: Long) {
        dao.incrementUseCount(id)
    }

    private fun BillTemplateEntity.toDomain() = BillTemplate(
        id = id, name = name, amount = amount, isExpense = isExpense,
        category = category, merchant = merchant, note = note, useCount = useCount
    )

    private fun BillTemplate.toEntity() = BillTemplateEntity(
        id = id, name = name, amount = amount, isExpense = isExpense,
        category = category, merchant = merchant, note = note, useCount = useCount
    )
}
