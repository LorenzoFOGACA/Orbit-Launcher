package app.orbit.core.data

/** Regras puras da lista de favoritos (sem Android), para serem testáveis. */
internal object FavoriteKeys {
    private const val SEPARATOR = "\n"

    fun decode(raw: String?): List<String> =
        raw?.split(SEPARATOR)?.filter { it.isNotBlank() }?.distinct().orEmpty()

    fun encode(keys: List<String>): String = keys.joinToString(SEPARATOR)

    fun add(keys: List<String>, key: String): List<String> =
        if (key in keys) keys else keys + key

    fun remove(keys: List<String>, key: String): List<String> = keys.filterNot { it == key }
}
