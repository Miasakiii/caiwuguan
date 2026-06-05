package com.caiwuguan.worker

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.caiwuguan.service.KeepAliveService

/**
 * 定期检查 KeepAliveService 是否存活的心跳 Worker
 * 每 30 分钟执行一次，服务不存活则尝试重启
 */
class KeepAliveWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    companion object {
        private const val TAG = "KeepAliveWorker"
    }

    override suspend fun doWork(): Result {
        return try {
            if (!isServiceRunning(KeepAliveService::class.java.name)) {
                Log.w(TAG, "KeepAliveService not running, attempting restart")
                val intent = Intent(applicationContext, KeepAliveService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    applicationContext.startForegroundService(intent)
                } else {
                    applicationContext.startService(intent)
                }
            } else {
                Log.d(TAG, "KeepAliveService is running")
            }
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to check/restart service", e)
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }

    private fun isServiceRunning(serviceClassName: String): Boolean {
        val activityManager = applicationContext.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        @Suppress("DEPRECATION")
        val runningServices = activityManager.getRunningServices(100)
        return runningServices.any {
            it.service.className == serviceClassName
        }
    }
}
