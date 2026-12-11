package app.orbit.launcher

import android.app.role.RoleManager
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts

/**
 * Descobre se o Orbit é a tela inicial padrão e pede ao sistema para torná-lo.
 *
 * - Android 10+: diálogo oficial do RoleManager (ROLE_HOME).
 * - Antes disso, ou se o diálogo não puder aparecer: tela de ajustes de app inicial.
 *
 * Deve ser criado junto com a Activity (registra um contrato de resultado).
 */
class DefaultLauncherManager(
    private val activity: ComponentActivity,
    private val onChanged: () -> Unit,
) {
    private var requestStartedAt = 0L

    private val roleRequest = activity.registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) {
        onChanged()
        // O sistema para de mostrar o diálogo depois de recusas repetidas e devolve o resultado
        // quase na hora. Nesse caso, leva a pessoa à tela de ajustes, onde ainda é possível escolher.
        val answeredInstantly = SystemClock.elapsedRealtime() - requestStartedAt < INSTANT_ANSWER_MS
        if (!isDefault() && answeredInstantly) openHomeSettings()
    }

    fun isDefault(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = activity.getSystemService(RoleManager::class.java)
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
                return roleManager.isRoleHeld(RoleManager.ROLE_HOME)
            }
        }
        val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val resolved = activity.packageManager.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
        return resolved?.activityInfo?.packageName == activity.packageName
    }

    fun request() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = activity.getSystemService(RoleManager::class.java)
            if (roleManager != null &&
                roleManager.isRoleAvailable(RoleManager.ROLE_HOME) &&
                !roleManager.isRoleHeld(RoleManager.ROLE_HOME)
            ) {
                requestStartedAt = SystemClock.elapsedRealtime()
                roleRequest.launch(roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME))
                return
            }
        }
        openHomeSettings()
    }

    private fun openHomeSettings() {
        try {
            activity.startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
        } catch (e: ActivityNotFoundException) {
            activity.startActivity(Intent(Settings.ACTION_SETTINGS))
        }
    }

    private companion object {
        const val INSTANT_ANSWER_MS = 700L
    }
}
