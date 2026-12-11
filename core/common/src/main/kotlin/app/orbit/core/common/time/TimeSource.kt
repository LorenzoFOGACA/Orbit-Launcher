package app.orbit.core.common.time

import java.time.ZonedDateTime

/**
 * Fonte de tempo injetável. Permite testar lógica dependente de horário
 * (recorrência, prazos, relógio) sem depender do relógio real.
 */
interface TimeSource {
    fun now(): ZonedDateTime
}

/** Implementação de produção: usa sempre o fuso horário atual do dispositivo. */
object SystemTimeSource : TimeSource {
    override fun now(): ZonedDateTime = ZonedDateTime.now()
}
