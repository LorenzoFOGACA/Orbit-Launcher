package app.orbit.feature.home

import app.orbit.core.common.time.TimeSource
import java.time.Duration
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/** Milissegundos até o próximo minuto cheio. Sempre entre 1 e 60_000. */
internal fun millisUntilNextMinute(now: ZonedDateTime): Long {
    val nextMinute = now.truncatedTo(ChronoUnit.MINUTES).plusMinutes(1)
    return Duration.between(now, nextMinute).toMillis()
}

/**
 * Emite o horário atual (truncado no minuto) e depois a cada virada de minuto.
 * Acorda uma vez por minuto, e não a cada segundo, para poupar bateria.
 */
internal fun minuteTicks(timeSource: TimeSource): Flow<ZonedDateTime> = flow {
    while (true) {
        val now = timeSource.now()
        emit(now.truncatedTo(ChronoUnit.MINUTES))
        delay(millisUntilNextMinute(now))
    }
}
