package com.tima.app

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivityResultRegistryOwner
import android.content.res.Configuration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.ViewModelStore
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.tima.app.data.db.TimaDatabase
import com.tima.app.data.repository.AlarmRepository
import com.tima.app.data.repository.TaskRepository
import com.tima.app.data.repository.PlanLineRepository
import com.tima.app.domain.model.CalendarType
import com.tima.app.platform.AlarmScheduler
import com.tima.app.platform.ReminderScheduler
import com.tima.app.ui.tasks.TasksScreen
import com.tima.app.ui.planned.PlanLineScreen
import com.tima.app.ui.planned.PlanLineViewModel
import com.tima.app.ui.tasks.TasksViewModel
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import java.util.concurrent.atomic.AtomicBoolean
import java.util.Locale

@RunWith(AndroidJUnit4::class)
class PlanLineTasksUiInstrumentedTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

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

            val planLineRepository = PlanLineRepository(database)
            val workspaceId = runBlocking { planLineRepository.createWorkspace("Project roadmap") }
            val rootId = runBlocking { planLineRepository.observeNodes(workspaceId).first().single().id }
            val researchId = runBlocking { planLineRepository.saveNode(null, workspaceId, rootId, "Research") }
            runBlocking { planLineRepository.saveNode(null, workspaceId, researchId, "Build prototype") }
            val planLineViewModel = PlanLineViewModel(planLineRepository)
            viewModelStore.put("planLine", planLineViewModel)

            composeRule.setContent {
                var showingPlanLine by remember { mutableStateOf(false) }
                MaterialTheme {
                    if (showingPlanLine) {
                        PlanLineScreen(planLineViewModel, onBack = { showingPlanLine = false })
                    } else {
                        TasksScreen(
                            viewModel = viewModel,
                            calendarType = CalendarType.GREGORIAN,
                            onBackHome = {},
                            onOpenPlanLine = { showingPlanLine = true },
                        )
                    }
                }
            }

            composeRule.onNodeWithText("Daily timeline").assertExists().performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithText("Plan Line").assertExists().performScrollTo().assertIsDisplayed().performClick()
            composeRule.waitUntil(10_000) {
                composeRule.onAllNodesWithText("Project roadmap").fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithText("Plan Line").assertIsDisplayed()
            composeRule.onAllNodesWithText("Project roadmap")[0].assertIsDisplayed()
            composeRule.onNodeWithText("Research").assertExists().performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithText("Build prototype").assertExists().performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithContentDescription("Tasks").assertIsDisplayed().performClick()
            composeRule.onNodeWithText("Daily timeline").assertExists().performScrollTo().assertIsDisplayed()
        } finally {
            composeRule.waitForIdle()
            viewModelStore.clear()
            database.close()
        }
    }

    @Test fun tasksScreenRendersInDarkThemeAndRtlLayout() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val persianConfiguration = Configuration(context.resources.configuration).apply {
            setLocale(Locale.forLanguageTag("fa"))
            setLayoutDirection(Locale.forLanguageTag("fa"))
        }
        val persianContext = context.createConfigurationContext(persianConfiguration)
        val database = Room.inMemoryDatabaseBuilder(context, TimaDatabase::class.java)
            .allowMainThreadQueries().build()
        val viewModelStore = ViewModelStore()
        try {
            val taskRepository = TaskRepository(database, ReminderScheduler(context))
            runBlocking { taskRepository.ensureDefaultCategories() }
            val viewModel = TasksViewModel(taskRepository, AlarmRepository(database, AlarmScheduler(context)))
            viewModelStore.put("tasks", viewModel)
            composeRule.setContent {
                CompositionLocalProvider(
                    LocalActivityResultRegistryOwner provides composeRule.activity,
                    LocalContext provides persianContext,
                    LocalConfiguration provides persianConfiguration,
                    LocalLayoutDirection provides LayoutDirection.Rtl,
                ) {
                    MaterialTheme(colorScheme = darkColorScheme()) {
                        TasksScreen(viewModel, CalendarType.PERSIAN, onBackHome = {}, onOpenPlanLine = {})
                    }
                }
            }
            val persianPlanLine = composeRule.onNodeWithText("مسیر برنامه").assertExists()
            persianPlanLine.performScrollTo().assertIsDisplayed()
            val persianTimeline = composeRule.onNodeWithText("برنامه روزانه").assertExists()
            persianTimeline.performScrollTo().assertIsDisplayed()
        } finally {
            composeRule.waitForIdle()
            viewModelStore.clear()
            database.close()
        }
    }

    @Test fun planLineShowsSavedWorkspacesAndNestedMilestonesAndReturnsToTasksInPersianRtl() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val persianConfiguration = Configuration(context.resources.configuration).apply {
            setLocale(Locale.forLanguageTag("fa"))
            setLayoutDirection(Locale.forLanguageTag("fa"))
        }
        val persianContext = context.createConfigurationContext(persianConfiguration)
        val database = Room.inMemoryDatabaseBuilder(context, TimaDatabase::class.java)
            .allowMainThreadQueries().build()
        val viewModelStore = ViewModelStore()
        val returnedToTasks = AtomicBoolean(false)
        try {
            val repository = PlanLineRepository(database)
            val workspaceId = runBlocking { repository.createWorkspace("Project roadmap") }
            val rootId = runBlocking { repository.observeNodes(workspaceId).first().single().id }
            val researchId = runBlocking { repository.saveNode(null, workspaceId, rootId, "Research") }
            runBlocking { repository.saveNode(null, workspaceId, researchId, "Build prototype") }
            val planLineViewModel = PlanLineViewModel(repository)
            viewModelStore.put("planLine", planLineViewModel)

            composeRule.setContent {
                CompositionLocalProvider(
                    LocalContext provides persianContext,
                    LocalConfiguration provides persianConfiguration,
                    LocalLayoutDirection provides LayoutDirection.Rtl,
                ) {
                    MaterialTheme(colorScheme = darkColorScheme()) {
                        PlanLineScreen(planLineViewModel, onBack = { returnedToTasks.set(true) })
                    }
                }
            }

            composeRule.waitUntil(10_000) {
                composeRule.onAllNodesWithText("Project roadmap").fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithText("مسیر برنامه").assertIsDisplayed()
            composeRule.onAllNodesWithText("Project roadmap")[0].assertIsDisplayed()
            composeRule.onNodeWithText("Research").assertExists().performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithText("Build prototype").assertExists().performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithContentDescription("کارها").assertIsDisplayed().performClick()
            assertTrue(returnedToTasks.get())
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
            assertTrue(composeRule.onAllNodesWithText("Plan Line").fetchSemanticsNodes().size == 1)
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
