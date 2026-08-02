package com.example.materialclock.ui.alarm

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.materialclock.data.AlarmEntity
import com.example.materialclock.data.AlarmRepository
import kotlinx.coroutines.launch

class AlarmViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AlarmRepository(application)
    val allAlarms: LiveData<List<AlarmEntity>> = repository.allAlarms

    fun insert(alarm: AlarmEntity) = viewModelScope.launch { repository.insert(alarm) }
    fun update(alarm: AlarmEntity) = viewModelScope.launch { repository.update(alarm) }
    fun delete(alarm: AlarmEntity) = viewModelScope.launch { repository.delete(alarm) }
}
