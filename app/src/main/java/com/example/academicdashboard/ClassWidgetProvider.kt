package com.example.academicdashboard

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.RemoteViews

class ClassWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (widgetId in appWidgetIds) {
            val serviceIntent = Intent(context, ClassWidgetService::class.java).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                data = Uri.parse(toUri(Intent.URI_INTENT_SCHEME))
            }

            val views = RemoteViews(context.packageName, R.layout.widget_class).apply {
                setRemoteAdapter(R.id.lvWidgetSlots, serviceIntent)
                setEmptyView(R.id.lvWidgetSlots, R.id.tvWidgetEmpty)
            }

            appWidgetManager.updateAppWidget(widgetId, views)
        }
        // Forces RemoteViewsFactory.onDataSetChanged() so ended classes roll to next week
        appWidgetManager.notifyAppWidgetViewDataChanged(appWidgetIds, R.id.lvWidgetSlots)
    }

    companion object {
        fun refreshAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, ClassWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isNotEmpty()) {
                manager.notifyAppWidgetViewDataChanged(ids, R.id.lvWidgetSlots)
            }
        }
    }
}