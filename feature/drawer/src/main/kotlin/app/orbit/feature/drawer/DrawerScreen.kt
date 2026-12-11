package app.orbit.feature.drawer

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.orbit.core.designsystem.theme.OrbitSpacing
import app.orbit.core.model.AppEntry
import app.orbit.core.ui.AppListItem
import app.orbit.core.ui.AppMenuAction
import app.orbit.core.ui.R as UiR

@Composable
fun DrawerScreen(
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DrawerViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // A busca não deve "sobrar" para a próxima vez que a gaveta abrir.
    DisposableEffect(Unit) {
        onDispose { viewModel.clearQuery() }
    }

    fun launch(app: AppEntry) {
        if (viewModel.launch(app)) {
            onClose()
        } else {
            Toast.makeText(context, R.string.drawer_launch_error, Toast.LENGTH_SHORT).show()
        }
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = OrbitSpacing.lg),
        ) {
            Spacer(Modifier.height(OrbitSpacing.md))
            SearchField(
                value = query,
                onValueChange = viewModel::onQueryChange,
                onSearch = { state.apps.firstOrNull()?.let(::launch) },
            )
            Spacer(Modifier.height(OrbitSpacing.md))

            when {
                state.isLoading -> Box(Modifier.fillMaxSize())

                state.apps.isEmpty() -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = OrbitSpacing.xl),
                    contentAlignment = Alignment.TopStart,
                ) {
                    Text(
                        text = if (query.isBlank()) {
                            stringResource(R.string.drawer_empty)
                        } else {
                            stringResource(R.string.drawer_no_results, query.trim())
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                // Colunas adaptativas: uma em celulares, mais em tablets e telas dobráveis.
                else -> LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 280.dp),
                    contentPadding = PaddingValues(bottom = OrbitSpacing.xl),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(state.apps, key = { it.key }) { app ->
                        val isFavorite = app.key in state.favoriteKeys
                        val infoError = stringResource(R.string.drawer_info_error)
                        AppListItem(
                            app = app,
                            onClick = { launch(app) },
                            actions = listOf(
                                AppMenuAction(
                                    label = stringResource(
                                        if (isFavorite) UiR.string.app_menu_remove_favorite
                                        else UiR.string.app_menu_add_favorite,
                                    ),
                                ) { viewModel.toggleFavorite(app) },
                                AppMenuAction(
                                    label = stringResource(UiR.string.app_menu_info),
                                ) {
                                    if (!viewModel.openAppInfo(app)) {
                                        Toast.makeText(context, infoError, Toast.LENGTH_SHORT).show()
                                    }
                                },
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    onSearch: () -> Unit,
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        placeholder = { Text(stringResource(R.string.drawer_search_hint)) },
        shape = MaterialTheme.shapes.large,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
        ),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
        trailingIcon = if (value.isNotEmpty()) {
            {
                TextButton(onClick = { onValueChange("") }) {
                    Text(stringResource(R.string.drawer_clear))
                }
            }
        } else {
            null
        },
    )
}
