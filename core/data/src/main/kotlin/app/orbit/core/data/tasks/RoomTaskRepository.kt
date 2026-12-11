package app.orbit.core.data.tasks

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

@Singleton
class RoomTaskRepository @Inject constructor(
    private val dao: TaskDao,
) : TaskRepository {
    override fun observeAll(): Flow<List<TaskEntity>> = dao.observeAll()
    override fun observePending(): Flow<List<TaskEntity>> = dao.observePending()
    override suspend fun save(task: TaskEntity) = dao.upsert(task)
    override suspend fun setCompleted(id: String, completed: Boolean, updatedAt: Long) =
        dao.setCompleted(id, completed, updatedAt)
    override suspend fun delete(id: String) = dao.deleteById(id)
}
