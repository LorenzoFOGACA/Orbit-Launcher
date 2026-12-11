package app.orbit.core.data

import app.orbit.core.model.AppEntry
import kotlinx.coroutines.flow.Flow

interface InstalledAppsRepository {
    /** Apps lançáveis, em ordem alfabética. Emite de novo quando apps são instalados, removidos ou atualizados. */
    val apps: Flow<List<AppEntry>>
}
