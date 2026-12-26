package com.caiwuguan.worker

import android.app.ForegroundServiceStartNotAllowedException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.caiwuguan.data.prefs.UserPrefs
import com.caiwuguan.service.KeepAliveService
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.hilt.EntryPoint
import kotlinx.coroutines.flow.first

@EntryPoint
@InstallIn(SingletonComponent::class)
interface KeepAliveWorkerEntryPoint {
    fun userPrefs(): UserPrefs
}

/**
 * 定期检查 KeepAliveService 是否存活的心跳 Worker。
 * 用户关闭后台保活后不再尝试启动；Android 12+ 后台启动限制下静默退出，避免重试风暴。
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
            val entryPoint = EntryPointAccessors.fromApplication(
                applicationContext,
                KeepAliveWorkerEntryPoint::class.java
            )
            if (!entryPoint.userPrefs().keepAliveEnabled.first()) {
                return Result.success()
            }

            val intent = Intent(applicationContext, KeepAliveService::class.java)
            applicationContext.startForegroundService(intent)
            Result.success()
        } catch (e: Exception) {
            val blocked = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                e is ForegroundServiceStartNotAllowedException
            if (blocked || e is SecurityException) {
                Log.w(TAG, "Foreground service start is not allowed in background", e)
                Result.success()
            } else {
                Log.e(TAG, "Failed to restart service", e)
                if (runAttemptCount < 2) Result.retry() else Result.failure()
            }
        }
    }
}
