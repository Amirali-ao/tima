package com.tima.app.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PlanWorkspaceDao {
    @Query("SELECT * FROM plan_workspaces ORDER BY updatedAt DESC, id")
    fun observeAll(): Flow<List<PlanWorkspaceEntity>>
    @Query("SELECT * FROM plan_workspaces WHERE id = :id")
    suspend fun get(id: Long): PlanWorkspaceEntity?
    @Insert
    suspend fun insert(workspace: PlanWorkspaceEntity): Long
    @Query("UPDATE plan_workspaces SET title = :title, updatedAt = :now WHERE id = :id")
    suspend fun rename(id: Long, title: String, now: Long)
    @Query("DELETE FROM plan_workspaces WHERE id = :id")
    suspend fun delete(id: Long)
}

@Dao
interface PlanNodeDao {
    @Query("SELECT * FROM plan_nodes WHERE workspaceId = :workspaceId ORDER BY isRoot DESC, sortOrder, id")
    fun observeForWorkspace(workspaceId: Long): Flow<List<PlanNodeEntity>>
    @Query("SELECT * FROM plan_nodes WHERE id = :id")
    suspend fun get(id: Long): PlanNodeEntity?
    @Query("SELECT * FROM plan_nodes WHERE workspaceId = :workspaceId")
    suspend fun getForWorkspace(workspaceId: Long): List<PlanNodeEntity>
    @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM plan_nodes WHERE workspaceId = :workspaceId AND ((parentId IS NULL AND :parentId IS NULL) OR parentId = :parentId)")
    suspend fun maxOrder(workspaceId: Long, parentId: Long?): Int
    @Insert
    suspend fun insert(node: PlanNodeEntity): Long
    @Update
    suspend fun update(node: PlanNodeEntity)
    @Query("UPDATE plan_nodes SET title = :title, updatedAt = :now WHERE workspaceId = :workspaceId AND isRoot = 1")
    suspend fun renameRoot(workspaceId: Long, title: String, now: Long)
    @Query("UPDATE plan_nodes SET isCompleted = :completed, updatedAt = :now WHERE id = :id")
    suspend fun setCompleted(id: Long, completed: Boolean, now: Long)
    @Query("UPDATE plan_nodes SET parentId = NULL WHERE parentId = :id")
    suspend fun detachChildren(id: Long)
    @Query("DELETE FROM plan_nodes WHERE id = :id")
    suspend fun delete(id: Long)
}
