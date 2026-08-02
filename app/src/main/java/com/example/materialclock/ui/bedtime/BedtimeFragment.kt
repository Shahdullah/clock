package com.example.materialclock.ui.bedtime

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.materialclock.databinding.FragmentBedtimeBinding
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat

class BedtimeFragment : Fragment() {

    private var _binding: FragmentBedtimeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentBedtimeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val prefs = requireContext().getSharedPreferences("bedtime_prefs", Context.MODE_PRIVATE)

        fun updateDisplay() {
            val bedH = prefs.getInt("bedtime_hour", 22)
            val bedM = prefs.getInt("bedtime_minute", 30)
            val wakH = prefs.getInt("wake_hour", 7)
            val wakM = prefs.getInt("wake_minute", 0)

            val bedAmPm   = if (bedH >= 12) "PM" else "AM"
            val bedH12    = when { bedH == 0 -> 12; bedH > 12 -> bedH - 12; else -> bedH }
            val wakAmPm   = if (wakH >= 12) "PM" else "AM"
            val wakH12    = when { wakH == 0 -> 12; wakH > 12 -> wakH - 12; else -> wakH }

            binding.bedtimeValue.text = String.format("%d:%02d %s", bedH12, bedM, bedAmPm)
            binding.wakeValue.text    = String.format("%d:%02d %s", wakH12, wakM, wakAmPm)

            var sleepMins = (wakH * 60 + wakM) - (bedH * 60 + bedM)
            if (sleepMins < 0) sleepMins += 24 * 60
            val hrs  = sleepMins / 60
            val mins = sleepMins % 60
            binding.sleepDuration.text = "${hrs}h ${mins}m"

            // Sleep quality hint
            binding.sleepQuality.text = when {
                hrs >= 7 && hrs <= 9 -> "Great! That's the recommended 7-9 hours."
                hrs < 7              -> "Consider going to bed earlier for better rest."
                else                 -> "That's a long sleep — adjust if you feel groggy."
            }
        }

        updateDisplay()

        binding.bedtimeCard.setOnClickListener {
            MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_12H)
                .setHour(prefs.getInt("bedtime_hour", 22))
                .setMinute(prefs.getInt("bedtime_minute", 30))
                .setTitleText("Set bedtime")
                .build().also { picker ->
                    picker.show(parentFragmentManager, "bedtime_picker")
                    picker.addOnPositiveButtonClickListener {
                        prefs.edit()
                            .putInt("bedtime_hour", picker.hour)
                            .putInt("bedtime_minute", picker.minute)
                            .apply()
                        updateDisplay()
                    }
                }
        }

        binding.wakeCard.setOnClickListener {
            MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_12H)
                .setHour(prefs.getInt("wake_hour", 7))
                .setMinute(prefs.getInt("wake_minute", 0))
                .setTitleText("Set wake time")
                .build().also { picker ->
                    picker.show(parentFragmentManager, "wake_picker")
                    picker.addOnPositiveButtonClickListener {
                        prefs.edit()
                            .putInt("wake_hour", picker.hour)
                            .putInt("wake_minute", picker.minute)
                            .apply()
                        updateDisplay()
                    }
                }
        }

        binding.reminderSwitch.isChecked = prefs.getBoolean("reminder_enabled", true)
        binding.reminderSwitch.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("reminder_enabled", isChecked).apply()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
