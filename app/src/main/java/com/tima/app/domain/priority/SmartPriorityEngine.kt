package com.tima.app.domain.priority

import com.tima.app.domain.model.Priority
import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class PriorityInput(val title: String, val description: String = "", val notes: String = "", val date: LocalDate, val startMinute: Int? = null, val endMinute: Int? = null, val currentPriority: Priority = Priority.MEDIUM, val isCompleted: Boolean = false)
data class PriorityRecommendation(val priority: Priority, val score: Int, val reasons: List<String>)

object SmartPriorityEngine {
    fun recommend(input: PriorityInput, today: LocalDate = LocalDate.now()): PriorityRecommendation {
        if (input.isCompleted) return PriorityRecommendation(input.currentPriority, 0, listOf("Completed tasks are excluded"))
        val days = ChronoUnit.DAYS.between(today, input.date)
        var score = when { days < 0 -> 65; days == 0L -> 38; days == 1L -> 30; days <= 3L -> 20; days <= 7L -> 10; else -> 0 }
        val reasons = mutableListOf<String>()
        if (days < 0) reasons += "Task date is overdue" else if (days <= 1) reasons += "Due very soon" else if (days <= 3) reasons += "Due within three days"
        score += when (input.currentPriority) { Priority.CRITICAL -> 30; Priority.HIGH -> 20; Priority.MEDIUM -> 10; Priority.LOW -> 0 }
        if (input.currentPriority == Priority.CRITICAL || input.currentPriority == Priority.HIGH) reasons += "Existing priority is ${input.currentPriority.name.lowercase()}"
        if (input.startMinute != null) { score += 8; reasons += "Has a scheduled start time"; if (input.endMinute != null) { score += 4; reasons += "Has a defined time window" } }
        val context = "${input.title} ${input.description} ${input.notes}".lowercase()
        if (listOf("urgent", "asap", "immediately", "critical", "deadline", "important", "فوری", "اضطراری", "مهم", "مهلت").any { context.contains(it) }) { score += 12; reasons += "Task text signals urgency or importance" }
        val priority = when { score >= 75 -> Priority.CRITICAL; score >= 50 -> Priority.HIGH; score >= 25 -> Priority.MEDIUM; else -> Priority.LOW }
        return PriorityRecommendation(priority, score.coerceAtMost(100), reasons.ifEmpty { listOf("No urgent deadline or time constraint detected") })
    }
    fun rankUnscheduled(items: List<Pair<Long, PriorityRecommendation>>): List<Long> = items.sortedWith(compareByDescending<Pair<Long, PriorityRecommendation>> { it.second.score }.thenBy { it.first }).map { it.first }
}