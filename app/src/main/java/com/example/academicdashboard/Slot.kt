package com.example.academicdashboard

import android.graphics.Color
import java.util.Locale

data class Slot(
    val id: Long = 0L,
    val title: String,
    val dayOfWeek: Int, // 1 = Mon ... 7 = Sun
    val startMin: Int,  // 0..1439 (e.g., 8:30 AM = 510)
    val endMin: Int,    // strictly > startMin
    val colorInt: Int,
    val room: String = "",
    val fullName: String = "",
    val courseCode: String = "",
    val instructor: String = ""
) {
    companion object {
        val DAY_NAMES = listOf("Mon", "Tue", "Wed", "Thu", "Fri")

        val PRESET_COLORS: List<Int> = listOf(
            Color.parseColor("#C8466E"), // Rose
            Color.parseColor("#348450"), // Green
            Color.parseColor("#C77710"), // Amber
            Color.parseColor("#4E5BB5"), // Indigo
            Color.parseColor("#8E44B8"), // Violet
            Color.parseColor("#0B7E80"), // Teal
            Color.parseColor("#C95238"), // Coral
            Color.parseColor("#7D7063")  // Taupe (Break)
        )

        fun dayLabel(dayOfWeek: Int): String {
            return DAY_NAMES.getOrElse(dayOfWeek - 1) { "Mon" }
        }

        fun formatMinutes(totalMin: Int): String {
            val hour24 = (totalMin / 60).coerceIn(0, 23)
            val minute = (totalMin % 60).coerceIn(0, 59)
            val amPm = if (hour24 < 12) "AM" else "PM"
            val hour12 = when {
                hour24 == 0 -> 12
                hour24 > 12 -> hour24 - 12
                else -> hour24
            }
            return String.format(Locale.US, "%d:%02d %s", hour12, minute, amPm)
        }
    }
}