package com.example.materialclock.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val hour: Int,
    val minute: Int,
    val label: String = "Alarm",
    val repeatDays: String = "Once",
    val isEnabled: Boolean = true,
    val vibrate: Boolean = true,
    val snoozeDuration: Int = 10
)
