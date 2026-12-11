package app.orbit.feature.home

import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class ClockTest {

    private val zone = ZoneId.of("America/Sao_Paulo")
    private val ptBr: Locale = Locale.forLanguageTag("pt-BR")

    private fun at(hour: Int, minute: Int, second: Int, nano: Int = 0): ZonedDateTime =
        ZonedDateTime.of(2026, 12, 11, hour, minute, second, nano, zone)

    @Test
    fun `millisUntilNextMinute no meio do minuto`() {
        assertEquals(30_000L, millisUntilNextMinute(at(10, 15, 30)))
    }

    @Test
    fun `millisUntilNextMinute no inicio exato do minuto espera um minuto inteiro`() {
        assertEquals(60_000L, millisUntilNextMinute(at(10, 15, 0)))
    }

    @Test
    fun `millisUntilNextMinute considera fracao de segundo`() {
        assertEquals(500L, millisUntilNextMinute(at(10, 15, 59, 500_000_000)))
    }

    @Test
    fun `formatTime em 24 horas`() {
        assertEquals("08:05", formatTime(at(8, 5, 0), is24Hour = true, locale = ptBr))
        assertEquals("23:59", formatTime(at(23, 59, 0), is24Hour = true, locale = ptBr))
    }

    @Test
    fun `formatDate usa o padrao recebido`() {
        assertEquals(
            "sexta-feira, 11 de dezembro",
            formatDate(at(8, 5, 0), "EEEE, d 'de' MMMM", ptBr),
        )
    }
}
