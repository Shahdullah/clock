package com.example.materialclock.ui.alarm

import android.app.NotificationManager
import android.content.Intent
import android.os.Bundle
import android.os.PowerManager
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import com.example.materialclock.databinding.ActivityAlarmBinding
import com.example.materialclock.receiver.AlarmReceiver
import com.example.materialclock.receiver.AlarmSnoozeReceiver
import com.example.materialclock.service.AlarmSoundService
import java.text.SimpleDateFormat
import java.util.*

class AlarmActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAlarmBinding
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Show over lock screen and turn screen on
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }

        wakeLock = (getSystemService(POWER_SERVICE) as PowerManager).run {
            newWakeLock(
                PowerManager.ACQUIRE_CAUSES_WAKEUP or PowerManager.SCREEN_DIM_WAKE_LOCK,
                "MaterialClock::AlarmWakelock"
            ).apply { acquire(10 * 60 * 1000L) }
        }

        binding = ActivityAlarmBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val label   = intent.getStringExtra(AlarmReceiver.EXTRA_ALARM_LABEL) ?: "Alarm"
        val alarmId = intent.getIntExtra(AlarmReceiver.EXTRA_ALARM_ID, 0)

        binding.alarmLabel.text   = label
        binding.currentTime.text  = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())

        binding.btnDismiss.setOnClickListener {
            dismissAlarm(alarmId)
        }

        binding.btnSnooze.setOnClickListener {
            snoozeAlarm(alarmId, label)
        }
    }

    private fun dismissAlarm(alarmId: Int) {
        // Stop the foreground sound service
        stopService(Intent(this, AlarmSoundService::class.java))
        // Cancel notification
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).cancel(alarmId + 5000)
        wakeLock?.release()
        finish()
    }

    private fun snoozeAlarm(alarmId: Int, label: String) {
        // Fire the snooze receiver directly (it stops sound + reschedules)
        val snoozeIntent = Intent(this, AlarmSnoozeReceiver::class.java).apply {
            putExtra(AlarmReceiver.EXTRA_ALARM_ID, alarmId)
            putExtra(AlarmReceiver.EXTRA_ALARM_LABEL, label)
        }
        sendBroadcast(snoozeIntent)
        wakeLock?.release()
        finish()
    }

    override fun onDestroy() {
        wakeLock?.release()
        super.onDestroy()
    }
}
