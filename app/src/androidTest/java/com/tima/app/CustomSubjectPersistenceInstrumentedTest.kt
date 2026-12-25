package com.tima.app

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.tima.app.data.db.TimaDatabase
import com.tima.app.data.repository.TaskRepository
import com.tima.app.platform.ReminderScheduler
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CustomSubjectPersistenceInstrumentedTest {
    @Test fun customSubjectSurvivesDatabaseReopen() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val databaseName = "custom-subject-persistence-test.db"
        context.deleteDatabase(databaseName)
        try {
            val first = Room.databaseBuilder(context, TimaDatabase::class.java, databaseName)
                .allowMainThreadQueries().build()
            val repository = TaskRepository(first, ReminderScheduler(context))
            val subjectId = repository.createCategory("Research", 0xFF2563EB.toInt())
            first.close()

            val reopened = Room.databaseBuilder(context, TimaDatabase::class.java, databaseName)
                .allowMainThreadQueries().build()
            try {
                val saved = reopened.categoryDao().observeAll().first().single { it.id == subjectId }
                assertEquals("Research", saved.name)
                assertEquals(null, saved.defaultKey)
            } finally {
                reopened.close()
            }
        } finally {
            context.deleteDatabase(databaseName)
        }
    }
}
