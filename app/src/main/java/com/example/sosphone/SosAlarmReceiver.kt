package com.example.sosphone

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat

/**
 * Recibe la alarma programada por SOSPhone y muestra una notificación sonora.
 * Se utiliza un canal de importancia alta en Android 8 o superior.
 */
class SosAlarmReceiver : BroadcastReceiver() {
    companion object {
        const val EXTRA_MESSAGE = "sosphone_alarm_message"
        private const val CHANNEL_ID = "sosphone_alarm_channel"
        private const val NOTIFICATION_ID = 2002
    }

    override fun onReceive(context: Context, intent: Intent) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Alarmas SOSPhone",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Avisos de alarmas programadas desde SOSPhone"
                setSound(sound, audioAttributes)
                enableVibration(true)
            }
            manager.createNotificationChannel(channel)
        }

        val message = intent.getStringExtra(EXTRA_MESSAGE) ?: "Alarma SOSPhone"
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("SOSPhone")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setSound(sound)
            .build()

        // Si el usuario denegó el permiso de notificaciones, Android no mostrará el aviso.
        if (Build.VERSION.SDK_INT < 33 ||
            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) ==
            android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            manager.notify(NOTIFICATION_ID, notification)
        }
    }
}
