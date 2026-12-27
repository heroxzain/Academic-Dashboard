package com.example.academicdashboard

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class SlotDbHelper(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    companion object {
        private const val DB_NAME = "academic_dashboard.db"
        private const val DB_VERSION = 1

        const val TABLE_SLOTS = "slots"
        const val COL_ID = "_id"
        const val COL_TITLE = "title"
        const val COL_DAY = "day_of_week"
        const val COL_START = "start_min"
        const val COL_END = "end_min"
        const val COL_COLOR = "color_int"
        const val COL_ROOM = "room"
        const val COL_FULL_NAME = "full_name"
        const val COL_CODE = "course_code"
        const val COL_INSTRUCTOR = "instructor"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_SLOTS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TITLE TEXT NOT NULL,
                $COL_DAY INTEGER NOT NULL,
                $COL_START INTEGER NOT NULL,
                $COL_END INTEGER NOT NULL,
                $COL_COLOR INTEGER NOT NULL,
                $COL_ROOM TEXT,
                $COL_FULL_NAME TEXT,
                $COL_CODE TEXT,
                $COL_INSTRUCTOR TEXT
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SLOTS")
        onCreate(db)
    }

    fun insertSlot(slot: Slot): Long {
        return writableDatabase.insert(TABLE_SLOTS, null, slot.toContentValues())
    }

    fun updateSlot(slot: Slot): Int {
        return writableDatabase.update(
            TABLE_SLOTS,
            slot.toContentValues(),
            "$COL_ID = ?",
            arrayOf(slot.id.toString())
        )
    }

    fun deleteSlot(id: Long): Int {
        return writableDatabase.delete(
            TABLE_SLOTS,
            "$COL_ID = ?",
            arrayOf(id.toString())
        )
    }

    fun getAllSlots(): List<Slot> {
        val list = mutableListOf<Slot>()
        readableDatabase.rawQuery(
            "SELECT * FROM $TABLE_SLOTS ORDER BY $COL_ID ASC",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                list.add(cursor.toSlot())
            }
        }
        return list
    }

    fun getSlotById(id: Long): Slot? {
        readableDatabase.rawQuery(
            "SELECT * FROM $TABLE_SLOTS WHERE $COL_ID = ? LIMIT 1",
            arrayOf(id.toString())
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.toSlot() else null
        }
    }

    /**
     * Strictly checks same-day overlap: newStart < existingEnd && newEnd > existingStart.
     * Back-to-back classes (e.g., 8:30–10:10 and 10:10–11:50) are allowed.
     */
    fun findOverlap(dayOfWeek: Int, startMin: Int, endMin: Int, excludeId: Long = -1L): Slot? {
        val selection = if (excludeId > 0L) {
            "$COL_DAY = ? AND $COL_ID != ? AND $COL_START < ? AND $COL_END > ?"
        } else {
            "$COL_DAY = ? AND $COL_START < ? AND $COL_END > ?"
        }
        val args = if (excludeId > 0L) {
            arrayOf(dayOfWeek.toString(), excludeId.toString(), endMin.toString(), startMin.toString())
        } else {
            arrayOf(dayOfWeek.toString(), endMin.toString(), startMin.toString())
        }
        readableDatabase.rawQuery(
            "SELECT * FROM $TABLE_SLOTS WHERE $selection LIMIT 1",
            args
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.toSlot() else null
        }
    }

    private fun Slot.toContentValues(): ContentValues = ContentValues().apply {
        put(COL_TITLE, title)
        put(COL_DAY, dayOfWeek)
        put(COL_START, startMin)
        put(COL_END, endMin)
        put(COL_COLOR, colorInt)
        put(COL_ROOM, room)
        put(COL_FULL_NAME, fullName)
        put(COL_CODE, courseCode)
        put(COL_INSTRUCTOR, instructor)
    }

    private fun Cursor.toSlot(): Slot = Slot(
        id = getLong(getColumnIndexOrThrow(COL_ID)),
        title = getString(getColumnIndexOrThrow(COL_TITLE)),
        dayOfWeek = getInt(getColumnIndexOrThrow(COL_DAY)),
        startMin = getInt(getColumnIndexOrThrow(COL_START)),
        endMin = getInt(getColumnIndexOrThrow(COL_END)),
        colorInt = getInt(getColumnIndexOrThrow(COL_COLOR)),
        room = getString(getColumnIndexOrThrow(COL_ROOM)) ?: "",
        fullName = getString(getColumnIndexOrThrow(COL_FULL_NAME)) ?: "",
        courseCode = getString(getColumnIndexOrThrow(COL_CODE)) ?: "",
        instructor = getString(getColumnIndexOrThrow(COL_INSTRUCTOR)) ?: ""
    )
}