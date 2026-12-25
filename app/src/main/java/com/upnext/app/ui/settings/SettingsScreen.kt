package com.upnext.app.ui.settings

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upnext.app.SchoolViewModel
import com.upnext.app.data.BackupImportSummary
import com.upnext.app.data.BackupPayload
import com.upnext.app.data.ProfilePhotoStore
import com.upnext.app.ui.components.FormTextField
import com.upnext.app.ui.components.GroupedSection
import com.upnext.app.ui.components.ListRow
import com.upnext.app.ui.components.RowDivider
import com.upnext.app.ui.initialsOf
import com.upnext.app.ui.theme.APP_NAME
import com.upnext.app.ui.theme.APP_VERSION
import com.upnext.app.ui.theme.AlloRoundedFamily
import com.upnext.app.ui.theme.LimeAccent
import com.upnext.app.ui.theme.LimeInk
import com.upnext.app.ui.theme.LocalDarkTheme
import com.upnext.app.ui.theme.MonoBlack
import com.upnext.app.ui.theme.MonoWhite
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

private data class PendingBackupImport(
    val rawJson: String,
    val payload: BackupPayload,
)

private enum class DataDeleteAction(
    val rowTitle: String,
    val rowSubtitle: String,
    val dialogTitle: String,
    val dialogMessage: String,
    val confirmLabel: String,
    val feedbackMessage: String?,
) {
    CompletedTasks(
        rowTitle = "Clear completed tasks",
        rowSubtitle = "Remove finished tasks only",
        dialogTitle = "Clear completed tasks?",
        dialogMessage = "All tasks marked as done will be permanently removed. Active tasks will stay.",
        confirmLabel = "Clear",
        feedbackMessage = "Completed tasks cleared",
    ),
    AllTasks(
        rowTitle = "Delete all tasks",
        rowSubtitle = "Remove all tasks, keep subjects and schedule",
        dialogTitle = "Delete all tasks?",
        dialogMessage = "Every task will be permanently removed. Your subjects and weekly class times will stay.",
        confirmLabel = "Delete tasks",
        feedbackMessage = "All tasks deleted",
    ),
    SubjectsAndSchedule(
        rowTitle = "Delete all subjects & schedule",
        rowSubtitle = "Remove all subjects and weekly class times",
        dialogTitle = "Delete all subjects & schedule?",
        dialogMessage = "All subjects and weekly class times will be permanently removed. Existing tasks will stay without a subject.",
        confirmLabel = "Delete schedule",
        feedbackMessage = "Subjects and schedule deleted",
    ),
    AllData(
        rowTitle = "Delete all my data",
        rowSubtitle = "Wipe all classes, tasks, and profile settings and restart setup",
        dialogTitle = "Delete all your data?",
        dialogMessage = "This permanently wipes all classes, tasks, and profile settings, then restarts onboarding. This cannot be undone.",
        confirmLabel = "Delete all",
        feedbackMessage = null,
    ),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    vm: SchoolViewModel,
    onBack: () -> Unit,
) {
    val profile by vm.profile.collectAsStateWithLifecycle()
    var name by rememberSaveable(profile.name) { mutableStateOf(profile.name) }
    var semester by rememberSaveable(profile.semester) { mutableStateOf(profile.semester) }
    val hasProfileChanges = name.trim() != profile.name || semester.trim() != profile.semester

    var pendingDelete by remember { mutableStateOf<DataDeleteAction?>(null) }
    var pendingImport by remember { mutableStateOf<PendingBackupImport?>(null) }
    var isImporting by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            vm.updateProfilePhoto(uri) { ok ->
                scope.launch {
                    snackbarHostState.showSnackbar(if (ok) "Profile picture updated" else "Could not load selected image")
                }
            }
        }
    }

    var avatarBitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    LaunchedEffect(profile.avatarPath) {
        avatarBitmap = withContext(Dispatchers.IO) { ProfilePhotoStore.loadBitmap(profile.avatarPath) }
    }

    val exportFullLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val result = runCatching {
                val json = vm.exportBackupJson(scheduleOnly = false)
                writeTextToUri(context, uri, json)
            }
            val message = if (result.isSuccess) {
                "Full backup exported"
            } else {
                result.exceptionOrNull()?.message ?: "Could not export backup"
            }
            snackbarHostState.showSnackbar(message)
        }
    }

    val exportScheduleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val result = runCatching {
                val json = vm.exportBackupJson(scheduleOnly = true)
                writeTextToUri(context, uri, json)
            }
            val message = if (result.isSuccess) {
                "Class schedule exported"
            } else {
                result.exceptionOrNull()?.message ?: "Could not export schedule"
            }
            snackbarHostState.showSnackbar(message)
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val readResult = runCatching { readTextFromUri(context, uri) }
            val rawJson = readResult.getOrElse { err ->
                snackbarHostState.showSnackbar(err.message ?: "Could not read selected file")
                return@launch
            }
            vm.parseBackupPreview(rawJson).fold(
                onSuccess = { payload ->
                    pendingImport = PendingBackupImport(rawJson = rawJson, payload = payload)
                },
                onFailure = { err ->
                    snackbarHostState.showSnackbar(err.message ?: "Invalid backup file")
                },
            )
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Settings", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (hasProfileChanges && name.isNotBlank()) {
                        TextButton(onClick = { vm.updateProfile(name, semester) }) {
                            Text("Save", style = MaterialTheme.typography.titleSmall)
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState()),
        ) {
            GroupedSection(header = "Appearance") {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { vm.setDarkMode(!profile.darkMode) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Dark mode", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            if (profile.darkMode) "Dark obsidian theme with white text" else "Light monochrome theme with charcoal text",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Switch(
                        checked = profile.darkMode,
                        onCheckedChange = { vm.setDarkMode(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = LimeInk,
                            checkedTrackColor = LimeAccent,
                            uncheckedThumbColor = MonoWhite,
                            uncheckedTrackColor = Color(0xFFD4D4D8),
                        ),
                    )
                }
            }

            GroupedSection(header = "Profile") {
                val hasPhoto = profile.avatarPath.isNotBlank()
                val isDark = LocalDarkTheme.current
                val launchPhotoPicker = {
                    photoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(if (isDark) Color(0xFF27272C) else MonoBlack)
                            .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                            .clickable(onClick = launchPhotoPicker),
                        contentAlignment = Alignment.Center,
                    ) {
                        val bmp = avatarBitmap
                        if (bmp != null) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "Profile picture",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            Text(
                                text = initialsOf(name.ifBlank { profile.name }),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MonoWhite,
                            )
                        }
                    }

                    Spacer(Modifier.width(14.dp))

                    Column(Modifier.weight(1f)) {
                        Text("Profile picture", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = if (hasPhoto) "Tap to change your photo" else "Add a photo for your greeting",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Spacer(Modifier.width(12.dp))

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = if (hasPhoto) "Change" else "Upload",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = LimeInk,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(LimeAccent)
                                .clickable(onClick = launchPhotoPicker)
                                .padding(horizontal = 14.dp, vertical = 7.dp),
                        )
                        if (hasPhoto) {
                            Text(
                                text = "Remove",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        vm.removeProfilePhoto()
                                        scope.launch { snackbarHostState.showSnackbar("Profile picture removed") }
                                    }
                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                RowDivider()
                FormTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = "Your name (e.g. Al-dison Ahadain)",
                    capitalization = KeyboardCapitalization.Words,
                )
                RowDivider()
                FormTextField(
                    value = semester,
                    onValueChange = { semester = it },
                    placeholder = "Grade or term (e.g. Grade 9 or 2nd Sem)",
                    capitalization = KeyboardCapitalization.Words,
                )
            }

            GroupedSection(header = "Backup & Share") {
                ListRow(
                    title = "Export full backup",
                    subtitle = "Save classes, tasks, attendance, and settings as a file",
                    onClick = {
                        exportFullLauncher.launch("sked-tracker-backup-${LocalDate.now()}.json")
                    },
                )
                RowDivider()
                ListRow(
                    title = "Share class schedule",
                    subtitle = "Export subjects and class times only for blockmates",
                    onClick = {
                        exportScheduleLauncher.launch("sked-tracker-schedule-${LocalDate.now()}.json")
                    },
                )
                RowDivider()
                ListRow(
                    title = "Import backup or schedule",
                    subtitle = "Restore a backup or load a classmate's schedule",
                    onClick = {
                        importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                    },
                )
            }

            GroupedSection(header = "Data & Privacy") {
                DataDeleteAction.entries.forEachIndexed { index, action ->
                    if (index > 0) RowDivider()
                    ListRow(
                        title = action.rowTitle,
                        subtitle = action.rowSubtitle,
                        onClick = { pendingDelete = action },
                        showChevron = false,
                        titleColor = if (action == DataDeleteAction.AllData) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        trailing = if (action == DataDeleteAction.AllData) {
                            {
                                Text(
                                    text = "Reset",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        } else {
                            null
                        },
                    )
                }
            }

            GroupedSection(header = "About") {
                AboutCardContent()
            }

            Spacer(Modifier.height(28.dp))
        }
    }

    pendingDelete?.let { action ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = MaterialTheme.shapes.large,
            title = {
                Text(
                    text = action.dialogTitle,
                    style = MaterialTheme.typography.titleMedium,
                )
            },
            text = {
                Text(
                    text = action.dialogMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        when (action) {
                            DataDeleteAction.CompletedTasks -> vm.deleteCompletedTasks()
                            DataDeleteAction.AllTasks -> vm.deleteAllTasks()
                            DataDeleteAction.SubjectsAndSchedule -> vm.deleteAllSubjectsAndSchedule()
                            DataDeleteAction.AllData -> vm.deleteAllData()
                        }
                        pendingDelete = null
                        action.feedbackMessage?.let { msg ->
                            scope.launch { snackbarHostState.showSnackbar(msg) }
                        }
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Text(action.confirmLabel, style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Cancel", style = MaterialTheme.typography.labelLarge)
                }
            },
        )
    }

    pendingImport?.let { pending ->
        val payload = pending.payload
        val isScheduleOnly = payload.mode == "schedule"

        fun confirmImport(replaceExisting: Boolean) {
            if (isImporting) return
            isImporting = true
            scope.launch {
                val result = vm.importBackupJson(pending.rawJson, replaceExisting = replaceExisting)
                isImporting = false
                pendingImport = null
                val msg = result.fold(
                    onSuccess = { formatImportSummary(it) },
                    onFailure = { it.message ?: "Import failed" },
                )
                snackbarHostState.showSnackbar(msg)
            }
        }

        AlertDialog(
            onDismissRequest = { if (!isImporting) pendingImport = null },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = MaterialTheme.shapes.large,
            title = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isScheduleOnly) "Class schedule file" else "Full backup file",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = LimeInk,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(LimeAccent)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                    Text(
                        text = if (isScheduleOnly) "Import class schedule?" else "Import backup?",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ImportCountRow("Subjects", payload.subjects.size)
                        ImportCountRow("Class times", payload.sessions.size)
                        if (!isScheduleOnly) {
                            ImportCountRow("Tasks", payload.tasks.size)
                            ImportCountRow("Attendance records", payload.attendance.size)
                        }
                    }
                    Text(
                        text = if (isScheduleOnly) {
                            "Choose Replace & Import to swap out your current schedule, or Add to current to keep existing classes."
                        } else {
                            "Choose Replace & Import to overwrite current data, or Add to current to merge imported items."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (isScheduleOnly) {
                        Text(
                            text = "Replace & Import will also remove existing attendance logs and unlink subject tags on tasks. Use Add to current to keep them.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            },
            confirmButton = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = { confirmImport(replaceExisting = true) },
                        enabled = !isImporting,
                        modifier = Modifier.fillMaxWidth(),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LimeAccent,
                            contentColor = LimeInk,
                        ),
                    ) {
                        Text("Replace & Import", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = { confirmImport(replaceExisting = false) },
                        enabled = !isImporting,
                        modifier = Modifier.fillMaxWidth(),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                    ) {
                        Text("Add to current", style = MaterialTheme.typography.labelLarge)
                    }
                    TextButton(
                        onClick = { pendingImport = null },
                        enabled = !isImporting,
                        modifier = Modifier.fillMaxWidth(),
                        shape = CircleShape,
                    ) {
                        Text(
                            "Cancel",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            },
        )
    }
}

@Composable
private fun ImportCountRow(label: String, count: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

private suspend fun writeTextToUri(context: Context, uri: Uri, text: String) {
    withContext(Dispatchers.IO) {
        val stream = context.contentResolver.openOutputStream(uri)
            ?: error("Could not open selected file for writing.")
        stream.bufferedWriter(Charsets.UTF_8).use { writer ->
            writer.write(text)
        }
    }
}

private suspend fun readTextFromUri(context: Context, uri: Uri): String =
    withContext(Dispatchers.IO) {
        val stream = context.contentResolver.openInputStream(uri)
            ?: error("Could not open selected file for reading.")
        stream.bufferedReader(Charsets.UTF_8).use { reader ->
            reader.readText()
        }
    }

private fun formatImportSummary(summary: BackupImportSummary): String {
    val parts = buildList {
        if (summary.subjectsCount > 0) add(pluralize(summary.subjectsCount, "subject", "subjects"))
        if (summary.sessionsCount > 0) add(pluralize(summary.sessionsCount, "class time", "class times"))
        if (summary.tasksCount > 0) add(pluralize(summary.tasksCount, "task", "tasks"))
        if (summary.attendanceCount > 0) add(pluralize(summary.attendanceCount, "attendance record", "attendance records"))
    }
    return when (parts.size) {
        0 -> "Backup imported"
        1 -> "Imported ${parts[0]}"
        2 -> "Imported ${parts[0]} and ${parts[1]}"
        else -> "Imported ${parts.dropLast(1).joinToString(", ")}, and ${parts.last()}"
    }
}

private fun pluralize(count: Int, singular: String, plural: String): String =
    "$count ${if (count == 1) singular else plural}"

@Composable
private fun AboutCardContent() {
    val isDark = LocalDarkTheme.current
    val badgeBg = MaterialTheme.colorScheme.primary
    val chevronColor = MaterialTheme.colorScheme.onPrimary

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MonoBlack),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.size(30.dp)) {
                    val h = size.height * 0.17f
                    val r = androidx.compose.ui.geometry.CornerRadius(h / 2f, h / 2f)
                    drawRoundRect(
                        color = MonoWhite,
                        topLeft = Offset(size.width * 0.14f, size.height * 0.18f),
                        size = androidx.compose.ui.geometry.Size(size.width * 0.56f, h),
                        cornerRadius = r,
                    )
                    drawRoundRect(
                        color = LimeAccent,
                        topLeft = Offset(size.width * 0.30f, size.height * 0.42f),
                        size = androidx.compose.ui.geometry.Size(size.width * 0.56f, h),
                        cornerRadius = r,
                    )
                    drawRoundRect(
                        color = MonoWhite,
                        topLeft = Offset(size.width * 0.14f, size.height * 0.66f),
                        size = androidx.compose.ui.geometry.Size(size.width * 0.40f, h),
                        cornerRadius = r,
                    )
                    drawCircle(
                        color = LimeAccent,
                        radius = h / 2f,
                        center = Offset(size.width * 0.77f, size.height * 0.66f + h / 2f),
                    )
                }
            }

            Text(
                text = APP_NAME,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = AlloRoundedFamily,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-0.5).sp,
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = "Version $APP_VERSION",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = LimeInk,
            modifier = Modifier
                .clip(CircleShape)
                .background(LimeAccent)
                .padding(horizontal = 12.dp, vertical = 5.dp),
        )

        Spacer(Modifier.height(18.dp))

        HorizontalDivider(
            thickness = 0.75.dp,
            color = MaterialTheme.colorScheme.outlineVariant,
        )

        Spacer(Modifier.height(14.dp))

        Text(
            text = "Developed by Al-dison Ahadain",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = "Your schedule and tasks stay stored locally on your device.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
