package com.caiwuguan.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.caiwuguan.FinanceOfficerApp
import com.caiwuguan.ai.AiInsightGenerator
import com.caiwuguan.domain.repository.AiInsightRepository
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.hilt.EntryPoint
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Calendar
import javax.inject.Inject

/**
 * Hilt EntryPoint 用于在 Worker 中获取依赖
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface InsightWorkerEntryPoint {
    fun aiInsightGenerator(): AiInsightGenerator
    fun aiInsightRepository(): AiInsightRepository
}

/**
 * 定期生成 AI 洞察的后台任务
 * 每周执行一次，分析当前月份的财务数据
 */
class InsightGenerationWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val entryPoint = EntryPointAccessors.fromApplication(
                applicationContext,
                InsightWorkerEntryPoint::class.java
            )
            val aiInsightGenerator = entryPoint.aiInsightGenerator()
            val aiInsightRepository = entryPoint.aiInsightRepository()

            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH) + 1

            val insights = aiInsightGenerator.generateMonthlyInsights(year, month)

            if (insights.isNotEmpty()) {
                aiInsightRepository.insertAll(insights)
            }

            Result.success()
        } catch (e: Exception) {
            if (runAttemptCount < 3) {
                Result.retry()
            } else {
                Result.failure()
            }
        }
    }
}
