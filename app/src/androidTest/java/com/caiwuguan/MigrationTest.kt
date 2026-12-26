package com.caiwuguan

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.caiwuguan.data.db.database.AppDatabase
import com.caiwuguan.data.db.migration.MIGRATION_8_9
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java
    )

    @Test
    fun migrate8To9PreservesBillsAndCreatesUniqueIndex() {
        helper.createDatabase(TEST_DB, 8).use { db ->
            insertBill(db, id = 1, transactionId = "TXN001", amount = 1000L)
            insertBill(db, id = 2, transactionId = "TXN002", amount = 2000L)
        }

        helper.runMigrationsAndValidate(TEST_DB, 9, true, MIGRATION_8_9).use { db ->
            db.query("SELECT COUNT(*) FROM bills").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals(2, cursor.getInt(0))
            }
            db.query("SELECT sql FROM sqlite_master WHERE type = 'index' AND name = 'index_bills_source_transactionId'").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertTrue(cursor.getString(0).contains("UNIQUE", ignoreCase = true))
            }
        }
    }

    @Test
    fun migrate8To9RemovesDuplicateTransactionIdsBeforeUniqueIndex() {
        helper.createDatabase(TEST_DB, 8).use { db ->
            insertBill(db, id = 1, transactionId = "TXN001", amount = 1000L)
            insertBill(db, id = 2, transactionId = "TXN001", amount = 1000L)
            insertBill(db, id = 3, transactionId = "TXN002", amount = 2000L)
            insertBill(db, id = 4, transactionId = null, amount = 3000L)
        }

        helper.runMigrationsAndValidate(TEST_DB, 9, true, MIGRATION_8_9).use { db ->
            db.query("SELECT id, amount FROM bills ORDER BY id").use { cursor ->
                assertTrue(cursor.moveToNext())
                assertEquals(1, cursor.getInt(0))
                assertEquals(1000L, cursor.getLong(1))
                assertTrue(cursor.moveToNext())
                assertEquals(3, cursor.getInt(0))
                assertEquals(2000L, cursor.getLong(1))
                assertTrue(cursor.moveToNext())
                assertEquals(4, cursor.getInt(0))
                assertEquals(3000L, cursor.getLong(1))
                assertEquals(false, cursor.moveToNext())
            }
        }
    }

    private fun insertBill(
        db: androidx.sqlite.db.SupportSQLiteDatabase,
        id: Long,
        transactionId: String?,
        amount: Long
    ) {
        db.execSQL(
            """
            INSERT INTO bills (
                id, amount, type, category, merchant, description, source,
                transactionId, notificationText, isAutoRecorded, timestamp, createdAt
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """.trimIndent(),
            arrayOf<Any?>(
                id,
                amount,
                "EXPENSE",
                "FOOD",
                "测试商户",
                "",
                "WECHAT",
                transactionId,
                null,
                0,
                1718500000000L,
                1718500000000L
            )
        )
    }

    private companion object {
        const val TEST_DB = "migration-test-db"
    }
}
