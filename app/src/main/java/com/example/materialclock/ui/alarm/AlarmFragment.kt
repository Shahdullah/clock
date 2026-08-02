package com.example.materialclock.ui.alarm

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.materialclock.data.AlarmEntity
import com.example.materialclock.databinding.FragmentAlarmBinding
import com.example.materialclock.receiver.AlarmScheduler
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat

class AlarmFragment : Fragment() {

    private var _binding: FragmentAlarmBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AlarmViewModel by viewModels()
    private lateinit var adapter: AlarmAdapter
    private lateinit var scheduler: AlarmScheduler

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAlarmBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        scheduler = AlarmScheduler(requireContext())

        adapter = AlarmAdapter(
            onToggle = { alarm, isEnabled ->
                val updated = alarm.copy(isEnabled = isEnabled)
                viewModel.update(updated)
                if (isEnabled) scheduler.scheduleAlarm(updated) else scheduler.cancelAlarm(alarm.id)
            },
            onEdit = { alarm -> showEditAlarmDialog(alarm) },
            onDelete = { alarm ->
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Delete alarm")
                    .setMessage("Remove ${alarm.label}?")
                    .setPositiveButton("Delete") { _, _ ->
                        viewModel.delete(alarm)
                        scheduler.cancelAlarm(alarm.id)
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(context)
        binding.recyclerView.adapter = adapter

        // Swipe to delete
        val swipeHandler = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder) = false
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val alarm = adapter.currentList[viewHolder.adapterPosition]
                viewModel.delete(alarm)
                scheduler.cancelAlarm(alarm.id)
            }
        }
        ItemTouchHelper(swipeHandler).attachToRecyclerView(binding.recyclerView)

        viewModel.allAlarms.observe(viewLifecycleOwner) { alarms ->
            adapter.submitList(alarms)
            binding.emptyState.visibility = if (alarms.isEmpty()) View.VISIBLE else View.GONE
        }

        binding.fabAdd.setOnClickListener { showAddAlarmDialog() }
    }

    private fun showAddAlarmDialog() {
        val picker = MaterialTimePicker.Builder()
            .setTimeFormat(TimeFormat.CLOCK_12H)
            .setHour(7).setMinute(0)
            .setTitleText("Set alarm time")
            .build()

        picker.show(parentFragmentManager, "add_alarm_time")
        picker.addOnPositiveButtonClickListener {
            showLabelDialog(picker.hour, picker.minute, null)
        }
    }

    private fun showLabelDialog(hour: Int, minute: Int, existingAlarm: AlarmEntity?) {
        val inputLayout = TextInputLayout(requireContext()).apply {
            hint = "Label"
            setPadding(48, 8, 48, 0)
        }
        val editText = TextInputEditText(requireContext()).apply {
            setText(existingAlarm?.label ?: "Alarm")
            selectAll()
        }
        inputLayout.addView(editText)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(if (existingAlarm == null) "New alarm" else "Edit label")
            .setView(inputLayout)
            .setPositiveButton("Save") { _, _ ->
                val label = editText.text?.toString()?.trim()?.ifEmpty { "Alarm" } ?: "Alarm"
                if (existingAlarm == null) {
                    val alarm = AlarmEntity(hour = hour, minute = minute, label = label)
                    viewModel.insert(alarm)
                } else {
                    val updated = existingAlarm.copy(hour = hour, minute = minute, label = label)
                    viewModel.update(updated)
                    if (updated.isEnabled) scheduler.scheduleAlarm(updated)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()

        editText.postDelayed({
            editText.requestFocus()
        }, 100)
    }

    private fun showEditAlarmDialog(alarm: AlarmEntity) {
        val days = arrayOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        val checkedDays = BooleanArray(7) { alarm.repeatDays.contains(days[it]) }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Edit alarm")
            .setItems(arrayOf("Change time", "Change label", "Set repeat days")) { _, which ->
                when (which) {
                    0 -> {
                        val picker = MaterialTimePicker.Builder()
                            .setTimeFormat(TimeFormat.CLOCK_12H)
                            .setHour(alarm.hour).setMinute(alarm.minute)
                            .setTitleText("Set alarm time")
                            .build()
                        picker.show(parentFragmentManager, "edit_alarm_time")
                        picker.addOnPositiveButtonClickListener {
                            showLabelDialog(picker.hour, picker.minute, alarm)
                        }
                    }
                    1 -> showLabelDialog(alarm.hour, alarm.minute, alarm)
                    2 -> {
                        MaterialAlertDialogBuilder(requireContext())
                            .setTitle("Repeat days")
                            .setMultiChoiceItems(days, checkedDays) { _, i, isChecked ->
                                checkedDays[i] = isChecked
                            }
                            .setPositiveButton("Save") { _, _ ->
                                val selected = days.filterIndexed { i, _ -> checkedDays[i] }
                                    .joinToString(", ")
                                val updated = alarm.copy(repeatDays = selected.ifEmpty { "Once" })
                                viewModel.update(updated)
                                if (updated.isEnabled) scheduler.scheduleAlarm(updated)
                            }
                            .setNegativeButton("Cancel", null)
                            .show()
                    }
                }
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
