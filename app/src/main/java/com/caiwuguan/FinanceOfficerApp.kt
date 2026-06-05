package com.caiwuguan

import android.content.Intent
import android.os.Build
import android.util.Log
import android.app.Application
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.caiwuguan.ai.deepseek.ApiKeyManager
import com.caiwuguan.service.KeepAliveService
import com.caiwuguan.worker.InsightGenerationWorker
import com.caiwuguan.worker.KeepAliveWorker
import dagger.hilt.android.HiltAndroidApp
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltAndroidApp
class FinanceOfficerApp : Application() {

    companion object {
        private const val TAG = "FinanceOfficerApp"
    }

    @Inject
    lateinit var apiKeyManager: ApiKeyManager

    override fun onCreate() {
        super.onCreate()
        apiKeyManager.init(this)
        startKeepAliveService()
        setupWorkManager()
    }

    /**
     * 确保保活服务在应用启动时运行
     */
    private fun startKeepAliveService() {
        try {
            val intent = Intent(this, KeepAliveService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(intent)
            } else {
                startService(intent)
            }
            Log.d(TAG, "KeepAliveService start requested")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start KeepAliveService", e)
        }
    }

    private fun setupWorkManager() {
        // AI 洞察生成 - 每周一次
        val insightConstraints = Constraints.Builder()
            .setRequiresBatteryNotLow(true)
            .build()

        val insightWorkRequest = PeriodicWorkRequestBuilder<InsightGenerationWorker>(
            7, TimeUnit.DAYS
        ).setConstraints(insightConstraints).build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "weekly_insight_generation",
            ExistingPeriodicWorkPolicy.KEEP,
            insightWorkRequest
        )

        // 保活心跳检查 - 每 30 分钟
        val keepAliveWorkRequest = PeriodicWorkRequestBuilder<KeepAliveWorker>(
            30, TimeUnit.MINUTES
        ).build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "keep_alive_heartbeat",
            ExistingPeriodicWorkPolicy.KEEP,
            keepAliveWorkRequest
        )
    }
}
