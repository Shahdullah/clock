package com.example.materialclock.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.materialclock.data.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val scheduler = AlarmScheduler(context)
            val dao = AppDatabase.getDatabase(context).alarmDao()
            // Use direct suspend query (getAllAlarmsSync) so we don't rely on LiveData
            CoroutineScope(Dispatchers.IO).launch {
                dao.getAllAlarmsSync()
                    .filter { it.isEnabled }
                    .forEach { scheduler.scheduleAlarm(it) }
            }
        }
    }
}
