package app.orbit.core.model

import android.graphics.Bitmap

/** Carrega o ícone de um app. Retorna null se o app não existir mais. */
interface AppIconLoader {
    suspend fun load(app: AppEntry): Bitmap?
}
