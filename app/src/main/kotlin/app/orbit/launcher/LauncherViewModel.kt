package app.orbit.launcher

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Estado de nível de launcher: gaveta aberta/fechada e se o Orbit é a tela inicial padrão. */
@HiltViewModel
class LauncherViewModel @Inject constructor() : ViewModel() {

    private val _drawerOpen = MutableStateFlow(false)
    val drawerOpen: StateFlow<Boolean> = _drawerOpen.asStateFlow()

    private val _isDefaultLauncher = MutableStateFlow(false)
    val isDefaultLauncher: StateFlow<Boolean> = _isDefaultLauncher.asStateFlow()

    fun openDrawer() {
        _drawerOpen.value = true
    }

    fun closeDrawer() {
        _drawerOpen.value = false
    }

    /** Botão Home pressionado com o launcher já aberto: volta à tela inicial limpa. */
    fun onHomePressed() {
        _drawerOpen.value = false
    }

    fun setDefaultLauncher(isDefault: Boolean) {
        _isDefaultLauncher.value = isDefault
    }
}
