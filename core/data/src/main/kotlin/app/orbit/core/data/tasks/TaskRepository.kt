package app.orbit.core.data.tasks

import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun observeAll(): Flow<List<TaskEntity>>
    fun observePending(): Flow<List<TaskEntity>>
    suspend fun save(task: TaskEntity)
    suspend fun setCompleted(id: String, completed: Boolean, updatedAt: Long)
    suspend fun delete(id: String)
}
