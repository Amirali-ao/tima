package com.tima.app

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.tima.app.data.db.TimaDatabase
import com.tima.app.data.repository.PlanLineRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlanLineRepositoryInstrumentedTest {
    @Test
    fun workspacesAndHierarchicalNodesSurviveDatabaseReopen() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val name = "plan-line-reopen-test.db"
        context.deleteDatabase(name)
        try {
            var database = Room.databaseBuilder(context, TimaDatabase::class.java, name).build()
            var repository = PlanLineRepository(database)
            val firstWorkspace = repository.createWorkspace("Launch a project")
            val secondWorkspace = repository.createWorkspace("Learn a language")
            val root = repository.observeNodes(firstWorkspace).first().single()
            val secondRoot = repository.observeNodes(secondWorkspace).first().single()
            val research = repository.saveNode(null, firstWorkspace, root.id, "Research")
            val prototype = repository.saveNode(null, firstWorkspace, research, "Build prototype")
            repository.setCompleted(research, true)
            repository.renameWorkspace(secondWorkspace, "Study Spanish")
            assertEquals("Study Spanish", repository.observeWorkspaces().first().first { it.id == secondWorkspace }.title)
            assertEquals(1, repository.observeNodes(firstWorkspace).first().count { it.isCompleted })
            assertEquals(1, repository.observeNodes(secondWorkspace).first().size)
            assertTrue(secondRoot.isRoot)
            database.close()

            database = Room.databaseBuilder(context, TimaDatabase::class.java, name).build()
            repository = PlanLineRepository(database)
            val restored = repository.observeNodes(firstWorkspace).first()
            assertEquals(setOf(root.id, research, prototype), restored.map { it.id }.toSet())
            assertEquals(research, restored.first { it.id == prototype }.parentId)
            assertTrue(restored.first { it.id == research }.isCompleted)
            assertEquals(2, repository.observeWorkspaces().first().size)
            repository.deleteWorkspace(secondWorkspace)
            assertTrue(repository.observeWorkspaces().first().none { it.id == secondWorkspace })
            assertTrue(repository.observeNodes(secondWorkspace).first().isEmpty())
            database.close()
        } finally {
            context.deleteDatabase(name)
        }
    }

    @Test
    fun movingNodesRejectsCyclesAndDeletingParentRemovesItsSubtree() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, TimaDatabase::class.java).build()
        try {
            val repository = PlanLineRepository(database)
            val workspace = repository.createWorkspace("Goal")
            val root = repository.observeNodes(workspace).first().single()
            val parent = repository.saveNode(null, workspace, root.id, "Parent")
            val child = repository.saveNode(null, workspace, parent, "Child")
            val cycle = runCatching { repository.saveNode(parent, workspace, child, "Parent") }
            assertTrue(cycle.isFailure)
            repository.deleteNode(parent)
            val remaining = repository.observeNodes(workspace).first()
            assertFalse(remaining.any { it.id == parent || it.id == child })
            assertTrue(remaining.single().isRoot)
        } finally {
            database.close()
        }
    }
}
