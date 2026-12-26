package com.caiwuguan.domain.repository

/**
 * 去重查询接口 — 由 data 层实现，domain 层 Deduplicator 依赖此接口
 */
interface DeduplicationRepository {

    /** 精确匹配：同 source + transactionId */
    suspend fun findByTransactionId(source: String, transactionId: String): Long?

    /** 模糊匹配：同 source + type + amount + merchant + 时间窗口 */
    suspend fun findDuplicate(
        source: String, type: String, amount: Long, merchant: String,
        timeStart: Long, timeEnd: Long
    ): Long?

    /** 宽松匹配：同 type + 跨 source + 同 amount + 同 merchant + 同一天 */
    suspend fun findLooseDuplicate(
        source: String, type: String, amount: Long, merchant: String,
        dayStart: Long, dayEnd: Long
    ): Long?
}
