package com.caiwuguan.domain.model

import com.caiwuguan.domain.repository.DeduplicationRepository
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.util.Calendar

class DeduplicatorTest {

    private lateinit var deduplicationRepository: DeduplicationRepository
    private lateinit var deduplicator: Deduplicator

    @Before
    fun setup() {
        deduplicationRepository = mockk(relaxed = true)
        deduplicator = Deduplicator(deduplicationRepository)
    }

    // ========== 精确匹配 ==========

    @Test
    fun `exact match when same source and transactionId`() = runTest {
        // Arrange
        val bill = createBill(
            source = PaymentSource.WECHAT,
            transactionId = "TXN001",
            amount = 1000L,
            merchant = "星巴克"
        )
        coEvery { deduplicationRepository.findByTransactionId("WECHAT", "TXN001") } returns 42L

        // Act
        val result = deduplicator.check(bill)

        // Assert
        assertTrue(result is DuplicateCheckResult.Duplicate)
        val dup = result as DuplicateCheckResult.Duplicate
        assertEquals(DuplicateCheckResult.MatchType.EXACT, dup.matchType)
        assertEquals(42L, dup.existingBillId)
    }

    @Test
    fun `no exact match when transactionId is null`() = runTest {
        // Arrange
        val bill = createBill(
            source = PaymentSource.WECHAT,
            transactionId = null,
            amount = 1000L,
            merchant = "星巴克"
        )
        coEvery { deduplicationRepository.findDuplicate(any(), any(), any(), any(), any(), any()) } returns null
        coEvery { deduplicationRepository.findLooseDuplicate(any(), any(), any(), any(), any(), any()) } returns null

        // Act
        val result = deduplicator.check(bill)

        // Assert
        assertTrue(result is DuplicateCheckResult.Unique)
        coVerify(exactly = 0) { deduplicationRepository.findByTransactionId(any(), any()) }
    }

    // ========== 模糊匹配（±5 分钟）==========

    @Test
    fun `fuzzy match within 5 minute window`() = runTest {
        // Arrange
        val timestamp = 1718500000000L
        val bill = createBill(
            source = PaymentSource.WECHAT,
            transactionId = null,
            amount = 3200L,
            merchant = "星巴克",
            timestamp = timestamp
        )
        coEvery {
            deduplicationRepository.findDuplicate("WECHAT", "EXPENSE", 3200L, "星巴克", any(), any())
        } returns 99L

        // Act
        val result = deduplicator.check(bill)

        // Assert
        assertTrue(result is DuplicateCheckResult.Duplicate)
        val dup = result as DuplicateCheckResult.Duplicate
        assertEquals(DuplicateCheckResult.MatchType.FUZZY, dup.matchType)
        assertEquals(99L, dup.existingBillId)
    }

    @Test
    fun `fuzzy match checks correct time window and bill type`() = runTest {
        // Arrange
        val timestamp = 1000000L
        val windowMs = 5 * 60 * 1000L
        val bill = createBill(
            source = PaymentSource.ALIPAY,
            type = BillType.INCOME,
            transactionId = null,
            amount = 5000L,
            merchant = "肯德基",
            timestamp = timestamp
        )
        coEvery {
            deduplicationRepository.findDuplicate(
                "ALIPAY", "INCOME", 5000L, "肯德基", timestamp - windowMs, timestamp + windowMs
            )
        } returns 1L

        // Act
        deduplicator.check(bill)

        // Assert
        coVerify {
            deduplicationRepository.findDuplicate(
                "ALIPAY", "INCOME", 5000L, "肯德基", timestamp - windowMs, timestamp + windowMs
            )
        }
    }

    // ========== 宽松匹配（同一天，跨来源，同收支类型）==========

