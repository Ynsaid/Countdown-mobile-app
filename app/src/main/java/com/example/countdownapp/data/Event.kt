package com.example.countdownapp.data

import java.util.UUID

data class Event(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val date: String,
    val emoji: String = "🎉",
    val colorBackground: Long = 0xFF6200EE,
    val isArchived: Boolean = false
)
