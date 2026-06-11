package com.caiwuguan.worker

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.caiwuguan.service.KeepAliveService

/**
 * 定期检查 KeepAliveService 是否存活的心跳 Worker
 * 每 30 分钟执行一次，尝试重启服务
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
            Log.d(TAG, "Attempting to ensure KeepAliveService is running")
            val intent = Intent(applicationContext, KeepAliveService::class.java)
            applicationContext.startForegroundService(intent)
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to restart service", e)
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }
}
