package app.orbit.feature.drawer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.orbit.core.data.AppLauncher
import app.orbit.core.data.FavoritesRepository
import app.orbit.core.data.InstalledAppsRepository
import app.orbit.core.model.AppEntry
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DrawerUiState(
    /** Apps já filtrados pela consulta atual. */
    val apps: List<AppEntry> = emptyList(),
    val favoriteKeys: Set<String> = emptySet(),
    val isLoading: Boolean = true,
)

@HiltViewModel
class DrawerViewModel @Inject constructor(
    installedApps: InstalledAppsRepository,
    private val favorites: FavoritesRepository,
    private val appLauncher: AppLauncher,
) : ViewModel() {

    private val _query = MutableStateFlow("")

    /** Separado do uiState para o campo de texto responder na hora, sem esperar o filtro. */
    val query: StateFlow<String> = _query.asStateFlow()

    val uiState: StateFlow<DrawerUiState> = combine(
        installedApps.apps,
        favorites.favoriteKeys,
        _query,
    ) { apps, favoriteKeys, query ->
        DrawerUiState(
            apps = searchApps(apps, query),
            favoriteKeys = favoriteKeys.toSet(),
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
        initialValue = DrawerUiState(),
    )

    fun onQueryChange(value: String) {
        _query.value = value
    }

    fun clearQuery() {
        _query.value = ""
    }

    fun launch(app: AppEntry): Boolean = appLauncher.launch(app)

    fun openAppInfo(app: AppEntry): Boolean = appLauncher.openAppInfo(app)

    fun toggleFavorite(app: AppEntry) {
        viewModelScope.launch {
            if (app.key in uiState.value.favoriteKeys) favorites.remove(app.key) else favorites.add(app.key)
        }
    }
}
