package com.caiwuguan

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.caiwuguan.data.db.dao.BillDao
import com.caiwuguan.data.db.database.AppDatabase
import com.caiwuguan.data.db.entity.BillEntity
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DeduplicationDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var billDao: BillDao
    private val timestamp = 1_718_500_000_000L

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
        billDao = database.billDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun fuzzyDuplicateIncludesBillType() = runTest {
        billDao.insert(bill(type = "EXPENSE"))

        assertNotNull(billDao.findDuplicate("WECHAT", "EXPENSE", 1000L, "星巴克", timestamp - 1000L, timestamp + 1000L))
        assertNull(billDao.findDuplicate("WECHAT", "INCOME", 1000L, "星巴克", timestamp - 1000L, timestamp + 1000L))
    }

    @Test
    fun looseDuplicateRequiresDifferentSourceAndSameType() = runTest {
        billDao.insert(bill(type = "EXPENSE"))

        assertNotNull(
            billDao.findLooseDuplicate("ALIPAY", "EXPENSE", 1000L, "星巴克", timestamp - 1000L, timestamp + 1000L)
        )
        assertNull(
            billDao.findLooseDuplicate("WECHAT", "EXPENSE", 1000L, "星巴克", timestamp - 1000L, timestamp + 1000L)
        )
        assertNull(
            billDao.findLooseDuplicate("ALIPAY", "INCOME", 1000L, "星巴克", timestamp - 1000L, timestamp + 1000L)
        )
    }

    @Test
    fun exactDuplicateStillMatchesRegardlessOfType() = runTest {
        billDao.insert(bill(type = "EXPENSE", transactionId = "TXN001"))

        assertEquals(
            "TXN001",
            billDao.findByTransactionId("WECHAT", "TXN001")?.transactionId
        )
    }

    private fun bill(
        type: String,
        transactionId: String? = null
    ) = BillEntity(
        amount = 1000L,
        type = type,
        category = "FOOD",
        merchant = "星巴克",
        source = "WECHAT",
        transactionId = transactionId,
        timestamp = timestamp
    )
}