    @Test
    fun `loose match on same day different source`() = runTest {
        // Arrange
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val bill = createBill(
            source = PaymentSource.ALIPAY,
            transactionId = null,
            amount = 1000L,
            merchant = "星巴克",
            timestamp = today
        )
        coEvery { deduplicationRepository.findDuplicate(any(), any(), any(), any(), any(), any()) } returns null

        val cal = Calendar.getInstance().apply {
            timeInMillis = today
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val dayStart = cal.timeInMillis
        cal.add(Calendar.DAY_OF_MONTH, 1)
        val dayEnd = cal.timeInMillis

        coEvery {
            deduplicationRepository.findLooseDuplicate("ALIPAY", "EXPENSE", 1000L, "星巴克", dayStart, dayEnd)
        } returns 77L

        // Act
        val result = deduplicator.check(bill)

        // Assert
        assertTrue(result is DuplicateCheckResult.Duplicate)
        val dup = result as DuplicateCheckResult.Duplicate
        assertEquals(DuplicateCheckResult.MatchType.LOOSE, dup.matchType)
        assertEquals(77L, dup.existingBillId)
    }

    // ========== 无匹配 ==========

    @Test
    fun `returns unique when no duplicate found`() = runTest {
        // Arrange
        val bill = createBill(
            source = PaymentSource.WECHAT,
            transactionId = null,
            amount = 9999L,
            merchant = "新商户",
            timestamp = 1718500000000L
        )
        coEvery { deduplicationRepository.findDuplicate(any(), any(), any(), any(), any(), any()) } returns null
        coEvery { deduplicationRepository.findLooseDuplicate(any(), any(), any(), any(), any(), any()) } returns null

        // Act
        val result = deduplicator.check(bill)

        // Assert
        assertTrue(result is DuplicateCheckResult.Unique)
        assertEquals("未发现重复交易", (result as DuplicateCheckResult.Unique).suggestion)
    }

    // ========== 优先级测试 ==========

    @Test
    fun `exact match takes priority over fuzzy`() = runTest {
        // Arrange
        val bill = createBill(
            source = PaymentSource.WECHAT,
            transactionId = "TXN001",
            amount = 1000L,
            merchant = "星巴克"
        )
        coEvery { deduplicationRepository.findByTransactionId("WECHAT", "TXN001") } returns 1L
        coEvery { deduplicationRepository.findDuplicate(any(), any(), any(), any(), any(), any()) } returns 2L

        // Act
        val result = deduplicator.check(bill)

        // Assert
        assertTrue(result is DuplicateCheckResult.Duplicate)
        assertEquals(DuplicateCheckResult.MatchType.EXACT, (result as DuplicateCheckResult.Duplicate).matchType)
        coVerify(exactly = 0) { deduplicationRepository.findDuplicate(any(), any(), any(), any(), any(), any()) }
    }

    @Test
    fun `fuzzy match takes priority over loose`() = runTest {
        // Arrange
        val bill = createBill(
            source = PaymentSource.WECHAT,
            transactionId = null,
            amount = 1000L,
            merchant = "星巴克",
            timestamp = 1718500000000L
        )
        coEvery { deduplicationRepository.findDuplicate(any(), any(), any(), any(), any(), any()) } returns 10L

        // Act
        val result = deduplicator.check(bill)

        // Assert
        assertTrue(result is DuplicateCheckResult.Duplicate)
        assertEquals(DuplicateCheckResult.MatchType.FUZZY, (result as DuplicateCheckResult.Duplicate).matchType)
        coVerify(exactly = 0) { deduplicationRepository.findLooseDuplicate(any(), any(), any(), any(), any(), any()) }
    }

    // ========== 辅助方法 ==========

    private fun createBill(
        source: PaymentSource = PaymentSource.WECHAT,
        type: BillType = BillType.EXPENSE,
        transactionId: String? = null,
        amount: Long = 1000L,
        merchant: String = "测试商户",
        timestamp: Long = System.currentTimeMillis()
    ): Bill {
        return Bill(
            amount = amount,
            type = type,
            category = Category.OTHER,
            merchant = merchant,
            source = source,
            transactionId = transactionId,
            timestamp = timestamp
        )
    }
}
