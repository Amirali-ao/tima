package com.tima.app.ui.planned

import com.tima.app.data.db.PlanNodeEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// Release regression coverage: hierarchy traversal must remain iterative at extreme depth.
class PlanLineTreeTest {
    private fun node(
        id: Long,
        parentId: Long?,
        root: Boolean = false,
        order: Int = 0,
    ) = PlanNodeEntity(
        id = id,
        workspaceId = 1,
        parentId = parentId,
        title = "Node $id",
        isRoot = root,
        sortOrder = order,
        createdAt = id,
        updatedAt = id,
    )

    @Test
    fun flattensOneHundredLevelsWithoutRecursiveCalls() {
        val nodes = (1L..101L).map { id -> node(id, if (id == 1L) null else id - 1, root = id == 1L) }

        val result = PlanLineTree.flatten(nodes)

        assertEquals(101, result.size)
        assertEquals(100, result.last().depth)
        assertEquals(101L, result.last().node.id)
    }

    @Test
    fun flattensTenThousandLevelsWithoutStackOverflow() {
        val nodes = (1L..10_001L).map { id -> node(id, if (id == 1L) null else id - 1, root = id == 1L) }
        val result = PlanLineTree.flatten(nodes)
        assertEquals(10_001, result.size)
        assertEquals(10_000, result.last().depth)
    }

    @Test
    fun handlesThousandsOfNodesAndKeepsEveryNodeVisible() {
        val nodes = buildList {
            add(node(1, null, root = true))
            for (id in 2L..5001L) add(node(id, 1, order = id.toInt()))
        }

        val result = PlanLineTree.flatten(nodes)

        assertEquals(5001, result.size)
        assertEquals(5001, result.map { it.node.id }.toSet().size)
        assertTrue(result.drop(1).all { it.depth == 1 })
    }

    @Test
    fun malformedOrphanedAndCyclicComponentsAreRenderedOnce() {
        val nodes = listOf(
            node(1, null, root = true),
            node(2, 1),
            node(3, 99), // missing parent
            node(4, 5),
            node(5, 4), // disconnected cycle
        )

        val result = PlanLineTree.flatten(nodes)

        assertEquals(nodes.size, result.size)
        assertEquals(nodes.size, result.map { it.node.id }.toSet().size)
    }

    @Test
    fun descendantLookupTerminatesForDeepTreesAndCycles() {
        val nodes = (1L..101L).map { id -> node(id, if (id == 1L) null else id - 1, root = id == 1L) } +
            listOf(node(102, 103), node(103, 102))

        val descendants = PlanLineTree.descendantIds(nodes, 1)

        assertEquals(100, descendants.size)
        assertTrue(101L in descendants)
        assertTrue(102L !in descendants)
    }
}
