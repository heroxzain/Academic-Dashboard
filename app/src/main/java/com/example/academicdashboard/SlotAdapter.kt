package com.example.academicdashboard

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class SlotAdapter(
    private val onEdit: (Slot) -> Unit,
    private val onDelete: (Slot) -> Unit
) : RecyclerView.Adapter<SlotAdapter.SlotViewHolder>() {

    private var items: List<Slot> = emptyList()

    fun submitList(newItems: List<Slot>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SlotViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_slot, parent, false)
        return SlotViewHolder(view)
    }

    override fun onBindViewHolder(holder: SlotViewHolder, position: Int) {
        val slot = items[position]
        holder.viewColorBar.setBackgroundColor(slot.colorInt)

        holder.tvTitle.text = if (slot.room.isNotBlank()) {
            "${slot.title} (${slot.room})"
        } else {
            slot.title
        }

        holder.tvTime.text =
            "${Slot.dayLabel(slot.dayOfWeek)} · ${Slot.formatMinutes(slot.startMin)} – ${Slot.formatMinutes(slot.endMin)}"

        val metaParts = listOf(slot.courseCode, slot.fullName).filter { it.isNotBlank() }
        if (metaParts.isNotEmpty()) {
            holder.tvMeta.text = metaParts.joinToString(" · ")
            holder.tvMeta.visibility = View.VISIBLE
        } else {
            holder.tvMeta.visibility = View.GONE
        }

        if (slot.instructor.isNotBlank()) {
            holder.tvInstructor.text = slot.instructor
            holder.tvInstructor.visibility = View.VISIBLE
        } else {
            holder.tvInstructor.visibility = View.GONE
        }

        holder.btnEdit.setOnClickListener { onEdit(slot) }
        holder.btnDelete.setOnClickListener { onDelete(slot) }
    }

    override fun getItemCount(): Int = items.size

    class SlotViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val viewColorBar: View = itemView.findViewById(R.id.viewColorBar)
        val tvTitle: TextView = itemView.findViewById(R.id.tvSlotTitle)
        val tvTime: TextView = itemView.findViewById(R.id.tvSlotTime)
        val tvMeta: TextView = itemView.findViewById(R.id.tvSlotMeta)
        val tvInstructor: TextView = itemView.findViewById(R.id.tvSlotInstructor)
        val btnEdit: ImageButton = itemView.findViewById(R.id.btnEdit)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btnDelete)
    }
}