package com.example.academicdashboard

import android.app.TimePickerDialog
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class AddSlotActivity : AppCompatActivity() {

    private lateinit var db: SlotDbHelper
    private lateinit var tilTitle: TextInputLayout
    private lateinit var etTitle: TextInputEditText
    private lateinit var cgDays: ChipGroup
    private lateinit var tilEndTime: TextInputLayout
    private lateinit var etStartTime: TextInputEditText
    private lateinit var etEndTime: TextInputEditText
    private lateinit var llSwatches: LinearLayout
    private lateinit var tvOverlapError: TextView
    private lateinit var etRoom: TextInputEditText
    private lateinit var etFullName: TextInputEditText
    private lateinit var etCourseCode: TextInputEditText
    private lateinit var etInstructor: TextInputEditText

    private var startMin = 510 // 8:30 AM default
    private var endMin = 610   // 10:10 AM default
    private var selectedColorIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_slot_form)

        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootForm)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        db = SlotDbHelper(this)
        findViewById<TextView>(R.id.tvFormTitle).text = "Add Class"
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        tilTitle = findViewById(R.id.tilTitle)
        etTitle = findViewById(R.id.etTitle)
        cgDays = findViewById(R.id.cgDays)
        tilEndTime = findViewById(R.id.tilEndTime)
        etStartTime = findViewById(R.id.etStartTime)
        etEndTime = findViewById(R.id.etEndTime)
        llSwatches = findViewById(R.id.llColorSwatches)
        tvOverlapError = findViewById(R.id.tvOverlapError)
        etRoom = findViewById(R.id.etRoom)
        etFullName = findViewById(R.id.etFullName)
        etCourseCode = findViewById(R.id.etCourseCode)
        etInstructor = findViewById(R.id.etInstructor)

        etStartTime.setText(Slot.formatMinutes(startMin))
        etEndTime.setText(Slot.formatMinutes(endMin))

        etStartTime.setOnClickListener { pickTime(true) }
        etEndTime.setOnClickListener { pickTime(false) }

        renderSwatches()

        val btnSave = findViewById<MaterialButton>(R.id.btnSave)
        btnSave.text = "Save Class"
        btnSave.setOnClickListener { saveSlot() }
    }

    private fun pickTime(isStart: Boolean) {
        val current = if (isStart) startMin else endMin
        TimePickerDialog(this, { _, hour, minute ->
            val total = hour * 60 + minute
            if (isStart) {
                startMin = total
                etStartTime.setText(Slot.formatMinutes(startMin))
            } else {
                endMin = total
                etEndTime.setText(Slot.formatMinutes(endMin))
            }
            tilEndTime.error = null
            tvOverlapError.visibility = View.GONE
        }, current / 60, current % 60, false).show()
    }

    private fun selectedDayOfWeek(): Int = when (cgDays.checkedChipId) {
        R.id.chipMon -> 1
        R.id.chipTue -> 2
        R.id.chipWed -> 3
        R.id.chipThu -> 4
        R.id.chipFri -> 5
        else -> 1
    }

    private fun renderSwatches() {
        llSwatches.removeAllViews()
        val ringSize = dp(42)
        val dotSize = dp(32)
        val gap = dp(8)
        val navy = ContextCompat.getColor(this, R.color.navy_primary)

        Slot.PRESET_COLORS.forEachIndexed { index, colorInt ->
            val frame = FrameLayout(this).apply {
                layoutParams = LinearLayout.LayoutParams(ringSize, ringSize).apply {
                    marginEnd = gap
                }
                if (index == selectedColorIndex) {
                    background = GradientDrawable().apply {
                        shape = GradientDrawable.OVAL
                        setStroke(dp(3), navy)
                    }
                }
                setOnClickListener {
                    selectedColorIndex = index
                    renderSwatches()
                }
            }
            val dot = View(this).apply {
                layoutParams = FrameLayout.LayoutParams(dotSize, dotSize, Gravity.CENTER)
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(colorInt)
                }
            }
            frame.addView(dot)
            llSwatches.addView(frame)
        }
    }

    private fun saveSlot() {
        val title = etTitle.text?.toString()?.trim().orEmpty()
        tilTitle.error = null
        tilEndTime.error = null
        tvOverlapError.visibility = View.GONE

        if (title.isEmpty()) {
            tilTitle.error = "Please enter a Class Title"
            etTitle.requestFocus()
            return
        }
        if (endMin <= startMin) {
            tilEndTime.error = "Must be after start time"
            return
        }

        val day = selectedDayOfWeek()
        val conflict = db.findOverlap(day, startMin, endMin)
        if (conflict != null) {
            val msg = "Blocked: overlaps with \"${conflict.title}\" " +
                    "(${Slot.formatMinutes(conflict.startMin)} – ${Slot.formatMinutes(conflict.endMin)}) on ${Slot.dayLabel(day)}."
            tvOverlapError.text = msg
            tvOverlapError.visibility = View.VISIBLE
            Toast.makeText(this, "Time overlap detected", Toast.LENGTH_SHORT).show()
            return
        }

        val slot = Slot(
            title = title,
            dayOfWeek = day,
            startMin = startMin,
            endMin = endMin,
            colorInt = Slot.PRESET_COLORS[selectedColorIndex],
            room = etRoom.text?.toString()?.trim().orEmpty(),
            fullName = etFullName.text?.toString()?.trim().orEmpty(),
            courseCode = etCourseCode.text?.toString()?.trim().orEmpty(),
            instructor = etInstructor.text?.toString()?.trim().orEmpty()
        )
        db.insertSlot(slot)
        ClassWidgetProvider.refreshAll(this)
        Toast.makeText(this, "Class added", Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}