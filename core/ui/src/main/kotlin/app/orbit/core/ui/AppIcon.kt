package app.orbit.core.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.orbit.core.model.AppEntry
import app.orbit.core.model.AppIconLoader

/** Fornecido pela Activity. Sem ele, os ícones aparecem como espaços reservados. */
val LocalAppIconLoader = compositionLocalOf<AppIconLoader?> { null }

@Composable
fun AppIcon(
    app: AppEntry,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
) {
    val loader = LocalAppIconLoader.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, app.key, loader) {
        value = loader?.load(app)?.asImageBitmap()
    }
    val image = bitmap

    Box(modifier.size(size)) {
        if (image != null) {
            Image(
                bitmap = image,
                contentDescription = null, // o nome do app já aparece ao lado
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Box(
                Modifier
                    .fillMaxSize()
                    .clip(MaterialTheme.shapes.small)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            )
        }
    }
}
