package com.example.materialclock.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.materialclock.service.AlarmSoundService

class AlarmDismissReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // Stop the alarm sound foreground service
        context.stopService(Intent(context, AlarmSoundService::class.java))
    }
}
