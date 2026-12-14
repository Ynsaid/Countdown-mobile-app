package com.example.countdownapp.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class AppRepository(context: Context) {
    private val prefs = context.getSharedPreferences("CountdownAppPrefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun getEvents(): List<Event> {
        val json = prefs.getString("events_key", null) ?: return emptyList()
        val type = object : TypeToken<List<Event>>() {}.type
        return try {
            gson.fromJson(json, type)
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveEvents(events: List<Event>) {
        val json = gson.toJson(events)
        prefs.edit().putString("events_key", json).apply()
    }

    fun getAddictionPrograms(): List<AddictionProgram> {
        val json = prefs.getString("addictions_key", null) ?: return emptyList()
        val type = object : TypeToken<List<AddictionProgram>>() {}.type
        return try {
            gson.fromJson(json, type)
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveAddictionPrograms(programs: List<AddictionProgram>) {
        val json = gson.toJson(programs)
        prefs.edit().putString("addictions_key", json).apply()
    }
}
