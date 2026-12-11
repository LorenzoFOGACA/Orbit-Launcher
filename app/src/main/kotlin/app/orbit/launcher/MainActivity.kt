package app.orbit.launcher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.CompositionLocalProvider
import app.orbit.core.designsystem.theme.OrbitTheme
import app.orbit.core.model.AppIconLoader
import app.orbit.core.ui.LocalAppIconLoader
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    @Inject
    lateinit var appIconLoader: AppIconLoader

    private val defaultLauncher = DefaultLauncherManager(this) { refreshDefaultLauncher() }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        refreshDefaultLauncher()
        setContent {
            OrbitTheme {
                CompositionLocalProvider(LocalAppIconLoader provides appIconLoader) {
                    LauncherRoot(
                        viewModel = viewModel,
                        onSetDefaultLauncher = defaultLauncher::request,
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshDefaultLauncher()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        // Home pressionado com o Orbit aberto (ou voltando de outro app): fecha a gaveta.
        if (intent.hasCategory(Intent.CATEGORY_HOME)) viewModel.onHomePressed()
    }

    private fun refreshDefaultLauncher() {
        viewModel.setDefaultLauncher(defaultLauncher.isDefault())
    }
}
