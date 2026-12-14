package com.example.countdownapp.data

import java.util.UUID

enum class DayStatus {
    PENDING, // Grey
    PASSED,  // Green with check
    FAILED   // Red with cross
}

data class AddictionProgram(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val targetDays: Int = 120,
    val startDate: String = "",
    val dayStatuses: Map<Int, DayStatus> = emptyMap()
)
