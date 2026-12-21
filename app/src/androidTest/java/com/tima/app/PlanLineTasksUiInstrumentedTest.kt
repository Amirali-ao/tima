package com.tima.app

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.ViewModelStore
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.tima.app.data.db.TimaDatabase
import com.tima.app.data.repository.AlarmRepository
import com.tima.app.data.repository.TaskRepository
import com.tima.app.domain.model.CalendarType
import com.tima.app.platform.AlarmScheduler
import com.tima.app.platform.ReminderScheduler
import com.tima.app.ui.tasks.TasksScreen
import com.tima.app.ui.tasks.TasksViewModel
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlinx.coroutines.runBlocking
import java.util.concurrent.atomic.AtomicBoolean

@RunWith(AndroidJUnit4::class)
class PlanLineTasksUiInstrumentedTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test fun planLineButtonIsVisibleAboveDailyTimelineAndOpensFullSection() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, TimaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val viewModelStore = ViewModelStore()
        try {
            val taskRepository = TaskRepository(database, ReminderScheduler(context))
            runBlocking { taskRepository.ensureDefaultCategories() }
            val alarmRepository = AlarmRepository(database, AlarmScheduler(context))
            val viewModel = TasksViewModel(taskRepository, alarmRepository)
            viewModelStore.put("tasks", viewModel)
            val openedPlanLine = AtomicBoolean(false)

            composeRule.setContent {
                MaterialTheme {
                    TasksScreen(
                        viewModel = viewModel,
                        calendarType = CalendarType.GREGORIAN,
                        onBackHome = {},
                        onOpenPlanLine = { openedPlanLine.set(true) },
                    )
                }
            }

            composeRule.onNodeWithText("Daily timeline").assertIsDisplayed()
            composeRule.onNodeWithText("Plan Line").assertExists().performClick()
            assertTrue(openedPlanLine.get())
        } finally {
            composeRule.waitForIdle()
            viewModelStore.clear()
            database.close()
        }
    }

    @Test fun tasksScreenRendersInDarkThemeAndRtlLayout() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, TimaDatabase::class.java)
            .allowMainThreadQueries().build()
        val viewModelStore = ViewModelStore()
        try {
            val taskRepository = TaskRepository(database, ReminderScheduler(context))
            runBlocking { taskRepository.ensureDefaultCategories() }
            val viewModel = TasksViewModel(taskRepository, AlarmRepository(database, AlarmScheduler(context)))
            viewModelStore.put("tasks", viewModel)
            composeRule.setContent {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    MaterialTheme(colorScheme = darkColorScheme()) {
                        TasksScreen(viewModel, CalendarType.PERSIAN, onBackHome = {}, onOpenPlanLine = {})
                    }
                }
            }
            composeRule.onNodeWithText("Plan Line").assertExists()
            composeRule.onNodeWithText("Daily timeline").assertExists()
        } finally {
            composeRule.waitForIdle()
            viewModelStore.clear()
            database.close()
        }
    }

    @Test fun newTaskDialogShowsLiveLimitsAndCustomSubjectEntry() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, TimaDatabase::class.java)
            .allowMainThreadQueries().build()
        val viewModelStore = ViewModelStore()
        try {
            val taskRepository = TaskRepository(database, ReminderScheduler(context))
            runBlocking { taskRepository.ensureDefaultCategories() }
            val viewModel = TasksViewModel(taskRepository, AlarmRepository(database, AlarmScheduler(context)))
            viewModelStore.put("tasks", viewModel)
            composeRule.setContent {
                MaterialTheme {
                    TasksScreen(
                        viewModel = viewModel,
                        calendarType = CalendarType.GREGORIAN,
                        initiallyOpenEditor = true,
                        onOpenPlanLine = {},
                    )
                }
            }
            composeRule.onNodeWithText("0/1200").assertExists()
            composeRule.onNodeWithText("0/20000").assertExists()
            composeRule.onNodeWithContentDescription("Add custom subject").performClick()
            composeRule.onNodeWithText("Subject name").assertExists()
        } finally {
            composeRule.waitForIdle()
            viewModelStore.clear()
            database.close()
        }
    }
}
