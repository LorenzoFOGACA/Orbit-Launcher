package app.orbit.launcher

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.orbit.feature.drawer.DrawerScreen
import app.orbit.feature.home.HomeScreen

@Composable
fun LauncherRoot(
    viewModel: LauncherViewModel,
    onSetDefaultLauncher: () -> Unit,
) {
    val drawerOpen by viewModel.drawerOpen.collectAsStateWithLifecycle()
    val isDefaultLauncher by viewModel.isDefaultLauncher.collectAsStateWithLifecycle()

    // Um launcher não deve fechar com "voltar": o gesto só fecha a gaveta.
    BackHandler(enabled = true) {
        if (drawerOpen) viewModel.closeDrawer()
    }

    Box(Modifier.fillMaxSize()) {
        HomeScreen(
            onOpenDrawer = viewModel::openDrawer,
            isDefaultLauncher = isDefaultLauncher,
            onSetDefaultLauncher = onSetDefaultLauncher,
        )

        AnimatedVisibility(
            visible = drawerOpen,
            enter = slideInVertically(tween(280)) { it / 6 } + fadeIn(tween(220)),
            exit = slideOutVertically(tween(220)) { it / 6 } + fadeOut(tween(180)),
        ) {
            DrawerScreen(onClose = viewModel::closeDrawer)
        }
    }
}
