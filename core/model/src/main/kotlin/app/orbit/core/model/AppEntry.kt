package app.orbit.core.model

/** Um app lançável instalado no aparelho (uma activity de entrada). */
data class AppEntry(
    val packageName: String,
    val className: String,
    val label: String,
) {
    /** Identidade estável, usada para favoritos e chaves de lista. */
    val key: String get() = "$packageName/$className"
}
