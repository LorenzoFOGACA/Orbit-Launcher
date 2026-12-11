package app.orbit.core.data.tasks

/**
 * Agenda ou cancela um lembrete local para uma tarefa.
 *
 * A implementação Android fica no módulo app; a camada de apresentação depende
 * somente desta abstração para manter a arquitetura modular.
 */
interface TaskReminderScheduler {
    fun schedule(task: TaskEntity)
    fun cancel(taskId: String)
}
