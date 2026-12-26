package com.caiwuguan

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.caiwuguan.data.db.database.AppDatabase
import com.caiwuguan.data.db.entity.BillEntity
import com.caiwuguan.data.repository.BillRepositoryImpl
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BillRepositoryDateRangeTest {

    private lateinit var database: AppDatabase
    private lateinit var repository: BillRepositoryImpl

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
        repository = BillRepositoryImpl(database.billDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun recentBillsAreFilteredBeforeLimitAndSortedDeterministically() = runTest {
        val dao = database.billDao()
        dao.insert(bill(id = 1, timestamp = 1000L, merchant = "范围内旧"))
        dao.insert(bill(id = 2, timestamp = 2000L, merchant = "范围内新"))
        dao.insert(bill(id = 3, timestamp = 2000L, merchant = "同时间大id"))
        dao.insert(bill(id = 4, timestamp = 3000L, merchant = "范围外"))

        val result = repository.getRecentBills(2, 1000L, 2000L).first()

        assertEquals(listOf("同时间大id", "范围内新"), result.map { it.merchant })
    }

    private fun bill(id: Long, timestamp: Long, merchant: String) = BillEntity(
        id = id,
        amount = 1000L,
        type = "EXPENSE",
        category = "FOOD",
        merchant = merchant,
        source = "CASH",
        timestamp = timestamp
    )
}
