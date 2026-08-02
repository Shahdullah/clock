package com.example.materialclock.ui.stopwatch

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.materialclock.databinding.FragmentStopwatchBinding
import com.google.android.material.color.MaterialColors

class StopwatchFragment : Fragment() {

    private var _binding: FragmentStopwatchBinding? = null
    private val binding get() = _binding!!

    private var isRunning  = false
    private var startTime  = 0L
    private var elapsedTime = 0L
    private val handler    = Handler(Looper.getMainLooper())
    private val laps       = mutableListOf<LapItem>()
    private lateinit var lapAdapter: LapAdapter

    private val updateRunnable = object : Runnable {
        override fun run() {
            val current = elapsedTime + (SystemClock.elapsedRealtime() - startTime)
            updateDisplay(current)
            handler.postDelayed(this, 10)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentStopwatchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        lapAdapter = LapAdapter(laps)
        binding.lapList.layoutManager = LinearLayoutManager(context)
        binding.lapList.adapter = lapAdapter

        binding.btnStart.setOnClickListener {
            if (isRunning) stopStopwatch() else startStopwatch()
        }
        binding.btnLap.setOnClickListener {
            if (isRunning) recordLap() else resetStopwatch()
        }

        updateDisplay(0)
        updateButtonStates()
    }

    private fun startStopwatch() {
        startTime  = SystemClock.elapsedRealtime()
        handler.post(updateRunnable)
        isRunning  = true
        updateButtonStates()
    }

    private fun stopStopwatch() {
        elapsedTime += SystemClock.elapsedRealtime() - startTime
        handler.removeCallbacks(updateRunnable)
        isRunning = false
        updateButtonStates()
    }

    private fun resetStopwatch() {
        elapsedTime = 0
        laps.clear()
        lapAdapter.notifyDataSetChanged()
        isRunning = false
        updateDisplay(0)
        updateButtonStates()
    }

    private fun recordLap() {
        val current  = elapsedTime + (SystemClock.elapsedRealtime() - startTime)
        val lapNumber = laps.size + 1
        val splitTime = if (laps.isEmpty()) {
            formatTime(current)
        } else {
            val lastTotal = parseTimeMillis(laps[0].totalTime)
            formatTime(current - lastTotal)
        }
        laps.add(0, LapItem(lapNumber, splitTime, formatTime(current)))
        lapAdapter.notifyItemInserted(0)
        binding.lapList.scrollToPosition(0)
    }

    private fun updateDisplay(millis: Long) {
        val minutes = (millis / 60_000).toInt()
        val seconds = ((millis % 60_000) / 1000).toInt()
        val centis  = ((millis % 1000) / 10).toInt()
        binding.stopwatchText.text = String.format("%02d:%02d", minutes, seconds)
        binding.millisText.text    = String.format(".%02d", centis)
    }

    private fun updateButtonStates() {
        val ctx = requireContext()
        // Use Material 3 theme colours instead of hardcoded holo colours
        val colorPrimary     = MaterialColors.getColor(ctx, com.google.android.material.R.attr.colorPrimary, 0)
        val colorError       = MaterialColors.getColor(ctx, com.google.android.material.R.attr.colorError, 0)
        val colorSurfaceVar  = MaterialColors.getColor(ctx, com.google.android.material.R.attr.colorSurfaceVariant, 0)

        if (isRunning) {
            binding.btnStart.text = "Stop"
            binding.btnStart.setBackgroundColor(colorError)
            binding.btnLap.text = "Lap"
            binding.btnLap.isEnabled = true
        } else if (elapsedTime > 0) {
            binding.btnStart.text = "Resume"
            binding.btnStart.setBackgroundColor(colorPrimary)
            binding.btnLap.text = "Reset"
            binding.btnLap.isEnabled = true
        } else {
            binding.btnStart.text = "Start"
            binding.btnStart.setBackgroundColor(colorPrimary)
            binding.btnLap.text = "Lap"
            binding.btnLap.isEnabled = false
        }
    }

    private fun formatTime(millis: Long): String {
        val min   = (millis / 60_000).toInt()
        val sec   = ((millis % 60_000) / 1000).toInt()
        val centi = ((millis % 1000) / 10).toInt()
        return String.format("%02d:%02d.%02d", min, sec, centi)
    }

    private fun parseTimeMillis(time: String): Long {
        // format "MM:SS.CC"
        val parts = time.split(":", ".")
        return parts[0].toLong() * 60_000 + parts[1].toLong() * 1000 + parts[2].toLong() * 10
    }

    override fun onDestroyView() {
        super.onDestroyView()
        handler.removeCallbacks(updateRunnable)
        _binding = null
    }
}

data class LapItem(val lapNumber: Int, val splitTime: String, val totalTime: String)
