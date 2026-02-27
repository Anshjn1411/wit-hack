package dev.ansh.withack

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class BioShieldMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(message: RemoteMessage) {
        val data = message.data
        val type = data["type"]

        // Only customize heavily for SOS-type alerts; other notifications can stay simple
        if (type == "sos") {
            showSosNotification(message)
        } else {
            // Fallback: basic notification if needed
            message.notification?.let { notif ->
                val title = notif.title ?: "BioShield"
                val body = notif.body ?: ""
                val channelId = "sos_alerts"
                createChannel(channelId)
                val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
                val notification = NotificationCompat.Builder(this, channelId)
                    .setSmallIcon(android.R.drawable.ic_dialog_alert)
                    .setContentTitle(title)
                    .setContentText(body)
                    .setAutoCancel(true)
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .build()
                nm.notify(System.currentTimeMillis().toInt(), notification)
            }
        }
    }

    private fun showSosNotification(message: RemoteMessage) {
        val notif = message.notification
        val title = notif?.title ?: "🚨 BioShield SOS"
        val body = notif?.body ?: "Someone triggered an emergency SOS. Tap to view details."
        val data = message.data
        val mapsUrl = data["mapsUrl"] ?: "https://www.google.com/maps"

        // Intent to open Maps directly
        val mapsIntent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse(mapsUrl)).apply {
            setPackage("com.google.android.apps.maps")
        }
        val mapsPending = PendingIntent.getActivity(
            this, 0, mapsIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Intent to open the main app (dashboard) for richer UI/dialog
        val appIntent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        val appPending = PendingIntent.getActivity(
            this, 1, appIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val channelId = "sos_alerts"
        createChannel(channelId)

        val vibrationPattern = longArrayOf(
            0, 600, 300, 600, 300, 800, 300, 800 // aggressive vibration pattern
        )

        // Use custom raw sound for SOS (very loud / distinct)
        val alarmUri = Uri.parse("android.resource://$packageName/${R.raw.sos_alert}")

        val builder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(body)
                    .setSummaryText("BioShield emergency alert")
            )
            .setContentIntent(appPending)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVibrate(vibrationPattern)
            .setSound(alarmUri)
            // Primary action: open app dialog
            .addAction(
                android.R.drawable.ic_dialog_info,
                "Open BioShield",
                appPending
            )
            // Secondary action: open map directly
            .addAction(
                android.R.drawable.ic_menu_mylocation,
                "View location",
                mapsPending
            )

        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(System.currentTimeMillis().toInt(), builder.build())
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // Token is sent to backend when user adds themselves as a member or on login
    }

    private fun createChannel(channelId: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val alarmUri = Uri.parse("android.resource://$packageName/${R.raw.sos_alert}")
            val audioAttrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val channel = NotificationChannel(
                channelId,
                "SOS Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Emergency SOS notifications"
                enableVibration(true)
                vibrationPattern = longArrayOf(
                    0, 600, 300, 600, 300, 800, 300, 800
                )
                enableLights(true)
                setSound(alarmUri, audioAttrs)
            }
            (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(channel)
        }
    }
}

