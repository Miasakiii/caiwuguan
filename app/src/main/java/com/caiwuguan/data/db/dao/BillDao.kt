package com.caiwuguan.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.caiwuguan.data.db.entity.BillEntity
import com.caiwuguan.domain.model.CategoryAmount
import kotlinx.coroutines.flow.Flow

@Dao
interface BillDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(bill: BillEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(bills: List<BillEntity>): List<Long>

    @Update
    suspend fun update(bill: BillEntity)

    @Delete
    suspend fun delete(bill: BillEntity)

    @Query("SELECT * FROM bills WHERE id = :id")
    fun getById(id: Long): Flow<BillEntity?>

    @Query("SELECT * FROM bills WHERE timestamp BETWEEN :start AND :end ORDER BY timestamp DESC")
    fun getByDateRange(start: Long, end: Long): Flow<List<BillEntity>>

    @Query("SELECT * FROM bills ORDER BY timestamp DESC LIMIT :limit")
    fun getRecent(limit: Int = 5): Flow<List<BillEntity>>

    @Query(
        "SELECT * FROM bills " +
        "WHERE timestamp BETWEEN :start AND :end " +
        "ORDER BY timestamp DESC, id DESC LIMIT :limit"
    )
    fun getRecentByDateRange(limit: Int, start: Long, end: Long): Flow<List<BillEntity>>

    @Query("SELECT * FROM bills WHERE source = :source AND transactionId = :transactionId LIMIT 1")
    suspend fun findByTransactionId(source: String, transactionId: String): BillEntity?

    @Query(
        "SELECT * FROM bills " +
        "WHERE source = :source AND type = :type AND amount = :amount AND merchant = :merchant " +
        "AND timestamp BETWEEN :timeStart AND :timeEnd LIMIT 1"
    )
    suspend fun findDuplicate(
        source: String, type: String, amount: Long, merchant: String,
        timeStart: Long, timeEnd: Long
    ): BillEntity?

    @Query("SELECT SUM(amount) FROM bills WHERE type = 'EXPENSE' AND timestamp BETWEEN :start AND :end")
    fun getTotalExpense(start: Long, end: Long): Flow<Long?>

    @Query("SELECT SUM(amount) FROM bills WHERE type = 'INCOME' AND timestamp BETWEEN :start AND :end")
    fun getTotalIncome(start: Long, end: Long): Flow<Long?>

    @Query(
        "SELECT category, SUM(amount) as total FROM bills " +
        "WHERE type = 'EXPENSE' AND timestamp BETWEEN :start AND :end " +
        "GROUP BY category ORDER BY total DESC"
    )
    fun getCategoryBreakdown(start: Long, end: Long): Flow<List<CategoryAmount>>

    @Query(
        "SELECT * FROM bills " +
        "WHERE merchant LIKE '%' || :keyword || '%' " +
        "OR description LIKE '%' || :keyword || '%' " +
        "ORDER BY timestamp DESC"
    )
    fun search(keyword: String): Flow<List<BillEntity>>

    @Query(
        "SELECT * FROM bills " +
        "WHERE type = :type AND source != :source AND amount = :amount AND merchant = :merchant " +
        "AND timestamp BETWEEN :timeStart AND :timeEnd LIMIT 1"
    )
    suspend fun findLooseDuplicate(
        source: String, type: String, amount: Long, merchant: String,
        timeStart: Long, timeEnd: Long
    ): BillEntity?

    @Query("SELECT * FROM bills WHERE id = :id")
    suspend fun getBillById(id: Long): BillEntity?

    @Query("SELECT SUM(amount) FROM bills WHERE type = 'EXPENSE' AND category = :category AND timestamp BETWEEN :start AND :end")
    suspend fun getExpenseByCategory(category: String, start: Long, end: Long): Long?

    @Query("SELECT * FROM bills ORDER BY timestamp DESC")
    fun getAllBills(): Flow<List<BillEntity>>

    // ========== 年度统计查询 ==========

    @Query("SELECT SUM(amount) FROM bills WHERE type = 'EXPENSE' AND timestamp BETWEEN :start AND :end")
    fun getYearlyExpense(start: Long, end: Long): Flow<Long?>

    @Query("SELECT SUM(amount) FROM bills WHERE type = 'INCOME' AND timestamp BETWEEN :start AND :end")
    fun getYearlyIncome(start: Long, end: Long): Flow<Long?>

    @Query("SELECT COUNT(*) FROM bills WHERE timestamp BETWEEN :start AND :end")
    fun getBillCount(start: Long, end: Long): Flow<Int>

    @Query("SELECT * FROM bills WHERE type = 'EXPENSE' AND timestamp BETWEEN :start AND :end ORDER BY amount DESC LIMIT 1")
    fun getMaxSingleExpense(start: Long, end: Long): Flow<BillEntity?>

    @Query(
        "SELECT category, SUM(amount) as total FROM bills " +
        "WHERE type = 'EXPENSE' AND timestamp BETWEEN :start AND :end " +
        "GROUP BY category ORDER BY total DESC"
    )
    fun getYearlyCategoryStats(start: Long, end: Long): Flow<List<CategoryAmount>>

    @Query(
        "SELECT merchant, SUM(amount) as totalAmount, COUNT(*) as count FROM bills " +
        "WHERE type = 'EXPENSE' AND timestamp BETWEEN :start AND :end " +
        "GROUP BY merchant ORDER BY totalAmount DESC LIMIT :limit"
    )
    fun getTopMerchants(start: Long, end: Long, limit: Int): Flow<List<MerchantAmount>>

    // ========== 月度趋势查询 ==========

    @Query("SELECT SUM(amount) FROM bills WHERE type = 'EXPENSE' AND timestamp BETWEEN :start AND :end")
    fun getExpenseForRange(start: Long, end: Long): Flow<Long?>

    @Query("SELECT SUM(amount) FROM bills WHERE type = 'EXPENSE' AND timestamp BETWEEN :start AND :end")
    suspend fun getExpenseForRangeSuspend(start: Long, end: Long): Long?

    @Query(
        "SELECT CAST(strftime('%m', timestamp / 1000, 'unixepoch', 'localtime') AS INTEGER) as month, " +
        "SUM(amount) as totalAmount FROM bills " +
        "WHERE type = 'EXPENSE' AND timestamp BETWEEN :yearStart AND :yearEnd " +
        "GROUP BY month ORDER BY month"
    )
    suspend fun getMonthlyTrendForYear(yearStart: Long, yearEnd: Long): List<MonthlyAmount>

    // ========== 日消费查询（热力图）==========

    @Query(
        "SELECT CAST(strftime('%d', timestamp / 1000, 'unixepoch', 'localtime') AS INTEGER) as day, " +
        "SUM(amount) as totalAmount FROM bills " +
        "WHERE type = 'EXPENSE' AND timestamp BETWEEN :monthStart AND :monthEnd " +
        "GROUP BY day ORDER BY day"
    )
    fun getDailyExpenseForMonth(monthStart: Long, monthEnd: Long): Flow<List<DailyAmount>>

    // ========== 月度对比/报表查询 ==========

    @Query(
        "SELECT CAST(strftime('%m', timestamp / 1000, 'unixepoch', 'localtime') AS INTEGER) as month, " +
        "SUM(amount) as total FROM bills " +
        "WHERE type = 'EXPENSE' AND timestamp BETWEEN :yearStart AND :yearEnd " +
        "GROUP BY month ORDER BY month"
    )
    suspend fun getMonthlyExpenseByMonth(yearStart: Long, yearEnd: Long): List<MonthAmount>

    @Query(
        "SELECT CAST(strftime('%m', timestamp / 1000, 'unixepoch', 'localtime') AS INTEGER) as month, " +
        "SUM(amount) as total FROM bills " +
        "WHERE type = 'INCOME' AND timestamp BETWEEN :yearStart AND :yearEnd " +
        "GROUP BY month ORDER BY month"
    )
    suspend fun getMonthlyIncomeByMonth(yearStart: Long, yearEnd: Long): List<MonthAmount>

    @Query(
        "SELECT category, SUM(amount) as total FROM bills " +
        "WHERE type = 'EXPENSE' AND timestamp BETWEEN :start AND :end " +
        "GROUP BY category ORDER BY total DESC"
    )
    suspend fun getCategoryBreakdownSuspend(start: Long, end: Long): List<CategoryAmount>

    @Query(
        "SELECT type, " +
        "CAST(strftime('%m', timestamp / 1000, 'unixepoch', 'localtime') AS INTEGER) as month, " +
        "SUM(amount) as total " +
        "FROM bills WHERE timestamp BETWEEN :yearStart AND :yearEnd " +
        "GROUP BY type, month"
    )
    suspend fun getMonthlyBreakdownByType(yearStart: Long, yearEnd: Long): List<MonthlyTypeAmount>

    // ========== Top 商户查询（过滤空商户）==========

    @Query(
        "SELECT merchant, SUM(amount) as totalAmount, COUNT(*) as count FROM bills " +
        "WHERE type = 'EXPENSE' AND merchant != '' AND timestamp BETWEEN :start AND :end " +
        "GROUP BY merchant ORDER BY totalAmount DESC LIMIT :limit"
    )
    suspend fun getTopMerchantsFiltered(start: Long, end: Long, limit: Int): List<MerchantAmount>
}

data class MerchantAmount(
    val merchant: String,
    val totalAmount: Long,
    val count: Int
)

data class DailyAmount(
    val day: Int,
    val totalAmount: Long
)

data class MonthlyAmount(
    val month: Int,
    val totalAmount: Long
)

data class MonthAmount(
    val month: Int,
    val total: Long
)

data class MonthlyTypeAmount(
    val type: String,
    val month: Int,
    val total: Long
)
