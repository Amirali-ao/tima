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
    ): Long {
        val cleanTitle = title.trim()
        require(cleanTitle.isNotEmpty()) { "A title is required." }
        require(kind in 0..2) { "Unknown planner entry type." }
        val now = System.currentTimeMillis()
        val existing = id?.let { events.get(it) }
        val entry = EventEntity(
            id = existing?.id ?: 0,
            title = cleanTitle,
            notes = notes.trim(),
            dateEpochDay = date.toEpochDay(),
            endDateEpochDay = existing?.endDateEpochDay,
            startMinute = existing?.startMinute,
            endMinute = existing?.endMinute,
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
