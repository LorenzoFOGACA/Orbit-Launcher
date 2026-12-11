package app.orbit.core.data

import org.junit.Assert.assertEquals
import org.junit.Test

class FavoriteKeysTest {

    @Test
    fun `decode de valor nulo ou vazio resulta em lista vazia`() {
        assertEquals(emptyList<String>(), FavoriteKeys.decode(null))
        assertEquals(emptyList<String>(), FavoriteKeys.decode(""))
    }

    @Test
    fun `encode e decode preservam a ordem`() {
        val keys = listOf("b.app/B", "a.app/A", "c.app/C")
        assertEquals(keys, FavoriteKeys.decode(FavoriteKeys.encode(keys)))
    }

    @Test
    fun `decode descarta linhas em branco e duplicadas`() {
        assertEquals(listOf("a/A", "b/B"), FavoriteKeys.decode("a/A\n\nb/B\na/A"))
    }

    @Test
    fun `add acrescenta ao final e nao duplica`() {
        val once = FavoriteKeys.add(listOf("a/A"), "b/B")
        assertEquals(listOf("a/A", "b/B"), once)
        assertEquals(once, FavoriteKeys.add(once, "a/A"))
    }

    @Test
    fun `remove tira apenas a chave pedida`() {
        assertEquals(listOf("a/A", "c/C"), FavoriteKeys.remove(listOf("a/A", "b/B", "c/C"), "b/B"))
        assertEquals(listOf("a/A"), FavoriteKeys.remove(listOf("a/A"), "x/X"))
    }
}
