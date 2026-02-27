package dev.ansh.withack.platform

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import dev.ansh.withack.BioShieldApplication
import dev.ansh.withack.MainActivity
import dev.ansh.withack.R

private const val VOLUNTEER_CHANNEL_ID = "volunteer_live"
private const val VOLUNTEER_NOTIFICATION_ID = 42

actual fun startVolunteerLiveService() {
    val context = BioShieldApplication.appContext
    val intent = Intent(context, VolunteerLiveService::class.java)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        context.startForegroundService(intent)
    } else {
        context.startService(intent)
    }
}

actual fun stopVolunteerLiveService() {
    val context = BioShieldApplication.appContext
    val intent = Intent(context, VolunteerLiveService::class.java)
    context.stopService(intent)
}

class VolunteerLiveService : Service() {
    override fun onCreate() {
        super.onCreate()
        createChannel()

        val appIntent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        val pending = PendingIntent.getActivity(
            this, 0, appIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, VOLUNTEER_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("BioShield – On duty")
            .setContentText("You are live as a volunteer. Tap to open the app.")
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(pending)
            .build()

        startForeground(VOLUNTEER_NOTIFICATION_ID, notification)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Nothing extra to do; service is kept alive by the foreground notification
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                VOLUNTEER_CHANNEL_ID,
                "Volunteer live status",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows when you are live to attend SOS as a volunteer"
            }
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }
}

