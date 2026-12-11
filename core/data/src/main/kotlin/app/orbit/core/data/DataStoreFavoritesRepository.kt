package app.orbit.core.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.favoritesDataStore: DataStore<Preferences> by preferencesDataStore(name = "favorites")

@Singleton
class DataStoreFavoritesRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) : FavoritesRepository {

    override val favoriteKeys: Flow<List<String>> = context.favoritesDataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { prefs -> FavoriteKeys.decode(prefs[KEY]) }

    override suspend fun add(key: String) {
        context.favoritesDataStore.edit { prefs ->
            prefs[KEY] = FavoriteKeys.encode(FavoriteKeys.add(FavoriteKeys.decode(prefs[KEY]), key))
        }
    }

    override suspend fun remove(key: String) {
        context.favoritesDataStore.edit { prefs ->
            prefs[KEY] = FavoriteKeys.encode(FavoriteKeys.remove(FavoriteKeys.decode(prefs[KEY]), key))
        }
    }

    private companion object {
        val KEY = stringPreferencesKey("favorite_keys")
    }
}
