package dev.ansh.withack.platform

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import dev.ansh.withack.BioShieldApplication
import dev.ansh.withack.BioShieldConfig
import dev.ansh.withack.data.BioShieldApi
import dev.ansh.withack.data.createHttpClient
import dev.ansh.withack.data.createSessionStore
import dev.ansh.withack.util.AppLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val CHANNEL_ID = "health_alerts"
private const val NOTIFICATION_ID = 1001
private const val ACTION_IM_OK = "dev.ansh.withack.ACTION_IM_OK"

private val healthScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

actual fun triggerHealthAlertFlow(heartRate: Int, systolic: Int?, diastolic: Int?) {
    val context = BioShieldApplication.appContext
    val prefs = context.getSharedPreferences("health_alert_prefs", Context.MODE_PRIVATE)

    // Mark alert as active
    prefs.edit().putBoolean("active", true).apply()

    showAreYouOkNotification(context)

    // After 10 seconds, if user has not acknowledged, trigger SOS
    healthScope.launch {
        delay(10_000)
        val stillActive = prefs.getBoolean("active", false)
        if (!stillActive) {
            AppLogger.i("HealthAlert", "User acknowledged health alert in time; no SOS.")
            return@launch
        }

        AppLogger.i("HealthAlert", "No acknowledgement, triggering SOS from health alert.")
        prefs.edit().putBoolean("active", false).apply()

        try {
            val store = createSessionStore()
            val token = store.getToken()
            if (token == null) {
                AppLogger.w("HealthAlert", "No auth token; cannot trigger SOS.")
                cancelNotification(context)
                return@launch
            }

            val loc = createLocationHelper().getCurrentLocation()
            if (loc == null) {
                AppLogger.w("HealthAlert", "No location; cannot trigger SOS.")
                cancelNotification(context)
                return@launch
            }

            val api = BioShieldApi(BioShieldConfig.baseUrl, createHttpClient())
            val result = api.triggerSos(token, loc.lat, loc.lng)
            result.onSuccess {
                AppLogger.i("HealthAlert", "Health-based SOS triggered successfully.")
            }.onFailure { t ->
                AppLogger.e("HealthAlert", "Health-based SOS failed: ${t.message}", t)
            }
        } catch (t: Throwable) {
            AppLogger.e("HealthAlert", "Exception during health-based SOS: ${t.message}", t)
        } finally {
            cancelNotification(context)
        }
    }
}

private fun showAreYouOkNotification(context: Context) {
    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Health alerts",
            NotificationManager.IMPORTANCE_HIGH
        ).apply { description = "Health-based safety checks" }
        nm.createNotificationChannel(channel)
    }

    val imOkIntent = Intent(context, HealthAlertReceiver::class.java).apply {
        action = ACTION_IM_OK
    }
    val imOkPending = PendingIntent.getBroadcast(
        context,
        0,
        imOkIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val notification = NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle("Health alert")
        .setContentText("Your heart reading looks abnormal. Are you OK?")
        .setPriority(NotificationCompat.PRIORITY_MAX)
        .setAutoCancel(true)
        .addAction(0, "I'm OK", imOkPending)
        .build()

    nm.notify(NOTIFICATION_ID, notification)
}

private fun cancelNotification(context: Context) {
    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    nm.cancel(NOTIFICATION_ID)
}

class HealthAlertReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != ACTION_IM_OK) return

        val prefs = context.getSharedPreferences("health_alert_prefs", Context.MODE_PRIVATE)
        prefs.edit().putBoolean("active", false).apply()
        cancelNotification(context)
        AppLogger.i("HealthAlert", "User tapped 'I'm OK' from notification.")
    }
}

