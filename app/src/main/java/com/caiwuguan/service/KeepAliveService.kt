package com.caiwuguan.service

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import androidx.core.app.ServiceCompat
import com.caiwuguan.data.db.dao.BillDao
import com.caiwuguan.ui.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@AndroidEntryPoint
class KeepAliveService : Service() {

    companion object {
        private const val TAG = "KeepAliveService"
        private const val ONGOING_NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "keep_alive_channel"
        private const val NOTIFICATION_REFRESH_INTERVAL = 15 * 60 * 1000L // 15 分钟
        private const val RESTART_DELAY = 3000L // 3 秒后重启
    }

    @Inject lateinit var billDao: BillDao

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val handler = Handler(Looper.getMainLooper())
    private val refreshRunnable = object : Runnable {
        override fun run() {
            updateNotificationWithTodayExpense()
            handler.postDelayed(this, NOTIFICATION_REFRESH_INTERVAL)
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        Log.d(TAG, "KeepAliveService created")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification = createForegroundNotification()
        ServiceCompat.startForeground(
            this,
            ONGOING_NOTIFICATION_ID,
            notification,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            } else {
                0
            }
        )
        Log.d(TAG, "KeepAliveService started")
        updateNotificationWithTodayExpense()
        // 启动定时刷新
        handler.removeCallbacks(refreshRunnable)
        handler.postDelayed(refreshRunnable, NOTIFICATION_REFRESH_INTERVAL)
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        Log.d(TAG, "Task removed, scheduling restart")
        scheduleRestart()
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(refreshRunnable)
        serviceScope.cancel()
        Log.d(TAG, "KeepAliveService destroyed")
        // 被系统杀死时尝试重启
        scheduleRestart()
    }

    /**
     * 通过 AlarmManager 延迟重启服务
     */
    private fun scheduleRestart() {
        try {
            val restartIntent = Intent(applicationContext, KeepAliveService::class.java)
            val pendingIntent = PendingIntent.getService(
                applicationContext,
                1,
                restartIntent,
                PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
            )
            val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val triggerTime = SystemClock.elapsedRealtime() + RESTART_DELAY
            alarmManager.set(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerTime, pendingIntent)
            Log.d(TAG, "Restart scheduled in ${RESTART_DELAY}ms")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to schedule restart", e)
        }
    }

    private fun createForegroundNotification(): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = Notification.Builder(this, CHANNEL_ID)
            .setContentTitle("财务官")
            .setContentText("正在自动监听支付通知")
            .setSmallIcon(android.R.drawable.ic_menu_send)
            .setContentIntent(pendingIntent)
            .setOngoing(true)

        return builder.build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "后台保活服务",
                NotificationManager.IMPORTANCE_MIN
            ).apply {
                description = "财务官后台保活通知"
            }
            val manager = getSystemService(android.app.NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    private fun updateNotificationWithTodayExpense() {
        serviceScope.launch {
            try {
                val calendar = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val dayStart = calendar.timeInMillis
                val dayEnd = dayStart + 24 * 60 * 60 * 1000L

                val totalExpense = billDao.getTotalExpense(dayStart, dayEnd).first() ?: 0L
                val totalIncome = billDao.getTotalIncome(dayStart, dayEnd).first() ?: 0L

                val expenseText = "%.2f".format(totalExpense / 100.0)
                val incomeText = "%.2f".format(totalIncome / 100.0)

                val pendingIntent = PendingIntent.getActivity(
                    this@KeepAliveService,
                    0,
                    Intent(this@KeepAliveService, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val notification = Notification.Builder(this@KeepAliveService, CHANNEL_ID)
                    .setContentTitle("今日：支出 ¥$expenseText | 收入 ¥$incomeText")
                    .setContentText("正在自动监听支付通知")
                    .setSmallIcon(android.R.drawable.ic_menu_send)
                    .setContentIntent(pendingIntent)
                    .setOngoing(true)
                    .build()

                val manager = getSystemService(NotificationManager::class.java)
                manager?.notify(ONGOING_NOTIFICATION_ID, notification)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to update notification", e)
            }
        }
    }
}
