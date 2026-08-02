package com.example.materialclock.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.materialclock.service.AlarmSoundService

class AlarmReceiver : BroadcastReceiver() {

    companion object {
        const val EXTRA_ALARM_LABEL = "alarm_label"
        const val EXTRA_ALARM_ID    = "alarm_id"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val label   = intent.getStringExtra(EXTRA_ALARM_LABEL) ?: "Alarm"
        val alarmId = intent.getIntExtra(EXTRA_ALARM_ID, 0)

        val serviceIntent = Intent(context, AlarmSoundService::class.java).apply {
            action = AlarmSoundService.ACTION_START
            putExtra(EXTRA_ALARM_LABEL, label)
            putExtra(EXTRA_ALARM_ID, alarmId)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent)
        } else {
            context.startService(serviceIntent)
        }
    }
}
