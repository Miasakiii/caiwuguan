package com.caiwuguan.domain.model

import com.caiwuguan.domain.repository.DeduplicationRepository
import java.util.Calendar
import javax.inject.Inject

/**
 * 三级去重引擎
 */
class Deduplicator @Inject constructor(
    private val deduplicationRepository: DeduplicationRepository
) {
    /**
     * 三级去重策略：
     * 1. 精确匹配：source + transactionId → 命中则一定是重复
     * 2. 模糊匹配：source + amount + timestamp(±5min) + merchant → 同源近似
     * 3. 宽松匹配：amount + date + merchant → 跨来源去重
     */
    suspend fun check(bill: Bill): DuplicateCheckResult {
        // 精确匹配
        bill.transactionId?.let { transactionId ->
            val existingId = deduplicationRepository.findByTransactionId(bill.source.name, transactionId)
            if (existingId != null) return DuplicateCheckResult.Duplicate(
                DuplicateCheckResult.MatchType.EXACT, existingId
            )
        }

        // 模糊匹配（同源同收支类型，±5 分钟）
        val windowMs = 5 * 60 * 1000L
        val fuzzyId = deduplicationRepository.findDuplicate(
            bill.source.name, bill.type.name, bill.amount, bill.merchant,
            bill.timestamp - windowMs, bill.timestamp + windowMs
        )
        if (fuzzyId != null) return DuplicateCheckResult.Duplicate(
            DuplicateCheckResult.MatchType.FUZZY, fuzzyId
        )

        // 宽松匹配（同一天、同收支类型、跨来源）
        val cal = Calendar.getInstance().apply {
            timeInMillis = bill.timestamp
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val dayStart = cal.timeInMillis
        cal.add(Calendar.DAY_OF_MONTH, 1)
        val dayEnd = cal.timeInMillis
        val looseId = deduplicationRepository.findLooseDuplicate(
            bill.source.name, bill.type.name, bill.amount, bill.merchant, dayStart, dayEnd
        )
        if (looseId != null) return DuplicateCheckResult.Duplicate(
            DuplicateCheckResult.MatchType.LOOSE, looseId
        )

        return DuplicateCheckResult.Unique("未发现重复交易")
    }
}
