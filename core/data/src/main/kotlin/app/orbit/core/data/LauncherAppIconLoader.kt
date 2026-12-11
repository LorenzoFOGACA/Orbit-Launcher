package app.orbit.core.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.graphics.Bitmap
import android.os.Process
import android.util.LruCache
import androidx.core.graphics.drawable.toBitmap
import app.orbit.core.model.AppEntry
import app.orbit.core.model.AppIconLoader
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Singleton
class LauncherAppIconLoader @Inject constructor(
    @ApplicationContext context: Context,
) : AppIconLoader {

    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val sizePx = (ICON_SIZE_DP * context.resources.displayMetrics.density).roundToInt()
    private val cache = LruCache<String, Bitmap>(CACHE_ENTRIES)

    override suspend fun load(app: AppEntry): Bitmap? {
        cache.get(app.key)?.let { return it }
        val bitmap = withContext(Dispatchers.Default) {
            runCatching {
                val intent = Intent(Intent.ACTION_MAIN)
                    .addCategory(Intent.CATEGORY_LAUNCHER)
                    .setComponent(ComponentName(app.packageName, app.className))
                launcherApps.resolveActivity(intent, Process.myUserHandle())
                    ?.getBadgedIcon(0)
                    ?.toBitmap(sizePx, sizePx)
            }.getOrNull()
        }
        if (bitmap != null) cache.put(app.key, bitmap)
        return bitmap
    }

    private companion object {
        const val ICON_SIZE_DP = 48
        const val CACHE_ENTRIES = 200
    }
}
