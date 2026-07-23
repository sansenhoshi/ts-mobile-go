package com.tsmobile.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.lifecycle.LifecycleService

/**
 * 前台服务：保持与 TeamSpeak 服务器的连接。
 *
 * 连接成功时启动，断开/被踢时停止。
 * 通过 startForeground() 显示持续通知，防止 Android 杀死进程。
 *
 * 使用 FOREGROUND_SERVICE_TYPE_DATA_SYNC 类型，适合网络数据同步场景。
 */
class ConnectionService : LifecycleService() {

    companion object {
        private const val TAG = "ConnectionService"
        private const val CHANNEL_ID = "connection_channel"
        private const val NOTIFICATION_ID = 1
        const val EXTRA_SERVER_NAME = "server_name"

        /**
         * 启动前台服务。
         * @param context 上下文
         * @param serverName 服务器地址（显示在通知中）
         */
        fun start(context: Context, serverName: String) {
            android.util.Log.i(TAG, "Starting connection service for $serverName")
            val intent = Intent(context, ConnectionService::class.java).apply {
                putExtra(EXTRA_SERVER_NAME, serverName)
            }
            context.startService(intent)
        }

        /**
         * 停止前台服务。
         */
        fun stop(context: Context) {
            android.util.Log.i(TAG, "Stopping connection service")
            context.stopService(Intent(context, ConnectionService::class.java))
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)

        val serverName = intent?.getStringExtra(EXTRA_SERVER_NAME) ?: ""
        val notification = buildNotification(serverName)

        // startForeground 前确保通知频道存在
        ensureChannel()

        // 启动前台服务
        // Android 14+ 需要指定 foregroundServiceType
        val serviceType = if (Build.VERSION.SDK_INT >= 34) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
        } else {
            0
        }
        ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, serviceType)

        android.util.Log.i(TAG, "Foreground service started")
        // The service exists only to keep the process alive while a TS connection is active.
        // If Android kills it, there is no reliable way to restore the TS session, so don't
        // ask the system to recreate it with a misleading "connected" notification.
        return Service.START_NOT_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        android.util.Log.i(TAG, "Connection service destroyed")
    }

    /**
     * 确保通知频道已创建。
     * Android 8.0+ 需要通知频道，重复创建是安全的（系统会忽略已存在的频道）。
     */
    private fun ensureChannel() {
        val nm = getSystemService(NotificationManager::class.java) ?: return
        if (nm.getNotificationChannel(CHANNEL_ID) != null) return

        val channel = NotificationChannel(
            CHANNEL_ID,
            "服务器连接",
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = "保持与 TeamSpeak 服务器的连接"
            setShowBadge(false)
        }
        nm.createNotificationChannel(channel)
    }

    /**
     * 构建通知。
     */
    private fun buildNotification(serverName: String): Notification {
        // 点击通知回到 MainActivity
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("已连接到 TeamSpeak")
            .setContentText(serverName)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)        // 不可滑动清除
            .setShowWhen(false)       // 不显示时间
            .setContentIntent(pendingIntent)
            .build()
    }
}
