package com.example.materialclock.ui.alarm

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.materialclock.data.AlarmEntity
import com.example.materialclock.databinding.ItemAlarmBinding

class AlarmAdapter(
    private val onToggle: (AlarmEntity, Boolean) -> Unit,
    private val onEdit: (AlarmEntity) -> Unit,
    private val onDelete: (AlarmEntity) -> Unit
) : ListAdapter<AlarmEntity, AlarmAdapter.ViewHolder>(DiffCallback()) {

    inner class ViewHolder(val binding: ItemAlarmBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAlarmBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val alarm = getItem(position)
        val amPm       = if (alarm.hour >= 12) "PM" else "AM"
        val displayHour = when {
            alarm.hour == 0  -> 12
            alarm.hour > 12  -> alarm.hour - 12
            else             -> alarm.hour
        }

        holder.binding.alarmTime.text   = String.format("%d:%02d", displayHour, alarm.minute)
        holder.binding.alarmAmPm.text   = amPm
        holder.binding.alarmRepeat.text = alarm.repeatDays
        holder.binding.alarmLabel.text  = alarm.label

        // Avoid re-triggering listener during bind
        holder.binding.alarmSwitch.setOnCheckedChangeListener(null)
        holder.binding.alarmSwitch.isChecked = alarm.isEnabled
        holder.binding.alarmSwitch.setOnCheckedChangeListener { _, isChecked ->
            onToggle(alarm, isChecked)
        }

        holder.binding.root.setOnClickListener      { onEdit(alarm) }
        holder.binding.root.setOnLongClickListener  { onDelete(alarm); true }
    }

    class DiffCallback : DiffUtil.ItemCallback<AlarmEntity>() {
        override fun areItemsTheSame(old: AlarmEntity, new: AlarmEntity) = old.id == new.id
        override fun areContentsTheSame(old: AlarmEntity, new: AlarmEntity) = old == new
    }
}
