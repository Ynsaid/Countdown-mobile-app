package com.example.countdownapp.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.countdownapp.data.AddictionProgram
import com.example.countdownapp.data.AppRepository
import com.example.countdownapp.data.DayStatus
import com.example.countdownapp.data.Event
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AppRepository(application)

    private val _events = MutableStateFlow<List<Event>>(emptyList())
    val events: StateFlow<List<Event>> = _events.asStateFlow()

    private val _archivedEvents = MutableStateFlow<List<Event>>(emptyList())
    val archivedEvents: StateFlow<List<Event>> = _archivedEvents.asStateFlow()

    private val _addictionPrograms = MutableStateFlow<List<AddictionProgram>>(emptyList())
    val addictionPrograms: StateFlow<List<AddictionProgram>> = _addictionPrograms.asStateFlow()

    init {
        val allEvents = repository.getEvents()
        _events.value = allEvents.filter { !it.isArchived }
        _archivedEvents.value = allEvents.filter { it.isArchived }
        _addictionPrograms.value = repository.getAddictionPrograms()
    }

    fun addEvent(name: String, date: String, emoji: String, colorBackground: Long) {
        val newEvent = Event(name = name, date = date, emoji = emoji, colorBackground = colorBackground)
        val updated = _events.value + newEvent
        _events.value = updated
        saveAllEvents()
    }

    fun deleteEvent(id: String, isArchived: Boolean) {
        if (isArchived) {
            _archivedEvents.value = _archivedEvents.value.filter { it.id != id }
        } else {
            _events.value = _events.value.filter { it.id != id }
        }
        saveAllEvents()
    }

    fun archiveEvent(id: String) {
        val eventToArchive = _events.value.find { it.id == id } ?: return
        _events.value = _events.value.filter { it.id != id }
        val archived = eventToArchive.copy(isArchived = true)
        _archivedEvents.value = _archivedEvents.value + archived
        saveAllEvents()
    }

    fun unarchiveEvent(id: String) {
        val eventToRestore = _archivedEvents.value.find { it.id == id } ?: return
        _archivedEvents.value = _archivedEvents.value.filter { it.id != id }
        val active = eventToRestore.copy(isArchived = false)
        _events.value = _events.value + active
        saveAllEvents()
    }

    private fun saveAllEvents() {
        val all = _events.value + _archivedEvents.value
        repository.saveEvents(all)
    }

    fun addAddictionProgram(title: String) {
        val newProgram = AddictionProgram(title = title, targetDays = 120, dayStatuses = emptyMap())
        _addictionPrograms.value = _addictionPrograms.value + newProgram
        repository.saveAddictionPrograms(_addictionPrograms.value)
    }

    fun deleteAddictionProgram(id: String) {
        _addictionPrograms.value = _addictionPrograms.value.filter { it.id != id }
        repository.saveAddictionPrograms(_addictionPrograms.value)
    }

    fun cycleDayStatus(programId: String, dayNumber: Int) {
        val programs = _addictionPrograms.value.map { program ->
            if (program.id == programId) {
                val currentStatus = program.dayStatuses[dayNumber] ?: DayStatus.PENDING
                val nextStatus = when (currentStatus) {
                    DayStatus.PENDING -> DayStatus.PASSED
                    DayStatus.PASSED -> DayStatus.FAILED
                    DayStatus.FAILED -> DayStatus.PENDING
                }
                val newMap = program.dayStatuses.toMutableMap()
                if (nextStatus == DayStatus.PENDING) {
                    newMap.remove(dayNumber)
                } else {
                    newMap[dayNumber] = nextStatus
                }
                program.copy(dayStatuses = newMap)
            } else {
                program
            }
        }
        _addictionPrograms.value = programs
        repository.saveAddictionPrograms(programs)
    }
}
