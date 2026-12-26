package com.caiwuguan.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.caiwuguan.ai.AiInsightGenerator
import com.caiwuguan.ai.InsightGenerationError
import com.caiwuguan.ai.MonthlyInsightsResult
import com.caiwuguan.ai.deepseek.ApiKeyManager
import com.caiwuguan.data.prefs.UserPrefs
import com.caiwuguan.domain.repository.AiInsightRepository
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.hilt.EntryPoint
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import java.util.Calendar

/**
 * Hilt EntryPoint 用于在 Worker 中获取依赖
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface InsightWorkerEntryPoint {
    fun aiInsightGenerator(): AiInsightGenerator
    fun aiInsightRepository(): AiInsightRepository
    fun userPrefs(): UserPrefs
    fun apiKeyManager(): ApiKeyManager
}

/**
 * 定期生成 AI 洞察的后台任务
 * 每周执行一次，仅在用户显式开启自动洞察且已配置 API Key 时发送分析请求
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

            val autoInsightEnabled = entryPoint.userPrefs().autoAiInsightEnabled.first()
            val hasApiKey = entryPoint.apiKeyManager().hasApiKey()
            if (!autoInsightEnabled || !hasApiKey) {
                return Result.success()
            }

            val aiInsightGenerator = entryPoint.aiInsightGenerator()
            val aiInsightRepository = entryPoint.aiInsightRepository()

            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH) + 1

            when (val result = aiInsightGenerator.generateMonthlyInsights(year, month)) {
                is MonthlyInsightsResult.Success -> {
                    if (result.insights.isNotEmpty()) {
                        aiInsightRepository.replaceMonthlyInsights(year, month, result.insights)
                    }
                    Result.success()
                }

                is MonthlyInsightsResult.Failure -> {
                    if (result.error == InsightGenerationError.AUTH) {
                        Result.failure()
                    } else if (runAttemptCount < 2) {
                        Result.retry()
                    } else {
                        Result.failure()
                    }
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (runAttemptCount < 2) {
                Result.retry()
            } else {
                Result.failure()
            }
        }
    }
}
