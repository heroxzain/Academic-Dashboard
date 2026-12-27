package com.example.academicdashboard

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class WidgetSlotRow(
    val slot: Slot,
    val dayShort: String,
    val dateNumber: String,
    val showDayHeader: Boolean,
    val isNewDayGroup: Boolean
)

object SlotSorter {

    fun buildWidgetRows(
        slots: List<Slot>,
        now: Calendar = Calendar.getInstance()
    ): List<WidgetSlotRow> {
        if (slots.isEmpty()) return emptyList()

        // Convert Calendar.DAY_OF_WEEK (Sun=1..Sat=7) to Mon=1..Sun=7
        val calDay = now.get(Calendar.DAY_OF_WEEK)
        val currentDay = if (calDay == Calendar.SUNDAY) 7 else calDay - 1
        val currentMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        val dayFormat = SimpleDateFormat("EEE", Locale.US)

        data class Ranked(val offset: Int, val slot: Slot)

        val ranked = slots.map { slot ->
            var offset = (slot.dayOfWeek - currentDay + 7) % 7
            if (offset == 0 && slot.endMin <= currentMinutes) {
                offset = 7 // Class already ended today -> wrap to next week
            }
            Ranked(offset, slot)
        }.sortedWith(compareBy<Ranked>({ it.offset }, { it.slot.startMin }))

        var prevOffset: Int? = null
        return ranked.mapIndexed { index, item ->
            val targetDate = (now.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, item.offset)
            }
            val showHeader = item.offset != prevOffset
            val isNewGroup = showHeader && index > 0
            prevOffset = item.offset

            WidgetSlotRow(
                slot = item.slot,
                dayShort = dayFormat.format(targetDate.time),
                dateNumber = targetDate.get(Calendar.DAY_OF_MONTH).toString(),
                showDayHeader = showHeader,
                isNewDayGroup = isNewGroup
            )
        }
    }
}