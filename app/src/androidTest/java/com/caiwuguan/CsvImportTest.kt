package com.caiwuguan

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.caiwuguan.data.db.dao.BillDao
import com.caiwuguan.data.db.database.AppDatabase
import com.caiwuguan.data.db.entity.BillEntity
import com.caiwuguan.domain.model.Deduplicator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * CSV 导入端到端测试
 * 测试导入 → 去重 → 存储流程
 */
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
        deduplicator = Deduplicator(billDao)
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
                source = "wechat_csv",
                timestamp = 1000L
            ),
            createTestBill(
                amount = 2000L,
                merchant = "肯德基",
                source = "wechat_csv",
                timestamp = 2000L
            ),
            createTestBill(
                amount = 3000L,
                merchant = "美团",
                source = "wechat_csv",
                timestamp = 3000L
            )
        )

        var importedCount = 0
        for (bill in bills) {
            val check = deduplicator.checkDuplicate(bill)
            if (check !is com.caiwuguan.domain.model.DuplicateCheckResult.Duplicate) {
                billDao.insert(bill)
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
            source = "wechat_csv",
            transactionId = "TXN001",
            timestamp = 1000L
        )

        // 第一次导入
        billDao.insert(bill)

        // 第二次导入（相同 transactionId）
        val duplicateBill = bill.copy(id = 0) // 重置 id
        val check = deduplicator.checkDuplicate(duplicateBill)

        assertTrue("应该检测到重复", check is com.caiwuguan.domain.model.DuplicateCheckResult.Duplicate)
    }

    @Test
    fun importWithFuzzyDuplicates() = runTest {
        val timestamp = System.currentTimeMillis()

        // 第一笔账单
        val bill1 = createTestBill(
            amount = 1000L,
            merchant = "星巴克",
            source = "wechat_csv",
            timestamp = timestamp
        )
        billDao.insert(bill1)

        // 3 分钟后的相似账单（模糊匹配）
        val bill2 = createTestBill(
            amount = 1000L,
            merchant = "星巴克",
            source = "wechat_csv",
            timestamp = timestamp + 3 * 60 * 1000
        )

        val check = deduplicator.checkDuplicate(bill2)
        assertTrue("应该检测到模糊重复", check is com.caiwuguan.domain.model.DuplicateCheckResult.FuzzyDuplicate)
    }

    @Test
    fun importDifferentSourcesNoDuplicate() = runTest {
        val timestamp = System.currentTimeMillis()

        // 微信导入
        val wechatBill = createTestBill(
            amount = 1000L,
            merchant = "星巴克",
            source = "wechat_csv",
            timestamp = timestamp
        )
        billDao.insert(wechatBill)

        // 支付宝导入（不同来源，不同交易号）
        val alipayBill = createTestBill(
            amount = 1000L,
            merchant = "星巴克",
            source = "alipay_csv",
            transactionId = "ALI001",
            timestamp = timestamp
        )

        val check = deduplicator.checkDuplicate(alipayBill)
        // 不同来源且不同交易号，不应该是精确重复
        assertTrue("不同来源不应重复",
            check !is com.caiwuguan.domain.model.DuplicateCheckResult.Duplicate)
    }

    private fun createTestBill(
        amount: Long = 1000L,
        merchant: String = "测试商户",
        category: String = "其他",
        source: String = "manual",
        transactionId: String? = null,
        timestamp: Long = System.currentTimeMillis()
    ): BillEntity {
        return BillEntity(
            amount = amount,
            isExpense = true,
            category = category,
            merchant = merchant,
            source = source,
            transactionId = transactionId,
            timestamp = timestamp,
            note = null,
            ledgerId = 1L
        )
    }
}
