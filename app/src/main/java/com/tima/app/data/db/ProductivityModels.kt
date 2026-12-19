package com.tima.app.data.db

data class TaskCounts(
    val total: Int,
    val completed: Int,
    val incomplete: Int,
)

data class DailyTaskStats(
    val dateEpochDay: Long,
    val total: Int,
    val completed: Int,
    val incomplete: Int,
)
