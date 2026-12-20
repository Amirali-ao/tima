package com.tima.app.data.repository

import androidx.room.withTransaction
import com.tima.app.data.db.PlanNodeEntity
import com.tima.app.data.db.PlanWorkspaceEntity
import com.tima.app.data.db.TimaDatabase
import kotlinx.coroutines.flow.Flow

/** Persistent workspaces and their parent/child roadmap nodes. All mutations are serialized by Room transactions. */
class PlanLineRepository(private val database: TimaDatabase) {
    companion object { const val MAX_HIERARCHY_DEPTH = 128 }

    private val workspaces = database.planWorkspaceDao()
    private val nodes = database.planNodeDao()

    fun observeWorkspaces(): Flow<List<PlanWorkspaceEntity>> = workspaces.observeAll()
    fun observeNodes(workspaceId: Long): Flow<List<PlanNodeEntity>> = nodes.observeForWorkspace(workspaceId)

    suspend fun createWorkspace(title: String): Long = database.withTransaction {
        val clean = title.trim().ifBlank { "New plan" }.take(80)
        val now = System.currentTimeMillis()
        val workspaceId = workspaces.insert(PlanWorkspaceEntity(title = clean, createdAt = now, updatedAt = now))
        nodes.insert(PlanNodeEntity(workspaceId = workspaceId, title = clean, isRoot = true, createdAt = now, updatedAt = now))
        workspaceId
    }

    suspend fun renameWorkspace(id: Long, title: String) = database.withTransaction {
        val clean = title.trim()
        require(clean.isNotEmpty()) { "A workspace name is required." }
        workspaces.rename(id, clean.take(80), System.currentTimeMillis())
        nodes.renameRoot(id, clean.take(100), System.currentTimeMillis())
    }

    suspend fun deleteWorkspace(id: Long) = database.withTransaction {
        val workspaceNodes = nodes.getForWorkspace(id)
        workspaceNodes.forEach { nodes.detachChildren(it.id) }
        workspaceNodes.forEach { nodes.delete(it.id) }
        workspaces.delete(id)
    }

    suspend fun saveNode(id: Long?, workspaceId: Long, parentId: Long?, title: String): Long = database.withTransaction {
        val clean = title.trim()
        require(clean.isNotEmpty()) { "A milestone name is required." }
        require(workspaces.get(workspaceId) != null) { "Workspace no longer exists." }
        val now = System.currentTimeMillis()
        if (id == null) {
            if (parentId != null) require(nodes.get(parentId)?.workspaceId == workspaceId) { "Parent belongs to another workspace." }
            require(parentDepth(workspaceId, parentId) <= MAX_HIERARCHY_DEPTH) { "This milestone would exceed the maximum nesting depth of $MAX_HIERARCHY_DEPTH." }
            val order = nodes.maxOrder(workspaceId, parentId) + 1
            nodes.insert(PlanNodeEntity(workspaceId = workspaceId, parentId = parentId, title = clean.take(100), sortOrder = order, createdAt = now, updatedAt = now))
        } else {
            val existing = nodes.get(id) ?: error("Milestone no longer exists.")
            require(existing.workspaceId == workspaceId) { "Milestone belongs to another workspace." }
            require(!existing.isRoot) { "Use the workspace name to rename the main goal." }
            if (parentId != null) {
                val parent = nodes.get(parentId) ?: error("Parent no longer exists.")
                require(parent.workspaceId == workspaceId) { "Parent belongs to another workspace." }
                require(parentId != id) { "A milestone cannot be its own parent." }
                // Validate the entire ancestor chain defensively. A pre-existing malformed
                // cycle must not trap a move operation in an infinite loop.
                require(parentDepth(workspaceId, parentId) <= MAX_HIERARCHY_DEPTH) { "This milestone would exceed the maximum nesting depth of $MAX_HIERARCHY_DEPTH." }
                var cursor: Long? = parentId
                val visitedAncestors = HashSet<Long>()
                while (cursor != null) {
                    require(cursor != id) { "Moving this milestone would create a cycle." }
                    require(visitedAncestors.add(cursor)) { "The existing parent hierarchy contains a cycle." }
                    cursor = nodes.get(cursor)?.parentId
                }
            }
            val resultingDepth = parentDepth(workspaceId, parentId) + subtreeHeight(workspaceId, id)
            require(resultingDepth <= MAX_HIERARCHY_DEPTH) { "Moving this milestone would exceed the maximum nesting depth of $MAX_HIERARCHY_DEPTH." }
            nodes.update(existing.copy(parentId = parentId, title = clean.take(100), updatedAt = now))
            id
        }
    }

    private suspend fun subtreeHeight(workspaceId: Long, rootId: Long): Int {
        val workspaceNodes = nodes.getForWorkspace(workspaceId)
        val children = workspaceNodes.groupBy { it.parentId }
        var maximum = 0
        val visited = HashSet<Long>()
        val stack = ArrayDeque<Pair<Long, Int>>()
        stack.addLast(rootId to 0)
        while (stack.isNotEmpty()) {
            val (id, depth) = stack.removeLast()
            require(visited.add(id)) { "The existing child hierarchy contains a cycle." }
            maximum = maxOf(maximum, depth)
            children[id].orEmpty().forEach { child -> stack.addLast(child.id to depth + 1) }
        }
        return maximum
    }

    private suspend fun parentDepth(workspaceId: Long, parentId: Long?): Int {
        var depth = 0
        var cursor = parentId
        val visited = HashSet<Long>()
        while (cursor != null) {
            require(visited.add(cursor)) { "The existing parent hierarchy contains a cycle." }
            val parent = nodes.get(cursor) ?: error("Parent no longer exists.")
            require(parent.workspaceId == workspaceId) { "Parent belongs to another workspace." }
            depth++
            cursor = parent.parentId
        }
        return depth
    }

    suspend fun setCompleted(id: Long, completed: Boolean) {
        nodes.setCompleted(id, completed, System.currentTimeMillis())
    }

    private suspend fun subtreeIds(workspaceId: Long, rootId: Long): List<Long> {
        val children = nodes.getForWorkspace(workspaceId).groupBy { it.parentId }
        val visited = LinkedHashSet<Long>()
        val stack = ArrayDeque<Long>()
        stack.addLast(rootId)
        while (stack.isNotEmpty()) {
            val current = stack.removeLast()
            if (visited.add(current)) children[current].orEmpty().forEach { stack.addLast(it.id) }
        }
        return visited.toList()
    }

    suspend fun deleteNode(id: Long) = database.withTransaction {
        val node = nodes.get(id) ?: return@withTransaction
        require(!node.isRoot) { "The main goal cannot be deleted independently." }
        val subtree = subtreeIds(node.workspaceId, id)
        subtree.forEach { nodes.detachChildren(it) }
        subtree.forEach { nodes.delete(it) }
    }
}
