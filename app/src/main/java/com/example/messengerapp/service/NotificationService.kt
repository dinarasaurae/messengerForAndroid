package com.example.messengerapp.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.messengerapp.R

object NotificationService {

    private const val CHANNEL_ID = "sync_channel"
    private const val TAG = "NotificationService"
    private var notificationCounter = 1001

    fun showTestNotification(context: Context) {
        Log.d(TAG, "Showing test notification...")
        createNotificationChannel(context)

        val currentNotificationId = notificationCounter++
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Новые данные получены")
            .setContentText("Синхронизировано ${(1..10).random()} новых сообщений")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .build()

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(currentNotificationId, notification)

        Log.d(TAG, "Test notification #$currentNotificationId shown successfully")
    }

    fun showSyncNotification(context: Context, messageCount: Int, syncDescription: String) {
        Log.d(TAG, "Showing sync notification for $messageCount messages from $syncDescription")
        createNotificationChannel(context)

        val currentNotificationId = notificationCounter++
        val contentText = when {
            messageCount == 0 -> "Новых сообщений нет"
            messageCount == 1 -> "Синхронизировано 1 новое сообщение"
            messageCount in 2..4 -> "Синхронизировано $messageCount новых сообщения"
            else -> "Синхронизировано $messageCount новых сообщений"
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("$syncDescription завершена")
            .setContentText(contentText)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .build()

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(currentNotificationId, notification)

        Log.d(TAG, "Sync notification #$currentNotificationId shown: $contentText")
    }

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Синхронизация сообщений",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Уведомления о синхронизации сообщений в фоне"
                enableVibration(true)
            }

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}