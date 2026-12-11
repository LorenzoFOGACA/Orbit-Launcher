package app.orbit.core.data.tasks

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskRulesTest {
    private fun task(
        id: String,
        due: Long? = null,
        priority: String = "NORMAL",
        completed: Boolean = false,
        created: Long = 1L,
    ) = TaskEntity(
        id = id,
        title = id,
        description = "",
        dueAtEpochMillis = due,
        priority = priority,
        isCompleted = completed,
        createdAtEpochMillis = created,
        updatedAtEpochMillis = created,
    )

    @Test
    fun `titulo e validado depois de remover espacos externos`() {
        assertTrue(TaskRules.isValidTitle("  Arrumar a estufa  "))
        assertFalse(TaskRules.isValidTitle("   "))
        assertEquals("Arrumar a estufa", TaskRules.normalizeTitle("  Arrumar a estufa  "))
    }

    @Test
    fun `prioridade ordena urgente antes de alta normal e baixa`() {
        val sorted = TaskRules.sortForDisplay(
            listOf(
                task("baixa", due = 100, priority = "LOW"),
                task("normal", due = 100, priority = "NORMAL"),
                task("urgente", due = 100, priority = "URGENT"),
                task("alta", due = 100, priority = "HIGH"),
            ),
        )
        assertEquals(listOf("urgente", "alta", "normal", "baixa"), sorted.map { it.id })
    }

    @Test
    fun `tarefas pendentes ficam antes das concluidas e datas definidas antes de datas vazias`() {
        val sorted = TaskRules.sortForDisplay(
            listOf(
                task("concluida", due = 10, completed = true),
                task("sem-data"),
                task("mais-tarde", due = 200),
                task("mais-cedo", due = 100),
            ),
        )
        assertEquals(listOf("mais-cedo", "mais-tarde", "sem-data", "concluida"), sorted.map { it.id })
    }

    @Test
    fun `tarefas com mesma prioridade e data mais recentes primeiro`() {
        val sorted = TaskRules.sortForDisplay(
            listOf(
                task("antiga", due = 100, created = 10),
                task("nova", due = 100, created = 20),
            ),
        )
        assertEquals(listOf("nova", "antiga"), sorted.map { it.id })
    }
}
