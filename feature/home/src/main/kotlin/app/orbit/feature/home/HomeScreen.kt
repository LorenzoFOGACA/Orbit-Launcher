package app.orbit.feature.home

import android.Manifest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.text.format.DateFormat
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.orbit.core.data.tasks.TaskEntity
import app.orbit.core.designsystem.theme.OrbitSpacing
import app.orbit.core.ui.AppListItem
import app.orbit.core.ui.AppMenuAction
import app.orbit.core.ui.R as UiR
import java.text.DateFormat as JavaDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    onOpenDrawer: () -> Unit,
    isDefaultLauncher: Boolean,
    onSetDefaultLauncher: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val now by viewModel.now.collectAsStateWithLifecycle()
    val favorites by viewModel.favoriteApps.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { /* A tarefa continua salva mesmo se a permissão for negada. */ },
    )
    val locale = LocalConfiguration.current.locales[0]
    val is24Hour = DateFormat.is24HourFormat(context)
    val datePattern = remember(locale) {
        DateFormat.getBestDateTimePattern(locale, "EEEEdMMMM")
    }

    val timeText = formatTime(now, is24Hour, locale)
    val dateText = formatDate(now, datePattern, locale)
    val launchError = stringResource(R.string.home_launch_error)
    val infoError = stringResource(R.string.home_info_error)
    var editorTask by remember { mutableStateOf<TaskEntity?>(null) }
    var showNewTask by remember { mutableStateOf(false) }
    var deleteTask by remember { mutableStateOf<TaskEntity?>(null) }

    Surface(
        modifier = modifier.fillMaxSize().swipeUp(onOpenDrawer),
        color = MaterialTheme.colorScheme.background,
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = OrbitSpacing.lg),
            contentAlignment = Alignment.TopStart,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxHeight(),
            ) {
                Spacer(Modifier.height(OrbitSpacing.xxl))
                AnimatedContent(
                    targetState = timeText,
                    transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(300)) },
                    label = "clock",
                ) { text ->
                    Text(
                        text = text,
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                Spacer(Modifier.height(OrbitSpacing.xs))
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(OrbitSpacing.lg))

                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(OrbitSpacing.xs),
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.home_tasks_title),
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(onClick = { showNewTask = true }) {
                                Text(stringResource(R.string.home_task_add))
                            }
                        }
                    }
                    if (tasks.isEmpty()) {
                        item {
                            Text(
                                text = stringResource(R.string.home_tasks_empty),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = OrbitSpacing.sm),
                            )
                        }
                    } else {
                        items(tasks, key = { it.id }) { task ->
                            TaskRow(
                                task = task,
                                locale = locale,
                                onCheckedChange = { viewModel.setTaskCompleted(task, it) },
                                onEdit = { editorTask = task },
                                onDelete = { deleteTask = task },
                            )
                        }
                    }

                    item {
                        Spacer(Modifier.height(OrbitSpacing.md))
                        Text(
                            text = stringResource(R.string.home_favorites_title),
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }
                    if (favorites.isEmpty()) {
                        item {
                            Text(
                                text = stringResource(R.string.home_favorites_hint),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = OrbitSpacing.sm),
                            )
                        }
                    } else {
                        items(favorites, key = { it.key }) { app ->
                            AppListItem(
                                app = app,
                                onClick = {
                                    if (!viewModel.launch(app)) {
                                        Toast.makeText(context, launchError, Toast.LENGTH_SHORT).show()
                                    }
                                },
                                actions = listOf(
                                    AppMenuAction(
                                        label = stringResource(UiR.string.app_menu_remove_favorite),
                                    ) { viewModel.removeFavorite(app) },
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

                if (!isDefaultLauncher) {
                    DefaultLauncherBanner(onSetDefaultLauncher)
                    Spacer(Modifier.height(OrbitSpacing.sm))
                }
                TextButton(onClick = onOpenDrawer) {
                    Text(
                        text = stringResource(R.string.home_all_apps),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                Spacer(Modifier.height(OrbitSpacing.sm))
            }
        }
    }

    if (showNewTask || editorTask != null) {
        TaskEditorDialog(
            task = editorTask,
            onDismiss = { showNewTask = false; editorTask = null },
            onSave = { title, description, dueAt, priority ->
                viewModel.saveTask(editorTask?.id, title, description, dueAt, priority)
                if (
                    dueAt != null &&
                    Build.VERSION.SDK_INT >= 33 &&
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS,
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                showNewTask = false
                editorTask = null
            },
        )
    }

    deleteTask?.let { task ->
        AlertDialog(
            onDismissRequest = { deleteTask = null },
            title = { Text(stringResource(R.string.home_task_delete_title)) },
            text = { Text(stringResource(R.string.home_task_delete_message, task.title)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteTask(task)
                    deleteTask = null
                }) { Text(stringResource(R.string.home_task_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTask = null }) {
                    Text(stringResource(R.string.home_task_cancel))
                }
            },
        )
    }
}

@Composable
private fun TaskRow(
    task: TaskEntity,
    locale: Locale,
    onCheckedChange: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    var menuExpanded by remember(task.id) { mutableStateOf(false) }
    val dueText = task.dueAtEpochMillis?.let {
        JavaDateFormat.getDateTimeInstance(JavaDateFormat.SHORT, JavaDateFormat.SHORT, locale)
            .format(Date(it))
    }
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = OrbitSpacing.sm, vertical = OrbitSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(checked = task.isCompleted, onCheckedChange = onCheckedChange)
            Spacer(Modifier.width(OrbitSpacing.xs))
            Column(Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyLarge,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val detail = listOfNotNull(
                    dueText,
                    task.priority.toPriorityLabel(),
                    task.description.takeIf { it.isNotBlank() },
                ).joinToString(" · ")
                if (detail.isNotBlank()) {
                    Text(
                        text = detail,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Box {
                TextButton(onClick = { menuExpanded = true }) { Text("⋯") }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.home_task_edit)) },
                        onClick = { menuExpanded = false; onEdit() },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.home_task_delete)) },
                        onClick = { menuExpanded = false; onDelete() },
                    )
                }
            }
        }
    }
}

