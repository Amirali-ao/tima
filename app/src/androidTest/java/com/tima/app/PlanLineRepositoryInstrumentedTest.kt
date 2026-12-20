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
    fun hierarchyDepthIsBoundedWithoutLosingExistingNodes() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, TimaDatabase::class.java).build()
        try {
            val repository = PlanLineRepository(database)
            val workspace = repository.createWorkspace("Depth guard")
            var parent = repository.observeNodes(workspace).first().single().id
            repeat(PlanLineRepository.MAX_HIERARCHY_DEPTH) { index ->
                parent = repository.saveNode(null, workspace, parent, "Level ${index + 1}")
            }
            val before = repository.observeNodes(workspace).first()
            assertEquals(PlanLineRepository.MAX_HIERARCHY_DEPTH + 1, before.size)
            assertTrue(runCatching {
                repository.saveNode(null, workspace, parent, "Beyond safe depth")
            }.isFailure)
            assertEquals(before.size, repository.observeNodes(workspace).first().size)
        } finally {
            database.close()
        }
    }

    @Test
    fun deletingLegacyHierarchyBeyondSqliteCascadeLimitIsSafe() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, TimaDatabase::class.java).build()
        try {
            val repository = PlanLineRepository(database)
            val workspace = repository.createWorkspace("Legacy deep tree")
            val root = repository.observeNodes(workspace).first().single()
            var parent = root.id
            var firstChild = 0L
            repeat(1_100) { index ->
                val id = database.planNodeDao().insert(
                    com.tima.app.data.db.PlanNodeEntity(
                        workspaceId = workspace,
                        parentId = parent,
                        title = "Legacy level " + (index + 1),
                        createdAt = index.toLong(),
                        updatedAt = index.toLong(),
                    ),
                )
                if (index == 0) firstChild = id
                parent = id
            }
            repository.deleteNode(firstChild)
            assertEquals(listOf(root.id), database.planNodeDao().getForWorkspace(workspace).map { it.id })
        } finally {
            database.close()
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
    @Test
    fun hundredLevelsAndThousandsOfNodesSurviveRestartAndRemainMutable() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val name = "plan-line-deep-regression-test.db"
        context.deleteDatabase(name)
        var database = Room.databaseBuilder(context, TimaDatabase::class.java, name).build()
        try {
            var repository = PlanLineRepository(database)
            val workspace = repository.createWorkspace("Deep goal")
            val root = repository.observeNodes(workspace).first().single().id
            var parent = root
            val chain = mutableListOf<Long>()
            repeat(100) { index ->
                parent = repository.saveNode(null, workspace, parent, "Depth ${index + 1}")
                chain += parent
            }
            repeat(2_000) { index ->
                repository.saveNode(null, workspace, root, "Sibling $index")
            }
            assertEquals(2_101, repository.observeNodes(workspace).first().size)

            val deepest = chain.last()
            repository.setCompleted(deepest, true)
            repository.saveNode(deepest, workspace, chain[48], "Edited deepest milestone")
            assertEquals("Edited deepest milestone", database.planNodeDao().get(deepest)?.title)
            assertTrue(runCatching {
                repository.saveNode(chain[48], workspace, deepest, "Invalid cycle")
            }.isFailure)

            database.close()
            database = Room.databaseBuilder(context, TimaDatabase::class.java, name).build()
            repository = PlanLineRepository(database)
            val restored = repository.observeNodes(workspace).first()
            assertEquals(2_101, restored.size)
            assertTrue(restored.any { it.id == deepest && it.isCompleted && it.title == "Edited deepest milestone" })

            repository.deleteNode(deepest)
            val afterDelete = repository.observeNodes(workspace).first()
            assertEquals(2_100, afterDelete.size)
            assertFalse(afterDelete.any { it.id == deepest })
            assertTrue(afterDelete.any { it.id == chain[97] })
        } finally {
            database.close()
            context.deleteDatabase(name)
        }
    }

}
