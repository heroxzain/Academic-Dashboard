package com.example.academicdashboard

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class MainActivity : AppCompatActivity() {

    private lateinit var db: SlotDbHelper
    private lateinit var adapter: SlotAdapter
    private lateinit var rvSlots: RecyclerView
    private lateinit var layoutEmpty: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }

        val root = findViewById<View>(R.id.rootMain)
        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        db = SlotDbHelper(this)
        rvSlots = findViewById(R.id.rvSlots)
        layoutEmpty = findViewById(R.id.layoutEmpty)

        adapter = SlotAdapter(
            onEdit = { slot ->
                val intent = Intent(this, EditSlotActivity::class.java)
                intent.putExtra(EditSlotActivity.EXTRA_SLOT_ID, slot.id)
                startActivity(intent)
            },
            onDelete = { slot -> confirmDelete(slot) }
        )

        rvSlots.layoutManager = LinearLayoutManager(this)
        rvSlots.adapter = adapter

        findViewById<ImageButton>(R.id.btnAddSlot).setOnClickListener {
            startActivity(Intent(this, AddSlotActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadSlots()
        ClassWidgetProvider.refreshAll(this)
    }

    private fun loadSlots() {
        val slots = db.getAllSlots()
        adapter.submitList(slots)
        val empty = slots.isEmpty()
        layoutEmpty.visibility = if (empty) View.VISIBLE else View.GONE
        rvSlots.visibility = if (empty) View.GONE else View.VISIBLE
    }

    private fun confirmDelete(slot: Slot) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Delete class?")
            .setMessage("Remove \"${slot.title}\" (${Slot.dayLabel(slot.dayOfWeek)} ${Slot.formatMinutes(slot.startMin)})?")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete") { _, _ ->
                db.deleteSlot(slot.id)
                ClassWidgetProvider.refreshAll(this)
                loadSlots()
            }
            .show()
    }
}