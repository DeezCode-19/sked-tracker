package com.upnext.app.ui.subjects

import android.app.TimePickerDialog
import android.content.Context
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.upnext.app.SchoolViewModel
import com.upnext.app.data.ScheduleOcrScanner
import com.upnext.app.domain.ParsedScheduleItem
import com.upnext.app.ui.components.DayStrip
import com.upnext.app.ui.components.FormTextField
import com.upnext.app.ui.components.GroupedSection
import com.upnext.app.ui.components.RowDivider
import com.upnext.app.ui.formatTime
import com.upnext.app.ui.theme.LimeAccent
import com.upnext.app.ui.theme.LimeInk
import com.upnext.app.ui.theme.card
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScanScreen(
    vm: SchoolViewModel,
    onBack: () -> Unit,
    onImported: (Int) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var scanning by remember { mutableStateOf(false) }
    var hasScanned by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var rawText by remember { mutableStateOf("") }
    var showRawText by remember { mutableStateOf(false) }
    var items by remember { mutableStateOf<List<ParsedScheduleItem>>(emptyList()) }
    var importing by remember { mutableStateOf(false) }

    val selectedCount = remember(items) {
        items.count { it.selected && it.name.isNotBlank() && it.days.isNotEmpty() && it.endMinute > it.startMinute }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scanning = true
        errorMsg = null
        showRawText = false
        scope.launch {
            val result = ScheduleOcrScanner.scanImage(context, uri)
            scanning = false
            hasScanned = true
            result.fold(
                onSuccess = { scan ->
                    items = scan.items
                    rawText = scan.rawText
                    if (scan.items.isEmpty()) {
                        errorMsg = if (scan.rawText.isBlank()) {
                            "No readable text found in that image. Try a clearer screenshot of your class schedule or COR."
                        } else {
                            "Text was read, but no standard time ranges (like 9:00 AM - 10:30 AM) were detected. Tap View raw text below to check what OCR read, or add a row manually."
                        }
                    }
                },
                onFailure = { err ->
                    items = emptyList()
                    rawText = ""
                    errorMsg = err.message ?: "Could not read that image."
                },
            )
        }
    }

    fun launchPicker() {
        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Upload Schedule", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (hasScanned && !scanning) {
                        TextButton(onClick = ::launchPicker) {
                            Text("Upload another", style = MaterialTheme.typography.titleSmall)
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        bottomBar = {
            if (items.isNotEmpty() && !scanning) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background)
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Button(
                        onClick = {
                            if (importing) return@Button
                            importing = true
                            vm.importScannedSubjects(items) { count ->
                                importing = false
                                onImported(count)
                            }
                        },
                        enabled = selectedCount > 0 && !importing,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LimeAccent,
                            contentColor = LimeInk,
                        ),
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                    ) {
                        Text(
                            if (importing) "Importing..." else "Import $selectedCount ${if (selectedCount == 1) "class" else "classes"}",
                            style = MaterialTheme.typography.titleSmall,
                            color = LimeInk,
                        )
                    }
                }
            }
        },
    ) { padding ->
        when {
            scanning -> {
                Column(
                    Modifier.fillMaxSize().padding(padding).padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    CircularProgressIndicator(color = LimeAccent, strokeWidth = 3.dp)
                    Spacer(Modifier.height(18.dp))
                    Text("Reading schedule on-device...", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Running Google ML Kit OCR locally with zero internet or server.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            !hasScanned -> {
                Column(
                    Modifier.fillMaxSize().padding(padding).padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        "100% OFFLINE OCR",
                        style = MaterialTheme.typography.labelSmall,
                        color = LimeInk,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(LimeAccent)
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "Upload your COR or schedule",
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Pick a screenshot of your COR or school portal timetable. Sked Tracker reads subjects, days, times, and rooms on your phone with zero internet so you can review and import them in one tap.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = ::launchPicker,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LimeAccent,
                            contentColor = LimeInk,
                        ),
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                    ) {
                        Text("Upload COR / Schedule Photo", style = MaterialTheme.typography.titleSmall, color = LimeInk)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Best results: cropped, sharp screenshots with clear times like 9:00 AM - 10:30 AM and day codes like MWF or TTh.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            else -> {
                LazyColumn(
                    Modifier.fillMaxSize().padding(padding).imePadding(),
                    contentPadding = PaddingValues(bottom = 24.dp),
                ) {
                    item {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    if (items.isEmpty()) "No classes matched" else "Review detected classes (${items.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    "Tap any field to fix typos before importing.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (rawText.isNotBlank()) {
                                TextButton(onClick = { showRawText = !showRawText }) {
                                    Text(
                                        if (showRawText) "Hide raw" else "View raw text",
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                }
                            }
                        }
                    }

                    if (errorMsg != null) {
                        item {
                            GroupedSection {
                                Column(Modifier.padding(16.dp)) {
                                    Text(
                                        errorMsg!!,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text(
                                            "Try another photo",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = LimeInk,
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(LimeAccent)
                                                .clickable(onClick = ::launchPicker)
                                                .padding(horizontal = 14.dp, vertical = 8.dp),
                                        )
                                        Text(
                                            "+ Add manually",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                                .clickable {
                                                    val nextId = (items.maxOfOrNull { it.id } ?: 0) + 1
                                                    items = items + ParsedScheduleItem(id = nextId, name = "New Subject")
                                                    errorMsg = null
                                                }
                                                .padding(horizontal = 14.dp, vertical = 8.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (showRawText && rawText.isNotBlank()) {
                        item {
                            GroupedSection(header = "Raw OCR text") {
                                Text(
                                    text = rawText,
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        }
                    }

                    items(items, key = { it.id }) { item ->
                        ScannedItemCard(
                            item = item,
                            onChange = { updated ->
                                items = items.map { if (it.id == updated.id) updated else it }
                            },
                        )
                    }

                    if (items.isNotEmpty()) {
                        item {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Row(
                                    Modifier
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.card)
                                        .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                                        .clickable {
                                            val nextId = (items.maxOfOrNull { it.id } ?: 0) + 1
                                            items = items + ParsedScheduleItem(id = nextId, name = "")
                                        }
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Add missing class", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScannedItemCard(
    item: ParsedScheduleItem,
    onChange: (ParsedScheduleItem) -> Unit,
) {
    val context = LocalContext.current
    val validTime = item.endMinute > item.startMinute

    GroupedSection {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable { onChange(item.copy(selected = !item.selected)) }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (item.selected) LimeAccent else MaterialTheme.colorScheme.surfaceVariant)
                    .border(
                        width = if (item.selected) 0.dp else 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (item.selected) {
                    Icon(
                        Icons.Filled.Check,
                        contentDescription = null,
                        tint = LimeInk,
                        modifier = Modifier.size(15.dp),
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Text(
                if (item.selected) "Include in import" else "Skipped",
                style = MaterialTheme.typography.labelLarge,
                color = if (item.selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Text(
                item.category,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }

        if (item.selected) {
            RowDivider()
            FormTextField(
                value = item.name,
                onValueChange = { onChange(item.copy(name = it)) },
                placeholder = "Subject name",
                capitalization = KeyboardCapitalization.Words,
            )
            RowDivider()
            Row(Modifier.fillMaxWidth()) {
                Box(Modifier.weight(1f)) {
                    FormTextField(
                        value = item.code,
                        onValueChange = { onChange(item.copy(code = it)) },
                        placeholder = "Code (e.g. IS 204)",
                        capitalization = KeyboardCapitalization.Characters,
                    )
                }
                Box(Modifier.weight(1f)) {
                    FormTextField(
                        value = item.room,
                        onValueChange = { onChange(item.copy(room = it)) },
                        placeholder = "Room (e.g. Room 302)",
                        capitalization = KeyboardCapitalization.Words,
                    )
                }
            }
            RowDivider()
            Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(
                    "Days",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                DayStrip(
                    selected = item.days,
                    onToggle = { d ->
                        val next = if (d in item.days) item.days - d else item.days + d
                        onChange(item.copy(days = next))
                    },
                    circleSize = 34.dp,
                    shortLabels = true,
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    TimeChip(
                        label = "Start",
                        value = formatTime(item.startMinute),
                        modifier = Modifier.weight(1f),
                        onClick = {
                            pickMinute(context, item.startMinute) { picked ->
                                val adjustedEnd = if (item.endMinute <= picked) (picked + 90).coerceAtMost(23 * 60 + 59) else item.endMinute
                                onChange(item.copy(startMinute = picked, endMinute = adjustedEnd))
                            }
                        },
                    )
                    TimeChip(
                        label = "End",
                        value = formatTime(item.endMinute),
                        modifier = Modifier.weight(1f),
                        onClick = {
                            pickMinute(context, item.endMinute) { picked ->
                                onChange(item.copy(endMinute = picked))
                            }
                        },
                    )
                }
                if (!validTime) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "End time must be after start time.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}

@Composable
private fun TimeChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Row(
        modifier
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
    }
}

private fun pickMinute(context: Context, initialMinute: Int, onPicked: (Int) -> Unit) {
    TimePickerDialog(
        context,
        { _, hour, minute -> onPicked(hour * 60 + minute) },
        initialMinute / 60,
        initialMinute % 60,
        DateFormat.is24HourFormat(context),
    ).show()
}
