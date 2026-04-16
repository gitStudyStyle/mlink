package kr.co.meta_m.metahub_mlink.core.notifications

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import androidx.core.app.NotificationCompat

object RecorderNotification {
    const val CHANNEL_ID = "mlink_recording"
    const val CHANNEL_NAME = "Recording"
    const val NOTIFICATION_ID = 1001

    fun ensureChannel(context: Context) {
        val notificationManager = context.getSystemService(NotificationManager::class.java)
        val existingChannel = notificationManager.getNotificationChannel(CHANNEL_ID)
        if (existingChannel == null) {
            val channel =
                NotificationChannel(CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_LOW).apply {
                    setSound(null, null)
                    enableVibration(false)
                    setShowBadge(false)
                    description = "녹음 진행 알림"
                }
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun buildRecording(
        context: Context,
        contentTitle: String,
        contentText: String,
        startTimeMillis: Long,
        contentIntent: PendingIntent,
        stopActionTitle: String,
        stopActionIntent: PendingIntent,
        deleteActionTitle: String,
        deleteActionIntent: PendingIntent
    ): Notification {
        ensureChannel(context)
        return NotificationCompat
            .Builder(context, CHANNEL_ID)
            .setContentTitle(contentTitle)
            .setContentText(contentText)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setShowWhen(true)
            .setWhen(startTimeMillis)
            .setUsesChronometer(true)
            .setContentIntent(contentIntent)
            .addAction(
                android.R.drawable.ic_media_pause,
                stopActionTitle,
                stopActionIntent
            )
            .addAction(
                android.R.drawable.ic_menu_delete,
                deleteActionTitle,
                deleteActionIntent
            ).build()
    }
}