package com.caiwuguan

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.caiwuguan.data.db.dao.BillDao
import com.caiwuguan.data.db.database.AppDatabase
import com.caiwuguan.data.db.entity.BillEntity
import com.caiwuguan.data.repository.DeduplicationRepositoryImpl
import com.caiwuguan.domain.model.Bill
import com.caiwuguan.domain.model.BillType
import com.caiwuguan.domain.model.Category
import com.caiwuguan.domain.model.Deduplicator
import com.caiwuguan.domain.model.DuplicateCheckResult
import com.caiwuguan.domain.model.PaymentSource
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CsvImportTest {

    private lateinit var database: AppDatabase
    private lateinit var billDao: BillDao
    private lateinit var deduplicator: Deduplicator

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
        billDao = database.billDao()
        deduplicator = Deduplicator(DeduplicationRepositoryImpl(billDao))
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun importBillsWithoutDuplicates() = runTest {
        val bills = listOf(
            createTestBill(
                amount = 1000L,
                merchant = "星巴克",
                source = PaymentSource.WECHAT,
                timestamp = 1000L
            ),
            createTestBill(
                amount = 2000L,
                merchant = "肯德基",
                source = PaymentSource.WECHAT,
                timestamp = 2000L
            ),
            createTestBill(
                amount = 3000L,
                merchant = "美团",
                source = PaymentSource.WECHAT,
                timestamp = 3000L
            )
        )

        var importedCount = 0
        for (bill in bills) {
            val check = deduplicator.check(bill)
            if (check is DuplicateCheckResult.Unique) {
                billDao.insert(toEntity(bill))
                importedCount++
            }
        }

        assertEquals("应该导入 3 条", 3, importedCount)

        val allBills = billDao.getAllBills().first()
        assertEquals("数据库应该有 3 条", 3, allBills.size)
    }

    @Test
    fun importWithExactDuplicates() = runTest {
        val bill = createTestBill(
            amount = 1000L,
            merchant = "星巴克",
            source = PaymentSource.WECHAT,
            transactionId = "TXN001",
            timestamp = 1000L
        )

        billDao.insert(toEntity(bill))

        val duplicateBill = bill.copy(id = 0)
        val check = deduplicator.check(duplicateBill)

        assertTrue("应该检测到重复", check is DuplicateCheckResult.Duplicate)
    }

    @Test
    fun importWithFuzzyDuplicates() = runTest {
        val timestamp = System.currentTimeMillis()

        val bill1 = createTestBill(
            amount = 1000L,
            merchant = "星巴克",
            source = PaymentSource.WECHAT,
            timestamp = timestamp
        )
        billDao.insert(toEntity(bill1))

        val bill2 = createTestBill(
            amount = 1000L,
            merchant = "星巴克",
            source = PaymentSource.WECHAT,
            timestamp = timestamp + 3 * 60 * 1000
        )

        val check = deduplicator.check(bill2)
        assertTrue("应该检测到模糊重复",
            check is DuplicateCheckResult.Duplicate &&
            (check as DuplicateCheckResult.Duplicate).matchType == DuplicateCheckResult.MatchType.FUZZY)
    }

    @Test
    fun importDifferentSourcesSameDayLooseDuplicate() = runTest {
        val timestamp = System.currentTimeMillis()

        val wechatBill = createTestBill(
            amount = 1000L,
            merchant = "星巴克",
            source = PaymentSource.WECHAT,
            timestamp = timestamp
        )
        billDao.insert(toEntity(wechatBill))

        val alipayBill = createTestBill(
            amount = 1000L,
            merchant = "星巴克",
            source = PaymentSource.ALIPAY,
            transactionId = "ALI001",
            timestamp = timestamp
        )

        // 宽松匹配：同日同商户同金额 → 跨来源去重（设计意图）
        val check = deduplicator.check(alipayBill)
        assertTrue("同日同商户同金额应检测为宽松重复",
            check is DuplicateCheckResult.Duplicate &&
            (check as DuplicateCheckResult.Duplicate).matchType == DuplicateCheckResult.MatchType.LOOSE)
    }

    private fun createTestBill(
        amount: Long = 1000L,
        merchant: String = "测试商户",
        category: Category = Category.OTHER,
        source: PaymentSource = PaymentSource.CASH,
        transactionId: String? = null,
        timestamp: Long = System.currentTimeMillis()
    ): Bill {
        return Bill(
            amount = amount,
            type = BillType.EXPENSE,
            category = category,
            merchant = merchant,
            source = source,
            transactionId = transactionId,
            timestamp = timestamp
        )
    }

    private fun toEntity(bill: Bill): BillEntity {
        return BillEntity(
            id = bill.id,
            amount = bill.amount,
            type = bill.type.name,
            category = bill.category.name,
            merchant = bill.merchant,
            description = bill.description,
            source = bill.source.name,
            transactionId = bill.transactionId,
            notificationText = bill.notificationText,
            isAutoRecorded = bill.isAutoRecorded,
            timestamp = bill.timestamp,
            createdAt = bill.createdAt
        )
    }
}
