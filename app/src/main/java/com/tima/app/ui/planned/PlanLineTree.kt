package com.tima.app.ui.planned

import com.tima.app.data.db.PlanNodeEntity

/**
 * Converts the flat Room representation of a roadmap into a safe display order.
 *
 * This deliberately uses an explicit stack: user-created hierarchies have no practical
 * depth bound, so recursive traversal can overflow the Android main-thread stack.
 * Orphaned nodes and disconnected cycles are appended as recovery roots instead of
 * disappearing from the UI.
 */
data class PlanLineItem(val node: PlanNodeEntity, val depth: Int)

object PlanLineTree {
    fun flatten(nodes: List<PlanNodeEntity>): List<PlanLineItem> {
        if (nodes.isEmpty()) return emptyList()

        val byParent = HashMap<Long?, MutableList<PlanNodeEntity>>()
        nodes.forEach { node -> byParent.getOrPut(node.parentId) { mutableListOf() }.add(node) }
        byParent.values.forEach { children ->
            children.sortWith(compareBy<PlanNodeEntity> { it.sortOrder }.thenBy { it.id })
        }

        val result = ArrayList<PlanLineItem>(nodes.size)
        val visited = HashSet<Long>(nodes.size)
        val stack = ArrayDeque<PlanLineItem>()

        fun appendFrom(start: PlanNodeEntity, startDepth: Int) {
            if (!visited.add(start.id)) return
            stack.addLast(PlanLineItem(start, startDepth))
            while (stack.isNotEmpty()) {
                val item = stack.removeLast()
                result.add(item)
                val children = byParent[item.node.id].orEmpty()
                for (index in children.indices.reversed()) {
                    val child = children[index]
                    if (visited.add(child.id)) {
                        stack.addLast(PlanLineItem(child, item.depth + 1))
                    }
                }
            }
        }

        // Main goal and legitimate top-level nodes first.
        nodes.filter { it.isRoot || it.parentId == null }
            .sortedWith(compareByDescending<PlanNodeEntity> { it.isRoot }.thenBy { it.sortOrder }.thenBy { it.id })
            .forEach { appendFrom(it, 0) }

        // Preserve visibility of malformed/orphaned/cyclic components as recovery roots.
        nodes.sortedWith(compareBy<PlanNodeEntity> { it.sortOrder }.thenBy { it.id })
            .forEach { appendFrom(it, 0) }

        return result
    }

    /** Returns all descendants without recursion and terminates even for corrupt cycles. */
    fun descendantIds(nodes: List<PlanNodeEntity>, rootId: Long): Set<Long> {
        val byParent = HashMap<Long, MutableList<Long>>()
        nodes.forEach { node ->
            node.parentId?.let { parent -> byParent.getOrPut(parent) { mutableListOf() }.add(node.id) }
        }
        val visited = HashSet<Long>()
        val stack = ArrayDeque<Long>()
        stack.addLast(rootId)
        while (stack.isNotEmpty()) {
            val parent = stack.removeLast()
            byParent[parent].orEmpty().forEach { child ->
                if (visited.add(child)) stack.addLast(child)
            }
        }
        visited.remove(rootId)
        return visited
    }
}
