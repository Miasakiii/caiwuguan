package com.caiwuguan

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.caiwuguan.data.db.dao.BillDao
import com.caiwuguan.data.db.database.AppDatabase
import com.caiwuguan.data.db.entity.BillEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BillCrudTest {

    private lateinit var database: AppDatabase
    private lateinit var billDao: BillDao

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
        billDao = database.billDao()
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun insertAndQueryBill() = runTest {
        val bill = createTestBill(
            amount = 1500L,
            merchant = "星巴克",
            category = "FOOD"
        )

        val id = billDao.insert(bill)
        assertNotNull(id)

        val retrieved = billDao.getBillById(id)
        assertNotNull(retrieved)
        assertEquals(1500L, retrieved!!.amount)
        assertEquals("星巴克", retrieved.merchant)
        assertEquals("FOOD", retrieved.category)
    }

    @Test
    fun updateBill() = runTest {
        val bill = createTestBill(amount = 1000L, merchant = "原始商户")
        val id = billDao.insert(bill)

        val updated = bill.copy(id = id, amount = 2000L, merchant = "更新商户")
        billDao.update(updated)

        val retrieved = billDao.getBillById(id)
        assertEquals(2000L, retrieved!!.amount)
        assertEquals("更新商户", retrieved.merchant)
    }

    @Test
    fun deleteBill() = runTest {
        val bill = createTestBill(amount = 500L)
        val id = billDao.insert(bill)

        val inserted = billDao.getBillById(id)
        assertNotNull(inserted)
        billDao.delete(inserted!!)

        val retrieved = billDao.getBillById(id)
        assertNull(retrieved)
    }

    @Test
    fun getMonthlyStats() = runTest {
        val now = System.currentTimeMillis()
        val oneDay = 24 * 60 * 60 * 1000L

        billDao.insert(createTestBill(amount = 1000L, timestamp = now))
        billDao.insert(createTestBill(amount = 2000L, timestamp = now - oneDay))
        billDao.insert(createTestBill(amount = 3000L, timestamp = now - 2 * oneDay))

        val monthStart = now - 30 * oneDay
        val total = billDao.getTotalExpense(monthStart, now + oneDay).first()

        assertNotNull(total)
        assertEquals(6000L, total!!)
    }

    @Test
    fun duplicateInsertIgnored() = runTest {
        val bill = createTestBill(
            amount = 1000L,
            source = "WECHAT",
            transactionId = "TXN001"
        )

        val id1 = billDao.insert(bill)
        val id2 = billDao.insert(bill)

        assertTrue("首次插入应返回有效 ID", id1 > 0L)
        assertEquals("IGNORE 冲突应返回 -1L", -1L, id2)
    }

    private fun createTestBill(
        amount: Long = 1000L,
        merchant: String = "测试商户",
        category: String = "OTHER",
        source: String = "CASH",
        transactionId: String? = null,
        timestamp: Long = System.currentTimeMillis()
    ): BillEntity {
        return BillEntity(
            amount = amount,
            type = "EXPENSE",
            category = category,
            merchant = merchant,
            source = source,
            transactionId = transactionId,
            timestamp = timestamp
        )
    }
}
