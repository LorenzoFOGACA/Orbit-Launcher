package app.orbit.core.data

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.net.Uri
import android.os.Process
import android.provider.Settings
import app.orbit.core.model.AppEntry
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Abre apps e suas telas de informação. Retorna false se não foi possível. */
@Singleton
class AppLauncher @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)

    fun launch(app: AppEntry): Boolean = try {
        launcherApps.startMainActivity(
            ComponentName(app.packageName, app.className),
            Process.myUserHandle(),
            null,
            null,
        )
        true
    } catch (e: Exception) {
        // App removido/desativado entre a listagem e o toque, ou activity não exportada.
        false
    }

    fun openAppInfo(app: AppEntry): Boolean {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", app.packageName, null),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(intent)
            true
        } catch (e: ActivityNotFoundException) {
            false
        }
    }
}
