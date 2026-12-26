package com.caiwuguan.data.db.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_8_9 = object : Migration(8, 9) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // 历史版本可能已存在重复交易单号，先保留每组最小 id，避免唯一索引创建失败。
        db.execSQL(
            """
            DELETE FROM bills
            WHERE transactionId IS NOT NULL AND id NOT IN (
                SELECT MIN(id) FROM bills
                WHERE transactionId IS NOT NULL
                GROUP BY source, transactionId
            )
            """.trimIndent()
        )

        // Drop the old non-unique index and create a new unique one
        db.execSQL("DROP INDEX IF EXISTS index_bills_source_transactionId")
        db.execSQL("CREATE UNIQUE INDEX index_bills_source_transactionId ON bills (source, transactionId)")
    }
}
