package com.example.todolist.data.room

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks WHERE (userId = :userId OR userId = '') AND isDeleted = 0 ORDER BY dueDate ASC")
    fun getActiveTasksAsc(userId: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE (userId = :userId OR userId = '') AND isDeleted = 0 ORDER BY dueDate DESC")
    fun getActiveTasksDesc(userId: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE (userId = :userId OR userId = '') AND isDeleted = 1")
    fun getDeletedTasks(userId: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    suspend fun getTaskById(id: String): TaskEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity)

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Query("UPDATE tasks SET isDeleted = 1 WHERE id = :id")
    suspend fun softDeleteTask(id: String)

    @Query("UPDATE tasks SET isDeleted = 0 WHERE id = :id")
    suspend fun restoreTask(id: String)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun hardDeleteTask(id: String)

    @Query("DELETE FROM tasks WHERE isDeleted = 1")
    suspend fun clearDeletedTasks()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<TaskEntity>)
}
