package app.orbit.core.data.tasks

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Registro local de uma tarefa. dueAtEpochMillis é um instante absoluto; a UI o exibe no fuso local. */
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val dueAtEpochMillis: Long?,
    val priority: String,
    val isCompleted: Boolean,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
)
