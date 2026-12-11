package app.orbit.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.orbit.core.common.time.TimeSource
import app.orbit.core.data.AppLauncher
import app.orbit.core.data.FavoritesRepository
import app.orbit.core.data.InstalledAppsRepository
import app.orbit.core.model.AppEntry
import app.orbit.core.data.tasks.TaskEntity
import app.orbit.core.data.tasks.TaskRepository
import app.orbit.core.data.tasks.TaskReminderScheduler
import app.orbit.core.data.tasks.TaskRules
import java.util.UUID
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class HomeViewModel @Inject constructor(
    timeSource: TimeSource,
    installedApps: InstalledAppsRepository,
    private val favorites: FavoritesRepository,
    private val appLauncher: AppLauncher,
    private val taskRepository: TaskRepository,
    private val reminderScheduler: TaskReminderScheduler,
) : ViewModel() {

    /** Horário atual, atualizado a cada minuto enquanto a tela está visível. */
    val now: StateFlow<ZonedDateTime> = minuteTicks(timeSource).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
        initialValue = timeSource.now().truncatedTo(ChronoUnit.MINUTES),
    )

    /** Favoritos instalados, na ordem em que foram fixados. Favoritos desinstalados ficam ocultos. */
    val favoriteApps: StateFlow<List<AppEntry>> = combine(
        installedApps.apps,
        favorites.favoriteKeys,
    ) { apps, keys ->
        val byKey = apps.associateBy { it.key }
        keys.mapNotNull { byKey[it] }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
        initialValue = emptyList(),
    )


    val tasks: StateFlow<List<TaskEntity>> = taskRepository.observeAll()
        .map(TaskRules::sortForDisplay)
        .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
        initialValue = emptyList(),
    )

    fun saveTask(
        id: String?,
        title: String,
        description: String,
        dueAtEpochMillis: Long?,
        priority: String,
    ) {
        val cleanTitle = TaskRules.normalizeTitle(title)
        if (!TaskRules.isValidTitle(cleanTitle)) return
        viewModelScope.launch {
            val nowMillis = System.currentTimeMillis()
            val previous = id?.let { taskId -> tasks.value.firstOrNull { it.id == taskId } }
            val task = TaskEntity(
                id = id ?: UUID.randomUUID().toString(),
                title = cleanTitle,
                description = description.trim(),
                dueAtEpochMillis = dueAtEpochMillis,
                priority = priority,
                isCompleted = previous?.isCompleted ?: false,
                createdAtEpochMillis = previous?.createdAtEpochMillis ?: nowMillis,
                updatedAtEpochMillis = nowMillis,
            )
            taskRepository.save(task)
            reminderScheduler.schedule(task)
        }
    }

    fun setTaskCompleted(task: TaskEntity, completed: Boolean) {
        viewModelScope.launch {
            val updatedAt = System.currentTimeMillis()
            taskRepository.setCompleted(task.id, completed, updatedAt)
            if (completed) {
                reminderScheduler.cancel(task.id)
            } else {
                reminderScheduler.schedule(task.copy(isCompleted = false, updatedAtEpochMillis = updatedAt))
            }
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            taskRepository.delete(task.id)
            reminderScheduler.cancel(task.id)
        }
    }

    fun launch(app: AppEntry): Boolean = appLauncher.launch(app)

    fun openAppInfo(app: AppEntry): Boolean = appLauncher.openAppInfo(app)

    fun removeFavorite(app: AppEntry) {
        viewModelScope.launch { favorites.remove(app.key) }
    }
}
