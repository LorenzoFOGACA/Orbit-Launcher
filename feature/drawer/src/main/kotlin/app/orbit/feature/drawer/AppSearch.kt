package app.orbit.feature.drawer

import app.orbit.core.model.AppEntry
import java.text.Normalizer

private val DiacriticMarks = Regex("\\p{Mn}+")
private val WordSeparators = Regex("[^\\p{L}\\p{N}]+")

/** Minúsculas, sem acentos e sem espaços nas pontas: "Câmera" → "camera". */
internal fun normalize(text: String): String =
    Normalizer.normalize(text, Normalizer.Form.NFD)
        .replace(DiacriticMarks, "")
        .lowercase()
        .trim()

/**
 * Filtra e ordena apps pela consulta, ignorando acentos e maiúsculas.
 * Ordem de relevância: começa com a consulta, uma palavra começa com ela,
 * contém no nome, contém no pacote. Dentro de cada grupo, mantém a ordem alfabética recebida.
 * Consulta vazia devolve a lista original.
 */
internal fun searchApps(apps: List<AppEntry>, query: String): List<AppEntry> {
    val q = normalize(query)
    if (q.isEmpty()) return apps

    return apps
        .mapNotNull { app ->
            val label = normalize(app.label)
            val rank = when {
                label.startsWith(q) -> 0
                label.split(WordSeparators).any { it.startsWith(q) } -> 1
                label.contains(q) -> 2
                app.packageName.lowercase().contains(q) -> 3
                else -> return@mapNotNull null
            }
            rank to app
        }
        .sortedBy { it.first } // estável: preserva a ordem alfabética dentro do grupo
        .map { it.second }
}
