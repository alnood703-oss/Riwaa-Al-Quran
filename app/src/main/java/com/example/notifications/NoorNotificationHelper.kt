package com.example.notifications

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

object NoorNotificationHelper {

    const val CHANNEL_DHIKR = "noor_dhikr_headsup_v2"
    const val CHANNEL_PRAYER = "noor_prayer_alarm_v2"
    const val CHANNEL_ADMIN = "noor_admin_channel"
    const val EXTRA_DHIKR_PHRASE = "extra_dhikr_phrase"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val dhikrSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val dhikrAudio = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val dhikrChannel = NotificationChannel(
                CHANNEL_DHIKR,
                context.getString(R.string.channel_dhikr_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.channel_dhikr_desc)
                enableVibration(true)
                vibrationPattern = longArrayOf(0L, 250L, 120L, 250L)
                setSound(dhikrSound, dhikrAudio)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }

            val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val alarmAudio = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val prayerChannel = NotificationChannel(
                CHANNEL_PRAYER,
                context.getString(R.string.channel_prayer_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.channel_prayer_desc)
                enableVibration(true)
                vibrationPattern = longArrayOf(0L, 550L, 250L, 550L, 250L, 700L)
                setSound(alarmSound, alarmAudio)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }

            val adminChannel = NotificationChannel(
                CHANNEL_ADMIN,
                context.getString(R.string.channel_admin_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.channel_admin_desc)
            }

            manager.createNotificationChannels(listOf(dhikrChannel, prayerChannel, adminChannel))
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showNotification(
        context: Context,
        channelId: String,
        notificationId: Int,
        title: String,
        body: String
    ) {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return

        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (channelId == CHANNEL_DHIKR) {
                putExtra(EXTRA_DHIKR_PHRASE, body)
            }
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(contentPendingIntent)

        when (channelId) {
            CHANNEL_DHIKR -> {
                val markReadIntent = Intent(context, NoorReminderReceiver::class.java).apply {
                    action = NoorReminderReceiver.ACTION_MARK_DHIKR_READ
                    putExtra(NoorReminderReceiver.EXTRA_NOTIFICATION_ID, notificationId)
                }
                val markReadPendingIntent = PendingIntent.getBroadcast(
                    context,
                    notificationId + 5000,
                    markReadIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                builder
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setCategory(NotificationCompat.CATEGORY_REMINDER)
                    .setDefaults(NotificationCompat.DEFAULT_ALL)
                    .setOngoing(true)
                    .setAutoCancel(false)
                    .addAction(0, "لقد قرأته", markReadPendingIntent)
            }

            CHANNEL_PRAYER -> {
                val dismissPrayerIntent = Intent(context, NoorReminderReceiver::class.java).apply {
                    action = NoorReminderReceiver.ACTION_DISMISS_PRAYER_ALARM
                    putExtra(NoorReminderReceiver.EXTRA_NOTIFICATION_ID, notificationId)
                }
                val dismissPrayerPendingIntent = PendingIntent.getBroadcast(
                    context,
                    notificationId + 6000,
                    dismissPrayerIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                builder
                    .setPriority(NotificationCompat.PRIORITY_MAX)
                    .setCategory(NotificationCompat.CATEGORY_ALARM)
                    .setSound(alarmSound)
                    .setVibrate(longArrayOf(0L, 550L, 250L, 550L, 250L, 700L))
                    .setOngoing(true)
                    .setAutoCancel(false)
                    .addAction(0, "سأصلي بإذن الله", dismissPrayerPendingIntent)
            }

            else -> {
                builder
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    .setAutoCancel(true)
            }
        }

        NotificationManagerCompat.from(context).notify(notificationId, builder.build())
    }

    fun cancelNotification(context: Context, notificationId: Int) {
        NotificationManagerCompat.from(context).cancel(notificationId)
    }
}
