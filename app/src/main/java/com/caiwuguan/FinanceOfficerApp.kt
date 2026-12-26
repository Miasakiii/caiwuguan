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
import com.caiwuguan.data.prefs.UserPrefs
import com.caiwuguan.service.KeepAliveService
import com.caiwuguan.worker.InsightGenerationWorker
import com.caiwuguan.worker.KeepAliveWorker
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltAndroidApp
class FinanceOfficerApp : Application() {

    companion object {
        private const val TAG = "FinanceOfficerApp"
    }

    @Inject
    lateinit var userPrefs: UserPrefs

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch {
            if (userPrefs.keepAliveEnabled.first()) {
                startKeepAliveService()
            }
        }
        setupWorkManager()
    }

    /**
     * 确保保活服务在应用启动时运行
     */
    private fun startKeepAliveService() {
        try {
            val intent = Intent(this, KeepAliveService::class.java)
            startForegroundService(intent)
            Log.d(TAG, "KeepAliveService start requested")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start KeepAliveService", e)
        }
    }

    private fun setupWorkManager() {
        // AI 洞察生成 - 每周一次（仅在有网络且电量充足时执行，Worker 内部会校验开关与 API Key）
        val insightConstraints = Constraints.Builder()
            .setRequiresBatteryNotLow(true)
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val insightWorkRequest = PeriodicWorkRequestBuilder<InsightGenerationWorker>(
            7, TimeUnit.DAYS
        ).setConstraints(insightConstraints).build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "weekly_insight_generation",
            ExistingPeriodicWorkPolicy.UPDATE,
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
