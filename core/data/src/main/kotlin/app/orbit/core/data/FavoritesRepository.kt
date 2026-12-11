package app.orbit.core.data

import kotlinx.coroutines.flow.Flow

interface FavoritesRepository {
    /** Chaves (`AppEntry.key`) dos apps favoritos, na ordem em que foram fixados. */
    val favoriteKeys: Flow<List<String>>

    suspend fun add(key: String)

    suspend fun remove(key: String)
}
