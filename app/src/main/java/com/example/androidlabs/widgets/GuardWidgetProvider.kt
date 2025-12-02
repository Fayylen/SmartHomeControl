package com.example.androidlabs.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.androidlabs.R
import com.example.androidlabs.widgets.WidgetDialogActivity


class GuardWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        for (id in ids) {
            val views = RemoteViews(context.packageName, R.layout.widget_guard)

            val intent = Intent(context, WidgetDialogActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

            views.setOnClickPendingIntent(R.id.imgGuardIcon, pendingIntent)
            manager.updateAppWidget(id, views)
        }
    }

    companion object {
        fun updateLockState(context: Context, isOn: Boolean) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, GuardWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)

            for (id in ids) {
                val views = RemoteViews(context.packageName, R.layout.widget_guard)
                val iconRes = if (isOn) R.drawable.ic_guard else R.drawable.ic_lock_open
                views.setImageViewResource(R.id.imgGuardIcon, iconRes)
                manager.updateAppWidget(id, views)
            }
        }
    }
}
