package com.caiwuguan.data.db.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.caiwuguan.data.db.dao.AiInsightDao
import com.caiwuguan.data.db.dao.BillDao
import com.caiwuguan.data.db.dao.BillTemplateDao
import com.caiwuguan.data.db.dao.BudgetDao
import com.caiwuguan.data.db.dao.ChatDao
import com.caiwuguan.data.db.dao.CustomCategoryDao
import com.caiwuguan.data.db.dao.LedgerDao
import com.caiwuguan.data.db.dao.MerchantCategoryDao
import com.caiwuguan.data.db.dao.MonthlyStatsDao
import com.caiwuguan.data.db.dao.UserPreferenceDao
import com.caiwuguan.data.db.entity.AiInsightEntity
import com.caiwuguan.data.db.entity.BillEntity
import com.caiwuguan.data.db.entity.BillTemplateEntity
import com.caiwuguan.data.db.entity.BudgetEntity
import com.caiwuguan.data.db.entity.ChatConversationEntity
import com.caiwuguan.data.db.entity.ChatMessageEntity
import com.caiwuguan.data.db.entity.CustomCategoryEntity
import com.caiwuguan.data.db.entity.LedgerEntity
import com.caiwuguan.data.db.entity.MerchantCategoryEntity
import com.caiwuguan.data.db.entity.MonthlyStatsEntity
import com.caiwuguan.data.db.entity.UserPreferenceEntity
import com.caiwuguan.data.db.migration.MIGRATION_2_3
import com.caiwuguan.data.db.migration.MIGRATION_3_4
import com.caiwuguan.data.db.migration.MIGRATION_4_5
import com.caiwuguan.data.db.migration.MIGRATION_5_6
import com.caiwuguan.data.db.migration.MIGRATION_6_7
import com.caiwuguan.data.db.migration.MIGRATION_7_8
import com.caiwuguan.data.db.migration.MIGRATION_8_9

@Database(
    entities = [
        BillEntity::class,
        BudgetEntity::class,
        LedgerEntity::class,
        MerchantCategoryEntity::class,
        MonthlyStatsEntity::class,
        ChatConversationEntity::class,
        ChatMessageEntity::class,
        AiInsightEntity::class,
        UserPreferenceEntity::class,
        BillTemplateEntity::class,
        CustomCategoryEntity::class
    ],
    version = 9,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun aiInsightDao(): AiInsightDao
    abstract fun billDao(): BillDao
    abstract fun billTemplateDao(): BillTemplateDao
    abstract fun budgetDao(): BudgetDao
    abstract fun chatDao(): ChatDao
    abstract fun customCategoryDao(): CustomCategoryDao
    abstract fun ledgerDao(): LedgerDao
    abstract fun merchantCategoryDao(): MerchantCategoryDao
    abstract fun monthlyStatsDao(): MonthlyStatsDao
    abstract fun userPreferenceDao(): UserPreferenceDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "caiwuguan_database"
                )
                    .addMigrations(
                        MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5,
                        MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8,
                        MIGRATION_8_9
                    )
                    // 初始提交即为数据库 v2，v1 从未发布；缺少迁移路径时必须明确失败，不能静默清库。
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
