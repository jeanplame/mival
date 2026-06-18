package com.example.mival.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.mival.R

/**
 * Gestionnaire de notifications système Android
 * Support pour heads-up notifications, son, vibration avec canaux de notifications
 */
class AppNotificationManager(private val context: Context) {

    companion object {
        const val CHANNEL_ADMIN = "admin_notifications"
        const val CHANNEL_USER = "user_notifications"
        const val CHANNEL_MESSAGES = "message_notifications"
        const val NOTIFICATION_ID_MESSAGES = 1001
        const val NOTIFICATION_ID_ACTIVITIES = 1002
        const val NOTIFICATION_ID_EVENTS = 1003
        const val NOTIFICATION_ID_ANNOUNCEMENTS = 1004
    }

    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    /**
     * Initialiser les canaux de notifications (requis pour API 26+)
     */
    fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val audioAttributes = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .build()

            val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

            // Canal pour les notifications d'administrateur
            val adminChannel = NotificationChannel(
                CHANNEL_ADMIN,
                context.getString(R.string.notification_channel_admin),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications administrateur importantes"
                enableVibration(true)
                enableLights(true)
                setShowBadge(true)
                setSound(soundUri, audioAttributes)
            }

            // Canal pour les notifications utilisateur
            val userChannel = NotificationChannel(
                CHANNEL_USER,
                context.getString(R.string.notification_channel_user),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications utilisateur"
                enableVibration(true)
                enableLights(true)
                setShowBadge(true)
                setSound(soundUri, audioAttributes)
            }

            // Canal pour les messages
            val messagesChannel = NotificationChannel(
                CHANNEL_MESSAGES,
                context.getString(R.string.notification_channel_messages),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications de messages"
                enableVibration(true)
                enableLights(true)
                setShowBadge(true)
                setSound(soundUri, audioAttributes)
            }

            notificationManager.createNotificationChannel(adminChannel)
            notificationManager.createNotificationChannel(userChannel)
            notificationManager.createNotificationChannel(messagesChannel)
        }
    }

    /**
     * Afficher une notification de message (style WhatsApp)
     */
    fun showMessageNotification(
        title: String,
        message: String,
        sender: String? = null,
        largeIcon: android.graphics.Bitmap? = null
    ) {
        val notification = NotificationCompat.Builder(context, CHANNEL_MESSAGES)
            .setSmallIcon(R.drawable.ic_notification_default)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setVibrate(longArrayOf(0, 500, 250, 500))
            .also { builder ->
                largeIcon?.let { builder.setLargeIcon(it) }
            }
            .build()

        notificationManager.notify(
            NOTIFICATION_ID_MESSAGES,
            notification
        )
    }

    /**
     * Afficher une notification d'événement
     */
    fun showEventNotification(
        title: String,
        message: String,
        eventId: String? = null,
        isAdmin: Boolean = false
    ) {
        val channelId = if (isAdmin) CHANNEL_ADMIN else CHANNEL_USER
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification_default)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_EVENT)
            .setVibrate(longArrayOf(0, 500, 250, 500))
            .build()

        notificationManager.notify(
            NOTIFICATION_ID_EVENTS,
            notification
        )
    }

    /**
     * Afficher une notification d'annonce (admin)
     */
    fun showAnnouncementNotification(
        title: String,
        message: String,
        announcementId: String? = null
    ) {
        val notification = NotificationCompat.Builder(context, CHANNEL_ADMIN)
            .setSmallIcon(R.drawable.ic_notification_default)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVibrate(longArrayOf(0, 500, 250, 500, 250, 500))
            .build()

        notificationManager.notify(
            NOTIFICATION_ID_ANNOUNCEMENTS,
            notification
        )
    }

    /**
     * Afficher une notification d'activité
     */
    fun showActivityNotification(
        title: String,
        message: String,
        activityId: String? = null,
        isAdmin: Boolean = false
    ) {
        val channelId = if (isAdmin) CHANNEL_ADMIN else CHANNEL_USER
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification_default)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_SOCIAL)
            .setVibrate(longArrayOf(0, 500, 250, 500))
            .build()

        notificationManager.notify(
            NOTIFICATION_ID_ACTIVITIES,
            notification
        )
    }

    /**
     * Notification personnalisée
     */
    fun showCustomNotification(
        notificationId: Int,
        channelId: String,
        title: String,
        message: String,
        priority: Int = NotificationCompat.PRIORITY_HIGH,
        vibrate: Boolean = true
    ) {
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification_default)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(priority)
            .setAutoCancel(true)

        if (vibrate) {
            builder.setVibrate(longArrayOf(0, 500, 250, 500))
        }

        notificationManager.notify(notificationId, builder.build())
    }

    /**
     * Annuler une notification
     */
    fun cancelNotification(notificationId: Int) {
        notificationManager.cancel(notificationId)
    }

    /**
     * Annuler toutes les notifications
     */
    fun cancelAllNotifications() {
        notificationManager.cancelAll()
    }
}
