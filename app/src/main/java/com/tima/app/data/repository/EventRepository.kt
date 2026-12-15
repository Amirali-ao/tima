package com.tima.app.data.repository

import com.tima.app.data.db.EventEntity
import com.tima.app.data.db.TimaDatabase
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/** Persistence boundary for planner entries. Event kind: 0 event, 1 note, 2 plan. */
class EventRepository(database: TimaDatabase) {
    private val events = database.eventDao()

    fun observeAll(): Flow<List<EventEntity>> = events.observeAll()

    suspend fun save(
        id: Long?,
        title: String,
        notes: String,
        date: LocalDate,
        kind: Int,
        startMinute: Int?,
        endMinute: Int?,
    ): Long {
        val cleanTitle = title.trim()
        require(cleanTitle.isNotEmpty()) { "A title is required." }
        require(kind in 0..2) { "Unknown planner entry type." }
        require(startMinute == null || startMinute in 0..1439) { "Start time is invalid." }
        require(endMinute == null || endMinute in 0..1439) { "End time is invalid." }
        require(endMinute == null || startMinute != null && endMinute > startMinute) {
            "End time must be after the start time."
        }
        val now = System.currentTimeMillis()
        val existing = id?.let { events.get(it) }
        val entry = EventEntity(
            id = existing?.id ?: 0,
            title = cleanTitle,
            notes = notes.trim(),
            dateEpochDay = date.toEpochDay(),
            endDateEpochDay = existing?.endDateEpochDay,
            startMinute = startMinute,
            endMinute = endMinute,
            kind = kind,
            repeatsYearly = existing?.repeatsYearly ?: false,
            createdAt = existing?.createdAt ?: now,
            updatedAt = now,
        )
        return if (existing == null) events.insert(entry) else {
            events.update(entry)
            existing.id
        }
    }

    suspend fun delete(id: Long) = events.delete(id)
}
