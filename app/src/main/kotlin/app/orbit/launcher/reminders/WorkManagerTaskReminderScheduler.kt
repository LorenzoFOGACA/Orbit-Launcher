package app.orbit.launcher.reminders

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import app.orbit.core.data.tasks.TaskEntity
import app.orbit.core.data.tasks.TaskReminderScheduler
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkManagerTaskReminderScheduler @Inject constructor(
    @ApplicationContext context: Context,
) : TaskReminderScheduler {

    private val workManager = WorkManager.getInstance(context)

    override fun schedule(task: TaskEntity) {
        val dueAt = task.dueAtEpochMillis
        val uniqueName = workName(task.id)

        // Só lembramos tarefas pendentes com prazo futuro.
        if (task.isCompleted || dueAt == null || dueAt <= System.currentTimeMillis()) {
            cancel(task.id)
            return
        }

        val input = Data.Builder()
            .putString(TaskReminderWorker.KEY_TASK_ID, task.id)
            .putString(TaskReminderWorker.KEY_TITLE, task.title)
            .putLong(TaskReminderWorker.KEY_DUE_AT, dueAt)
            .build()

        val delayMillis = (dueAt - System.currentTimeMillis()).coerceAtLeast(0L)
        val request = OneTimeWorkRequestBuilder<TaskReminderWorker>()
            .setInputData(input)
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .addTag(TaskReminderWorker.TAG)
            .build()

        workManager.enqueueUniqueWork(uniqueName, ExistingWorkPolicy.REPLACE, request)
    }

    override fun cancel(taskId: String) {
        workManager.cancelUniqueWork(workName(taskId))
    }

    private fun workName(taskId: String) = "orbit-task-reminder-$taskId"
}
