package com.example.materialclock.ui.timer

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.app.NotificationCompat
import androidx.fragment.app.Fragment
import com.example.materialclock.MainActivity
import com.example.materialclock.R
import com.example.materialclock.databinding.FragmentTimerBinding
import com.google.android.material.button.MaterialButton
import com.google.android.material.slider.Slider

class TimerFragment : Fragment() {

    private var _binding: FragmentTimerBinding? = null
    private val binding get() = _binding!!
    private var countDownTimer: CountDownTimer? = null
    private var timeLeftInMillis: Long = 0
    private var totalTimeInMillis: Long = 0
    private var isRunning = false

    private val presets = listOf(1, 3, 5, 10, 15, 20, 25, 30, 45, 60)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentTimerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupPresets()
        setupSlider()
        setupButtons()
        updateTimerDisplay(0)
        updateStartButton()
    }

    private fun setupPresets() {
        binding.presetsContainer.removeAllViews()
        presets.forEach { minutes ->
            val btn = MaterialButton(
                requireContext(), null,
                com.google.android.material.R.attr.materialButtonOutlinedStyle
            ).apply {
                text = "${minutes}m"
                setOnClickListener {
                    if (!isRunning) {
                        timeLeftInMillis  = minutes * 60 * 1000L
                        totalTimeInMillis = timeLeftInMillis
                        binding.slider.value = minutes.toFloat().coerceAtMost(binding.slider.valueTo)
                        updateTimerDisplay(timeLeftInMillis)
                        updateProgress()
                    }
                }
            }
            binding.presetsContainer.addView(btn)
        }
    }

    private fun setupSlider() {
        binding.slider.addOnChangeListener(Slider.OnChangeListener { _, value, fromUser ->
            if (fromUser && !isRunning) {
                timeLeftInMillis  = (value * 60 * 1000).toLong()
                totalTimeInMillis = timeLeftInMillis
                updateTimerDisplay(timeLeftInMillis)
                updateProgress()
            }
        })
    }

    private fun setupButtons() {
        binding.btnStart.setOnClickListener {
            if (isRunning) pauseTimer() else startTimer()
        }
        binding.btnReset.setOnClickListener { resetTimer() }
        binding.btnAddMinute.setOnClickListener {
            timeLeftInMillis  += 60_000
            totalTimeInMillis += 60_000
            if (isRunning) {
                pauseTimer()
                startTimer()
            } else {
                updateTimerDisplay(timeLeftInMillis)
                updateProgress()
            }
        }
    }

    private fun startTimer() {
        if (timeLeftInMillis <= 0) return
        countDownTimer?.cancel()
        countDownTimer = object : CountDownTimer(timeLeftInMillis, 100) {
            override fun onTick(millisUntilFinished: Long) {
                timeLeftInMillis = millisUntilFinished
                updateTimerDisplay(timeLeftInMillis)
                updateProgress()
            }
            override fun onFinish() {
                isRunning        = false
                timeLeftInMillis = 0
                updateTimerDisplay(0)
                binding.timerProgress.progress = 0
                updateStartButton()
                showTimerFinishedNotification()
            }
        }.start()
        isRunning = true
        updateStartButton()
    }

    private fun pauseTimer() {
        countDownTimer?.cancel()
        isRunning = false
        updateStartButton()
    }

    private fun resetTimer() {
        countDownTimer?.cancel()
        isRunning         = false
        timeLeftInMillis  = 0
        totalTimeInMillis = 0
        binding.slider.value = 0f
        updateTimerDisplay(0)
        binding.timerProgress.progress = 0
        updateStartButton()
    }

    private fun updateStartButton() {
        if (isRunning) {
            binding.btnStart.text = "Pause"
            binding.btnStart.setIconResource(R.drawable.ic_pause)
        } else {
            binding.btnStart.text = "Start"
            binding.btnStart.setIconResource(R.drawable.ic_play)
        }
    }

    private fun updateTimerDisplay(millis: Long) {
        val hours   = (millis / 3_600_000).toInt()
        val minutes = ((millis % 3_600_000) / 60_000).toInt()
        val seconds = ((millis % 60_000) / 1000).toInt()
        binding.timerText.text = if (hours > 0) {
            String.format("%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format("%02d:%02d", minutes, seconds)
        }
    }

    private fun updateProgress() {
        if (totalTimeInMillis > 0) {
            val pct = ((totalTimeInMillis - timeLeftInMillis) * 100 / totalTimeInMillis).toInt()
            binding.timerProgress.progress = pct
        }
    }

    private fun showTimerFinishedNotification() {
        val nm = requireContext().getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            nm.createNotificationChannel(
                NotificationChannel("timer_channel", "Timer", NotificationManager.IMPORTANCE_HIGH)
            )
        }
        val pi = PendingIntent.getActivity(
            requireContext(), 0,
            Intent(requireContext(), MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        nm.notify(
            1001,
            NotificationCompat.Builder(requireContext(), "timer_channel")
                .setSmallIcon(R.drawable.ic_hourglass)
                .setContentTitle("Timer finished")
                .setContentText("Your timer has completed")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pi)
                .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
                .build()
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        countDownTimer?.cancel()
        _binding = null
    }
}
