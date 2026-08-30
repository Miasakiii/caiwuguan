package com.caiwuguan.data.repository

import com.caiwuguan.data.db.dao.BillDao
import com.caiwuguan.domain.repository.DeduplicationRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeduplicationRepositoryImpl @Inject constructor(
    private val billDao: BillDao
) : DeduplicationRepository {

    override suspend fun findByTransactionId(source: String, transactionId: String): Long? =
        billDao.findByTransactionId(source, transactionId)?.id

    override suspend fun findDuplicate(
        source: String, amount: Long, merchant: String,
        timeStart: Long, timeEnd: Long
    ): Long? =
        billDao.findDuplicate(source, amount, merchant, timeStart, timeEnd)?.id

    override suspend fun findLooseDuplicate(
        amount: Long, merchant: String,
        dayStart: Long, dayEnd: Long
    ): Long? =
        billDao.findLooseDuplicate(amount, merchant, dayStart, dayEnd)?.id
}
