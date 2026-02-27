package dev.ansh.withack.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import dev.ansh.withack.MainActivity
import dev.ansh.withack.R

class SosWidgetWideProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)
        updateAll(context, appWidgetManager, appWidgetIds)
    }

    companion object {
        fun updateAll(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray? = null) {
            val ids = appWidgetIds ?: manager.getAppWidgetIds(
                ComponentName(context, SosWidgetWideProvider::class.java)
            )
            ids.forEach { id ->
                val views = RemoteViews(context.packageName, R.layout.widget_sos_wide)
                val intent = Intent(context, MainActivity::class.java).apply {
                    action = MainActivity.ACTION_SOS_FROM_WIDGET
                }
                val pending = PendingIntent.getActivity(
                    context,
                    1,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_sos_wide_button, pending)
                manager.updateAppWidget(id, views)
            }
        }
    }
}

