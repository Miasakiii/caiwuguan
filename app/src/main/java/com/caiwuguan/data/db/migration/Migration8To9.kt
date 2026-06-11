package com.caiwuguan.data.db.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_8_9 = object : Migration(8, 9) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // Drop the old non-unique index and create a new unique one
        db.execSQL("DROP INDEX IF EXISTS index_bills_source_transactionId")
        db.execSQL("CREATE UNIQUE INDEX index_bills_source_transactionId ON bills (source, transactionId)")
    }
}