@Composable
private fun TaskEditorDialog(
    task: TaskEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, Long?, String) -> Unit,
) {
    val context = LocalContext.current
    var title by remember(task?.id) { mutableStateOf(task?.title.orEmpty()) }
    var description by remember(task?.id) { mutableStateOf(task?.description.orEmpty()) }
    var dueAt by remember(task?.id) { mutableStateOf(task?.dueAtEpochMillis) }
    var priority by remember(task?.id) { mutableStateOf(task?.priority ?: "NORMAL") }
    var titleError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (task == null) stringResource(R.string.home_task_new_title) else stringResource(R.string.home_task_edit_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(OrbitSpacing.sm)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; titleError = false },
                    label = { Text(stringResource(R.string.home_task_title_label)) },
                    isError = titleError,
                    supportingText = if (titleError) {
                        { Text(stringResource(R.string.home_task_title_error)) }
                    } else null,
                    singleLine = true,
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(stringResource(R.string.home_task_description_label)) },
                    minLines = 2,
                    maxLines = 4,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.home_task_priority))
                    Spacer(Modifier.width(OrbitSpacing.xs))
                    TextButton(onClick = {
                        val priorities = listOf("LOW", "NORMAL", "HIGH", "URGENT")
                        priority = priorities[(priorities.indexOf(priority) + 1) % priorities.size]
                    }) {
                        Text(priority.toPriorityLabel())
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(OrbitSpacing.xs)) {
                    OutlinedButton(onClick = {
                        val calendar = Calendar.getInstance().apply {
                            timeInMillis = dueAt ?: System.currentTimeMillis()
                        }
                        DatePickerDialog(
                            context,
                            { _, year, month, day ->
                                val updated = Calendar.getInstance().apply {
                                    timeInMillis = dueAt ?: System.currentTimeMillis()
                                    set(Calendar.YEAR, year)
                                    set(Calendar.MONTH, month)
                                    set(Calendar.DAY_OF_MONTH, day)
                                }
                                dueAt = updated.timeInMillis
                            },
                            calendar.get(Calendar.YEAR),
                            calendar.get(Calendar.MONTH),
                            calendar.get(Calendar.DAY_OF_MONTH),
                        ).show()
                    }) { Text(stringResource(R.string.home_task_date)) }
                    OutlinedButton(onClick = {
                        val calendar = Calendar.getInstance().apply {
                            timeInMillis = dueAt ?: System.currentTimeMillis()
                        }
                        TimePickerDialog(
                            context,
                            { _, hour, minute ->
                                val updated = Calendar.getInstance().apply {
                                    timeInMillis = dueAt ?: System.currentTimeMillis()
                                    set(Calendar.HOUR_OF_DAY, hour)
                                    set(Calendar.MINUTE, minute)
                                    set(Calendar.SECOND, 0)
                                    set(Calendar.MILLISECOND, 0)
                                }
                                dueAt = updated.timeInMillis
                            },
                            calendar.get(Calendar.HOUR_OF_DAY),
                            calendar.get(Calendar.MINUTE),
                            DateFormat.is24HourFormat(context),
                        ).show()
                    }) { Text(stringResource(R.string.home_task_time)) }
                }
                if (dueAt != null) {
                    Text(
                        text = JavaDateFormat.getDateTimeInstance(
                            JavaDateFormat.MEDIUM,
                            JavaDateFormat.SHORT,
                            Locale.getDefault(),
                        ).format(Date(dueAt!!)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    TextButton(onClick = { dueAt = null }) {
                        Text(stringResource(R.string.home_task_clear_date))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (title.isBlank()) titleError = true
                else onSave(title, description, dueAt, priority)
            }) { Text(stringResource(R.string.home_task_save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.home_task_cancel))
            }
        },
    )
}

private fun String.toPriorityLabel(): String = when (this) {
    "LOW" -> "Baixa"
    "HIGH" -> "Alta"
    "URGENT" -> "Urgente"
    else -> "Normal"
}

@Composable
private fun DefaultLauncherBanner(onSetDefaultLauncher: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.medium,
    ) {
        Row(
            modifier = Modifier.padding(
                start = OrbitSpacing.md,
                top = OrbitSpacing.xs,
                bottom = OrbitSpacing.xs,
                end = OrbitSpacing.sm,
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.home_default_prompt),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onSetDefaultLauncher) {
                Text(stringResource(R.string.home_default_action))
            }
        }
    }
}

/** Gesto de deslizar para cima em áreas livres da tela. */
private fun Modifier.swipeUp(onSwipeUp: () -> Unit): Modifier = pointerInput(onSwipeUp) {
    val threshold = 72.dp.toPx()
    var total = 0f
    detectVerticalDragGestures(
        onDragStart = { total = 0f },
        onDragEnd = { if (total < -threshold) onSwipeUp() },
        onDragCancel = { total = 0f },
        onVerticalDrag = { _, dragAmount -> total += dragAmount },
    )
}
