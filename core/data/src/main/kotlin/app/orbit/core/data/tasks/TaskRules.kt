package app.orbit.core.data.tasks

/** Regras determinísticas compartilhadas pela camada de apresentação e pelos testes. */
object TaskRules {
    fun normalizeTitle(title: String): String = title.trim()

    fun isValidTitle(title: String): Boolean = normalizeTitle(title).isNotEmpty()

    fun priorityRank(priority: String): Int = when (priority) {
        "URGENT" -> 0
        "HIGH" -> 1
        "NORMAL" -> 2
        "LOW" -> 3
        else -> 4
    }

    fun sortForDisplay(tasks: List<TaskEntity>): List<TaskEntity> =
        tasks.sortedWith(
            compareBy<TaskEntity> { it.isCompleted }
                .thenBy { it.dueAtEpochMillis == null }
                .thenBy { it.dueAtEpochMillis ?: Long.MAX_VALUE }
                .thenBy { priorityRank(it.priority) }
                .thenByDescending { it.createdAtEpochMillis },
        )
}
