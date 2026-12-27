package com.example.academicdashboard

import android.content.Context
import android.content.Intent
import android.os.Binder
import android.view.View
import android.widget.RemoteViews
import android.widget.RemoteViewsService

class ClassWidgetService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory {
        return ClassWidgetFactory(applicationContext)
    }
}

private class ClassWidgetFactory(
    private val context: Context
) : RemoteViewsService.RemoteViewsFactory {

    private var rows: List<WidgetSlotRow> = emptyList()
    private val db = SlotDbHelper(context)

    override fun onCreate() {
        loadRows()
    }

    override fun onDataSetChanged() {
        val token = Binder.clearCallingIdentity()
        try {
            loadRows()
        } finally {
            Binder.restoreCallingIdentity(token)
        }
    }

    private fun loadRows() {
        rows = SlotSorter.buildWidgetRows(db.getAllSlots())
    }

    override fun onDestroy() {
        rows = emptyList()
    }

    override fun getCount(): Int = rows.size

    override fun getViewAt(position: Int): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.item_widget_slot)
        if (position < 0 || position >= rows.size) return views

        val row = rows[position]
        val slot = row.slot

        val titleText = if (slot.room.isNotBlank()) "${slot.title} (${slot.room})" else slot.title
        val timeText = "${Slot.formatMinutes(slot.startMin)} – ${Slot.formatMinutes(slot.endMin)}"

        views.setTextViewText(R.id.tvPillTitle, titleText)
        views.setTextViewText(R.id.tvPillTime, timeText)
        views.setInt(R.id.ivPillBg, "setColorFilter", slot.colorInt)

        views.setTextViewText(R.id.tvDayName, row.dayShort)
        views.setTextViewText(R.id.tvDayDate, row.dateNumber)
        views.setViewVisibility(
            R.id.llDayHeader,
            if (row.showDayHeader) View.VISIBLE else View.INVISIBLE
        )

        val topGapPx = if (row.isNewDayGroup) {
            (8 * context.resources.displayMetrics.density).toInt()
        } else {
            0
        }
        views.setViewPadding(R.id.llRowRoot, 0, topGapPx, 0, 0)

        return views
    }

    override fun getLoadingView(): RemoteViews? = null
    override fun getViewTypeCount(): Int = 1
    override fun getItemId(position: Int): Long =
        if (position in rows.indices) rows[position].slot.id else position.toLong()
    override fun hasStableIds(): Boolean = false
}