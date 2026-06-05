package com.caiwuguan.data.db.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Migration from version 4 to 5
 * - Add ai_insights table for AI-generated financial insights
 */
val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `ai_insights` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `type` TEXT NOT NULL,
                `title` TEXT NOT NULL,
                `content` TEXT NOT NULL,
                `severity` TEXT NOT NULL DEFAULT 'INFO',
                `year` INTEGER NOT NULL,
                `month` INTEGER NOT NULL,
                `isRead` INTEGER NOT NULL DEFAULT 0,
                `createdAt` INTEGER NOT NULL
            )
            """.trimIndent()
        )

        database.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_ai_insights_type` ON `ai_insights` (`type`)"
        )

        database.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_ai_insights_year_month` ON `ai_insights` (`year`, `month`)"
        )

        database.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_ai_insights_createdAt` ON `ai_insights` (`createdAt`)"
        )
    }
}
