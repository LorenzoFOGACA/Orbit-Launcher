package app.orbit.feature.drawer

import app.orbit.core.model.AppEntry
import org.junit.Assert.assertEquals
import org.junit.Test

class AppSearchTest {

    private fun app(label: String, pkg: String = "com.example.${label.lowercase().filter { it.isLetter() }}") =
        AppEntry(packageName = pkg, className = "$pkg.Main", label = label)

    private val camera = app("Câmera")
    private val calendar = app("Calendário")
    private val clock = app("Relógio")
    private val photos = app("Google Fotos", "com.google.photos")
    private val maps = app("Mapas", "com.google.maps")
    private val all = listOf(calendar, camera, maps, photos, clock)

    @Test
    fun `consulta vazia devolve a lista original`() {
        assertEquals(all, searchApps(all, ""))
        assertEquals(all, searchApps(all, "   "))
    }

    @Test
    fun `ignora acentos e maiusculas`() {
        assertEquals(listOf(camera), searchApps(all, "CAMERA"))
        assertEquals(listOf(clock), searchApps(all, "relogio"))
    }

    @Test
    fun `prefixo do nome vem antes de inicio de palavra`() {
        // "fotos" começa uma palavra em "Google Fotos"; nenhum outro app corresponde.
        assertEquals(listOf(photos), searchApps(all, "fotos"))
        // "ca" é prefixo de Calendário e Câmera, mantendo a ordem alfabética recebida.
        assertEquals(listOf(calendar, camera), searchApps(all, "ca"))
    }

    @Test
    fun `inicio do nome vem antes de trecho no meio`() {
        val sound = app("Som")
        val casino = app("Casino Royale")
        val gasoline = app("Preço da Gasolina")
        val result = searchApps(listOf(gasoline, casino, sound), "so")
        assertEquals(listOf(sound, gasoline), result)
        assertEquals(listOf(casino), searchApps(listOf(gasoline, casino, sound), "casi"))
    }

    @Test
    fun `pacote so entra quando o nome nao corresponde e fica por ultimo`() {
        val result = searchApps(all, "google")
        // "Google Fotos" casa pelo nome (rank 0); "Mapas" só pelo pacote (rank 3).
        assertEquals(listOf(photos, maps), result)
    }

    @Test
    fun `sem correspondencia devolve lista vazia`() {
        assertEquals(emptyList<AppEntry>(), searchApps(all, "zzz"))
    }

    @Test
    fun `normalize remove acentos`() {
        assertEquals("calendario", normalize("  Calendário "))
    }
}
