package com.caiwuguan

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.caiwuguan.data.db.database.AppDatabase
import com.caiwuguan.data.db.entity.AiInsightEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AiInsightDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: com.caiwuguan.data.db.dao.AiInsightDao

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
        dao = database.aiInsightDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun replaceMonthlyInsightsReplacesSameTypeAndPreservesOtherTypes() = runTest {
        dao.insert(insight(type = "MONTHLY_REPORT", title = "旧月报", year = 2026, month = 12))
        dao.insert(insight(type = "BUDGET_ALERT", title = "旧预算", year = 2026, month = 12))
        dao.insert(insight(type = "MONTHLY_REPORT", title = "历史月报", year = 2026, month = 11))

        dao.replaceMonthlyInsights(
            2026,
            12,
            listOf(insight(type = "MONTHLY_REPORT", title = "新月报", year = 2026, month = 12))
        )

        val current = dao.getByYearMonth(2026, 12).first()
        assertEquals(2, current.size)
        assertEquals("新月报", current.first { it.type == "MONTHLY_REPORT" }.title)
        assertEquals("旧预算", current.first { it.type == "BUDGET_ALERT" }.title)
        assertEquals("历史月报", dao.getByYearMonth(2026, 11).first().single().title)
    }

    @Test
    fun replaceMonthlyInsightsKeepsReadStateAndIdForSameType() = runTest {
        val old = insight(type = "MONTHLY_REPORT", title = "旧月报", year = 2026, month = 12)
        val oldId = dao.insert(old)
        dao.markAsRead(oldId)

        dao.replaceMonthlyInsights(
            2026,
            12,
            listOf(old.copy(id = 0, title = "新月报", isRead = false))
        )

        val updated = dao.getByYearMonth(2026, 12).first().single()
        assertEquals(oldId, updated.id)
        assertTrue(updated.isRead)
        assertEquals("新月报", updated.title)
    }

    @Test
    fun replaceMonthlyInsightsEmptyListIsNoOp() = runTest {
        dao.insert(insight(type = "MONTHLY_REPORT", title = "保留", year = 2026, month = 12))

        dao.replaceMonthlyInsights(2026, 12, emptyList())

        assertEquals("保留", dao.getByYearMonth(2026, 12).first().single().title)
    }

    private fun insight(
        type: String,
        title: String,
        year: Int,
        month: Int
    ) = AiInsightEntity(
        type = type,
        title = title,
        content = title,
        severity = "INFO",
        year = year,
        month = month
    )
}
