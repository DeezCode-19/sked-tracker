package com.upnext.app.ui.subjects

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.upnext.app.SchoolViewModel
import com.upnext.app.data.Subject
import com.upnext.app.ui.components.FormTextField
import com.upnext.app.ui.components.GroupedSection
import com.upnext.app.ui.components.ListRow
import com.upnext.app.ui.components.RowDivider
import com.upnext.app.ui.theme.SHADE_COUNT
import com.upnext.app.ui.theme.SubjectCategory
import com.upnext.app.ui.theme.subjectShade

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectEditScreen(
    subjectId: Long,
    vm: SchoolViewModel,
    onClose: () -> Unit,
    onCreated: (Long) -> Unit,
    onDeleted: () -> Unit,
) {
    val isNew = subjectId == 0L
    var original by remember { mutableStateOf<Subject?>(null) }
    var loaded by rememberSaveable { mutableStateOf(isNew) }
    var name by rememberSaveable { mutableStateOf("") }
    var code by rememberSaveable { mutableStateOf("") }
    var room by rememberSaveable { mutableStateOf("") }
    var professor by rememberSaveable { mutableStateOf("") }
    var shade by rememberSaveable { mutableIntStateOf(0) }
    var category by rememberSaveable { mutableStateOf(SubjectCategory.Math.name) }
    var maxAbsences by rememberSaveable { mutableIntStateOf(5) }
    var confirmDelete by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }

    LaunchedEffect(subjectId) {
        if (!isNew) {
            val subject = vm.loadSubject(subjectId)
            original = subject
            if (!loaded && subject != null) {
                name = subject.name
                code = subject.code
                room = subject.room
                professor = subject.professor
                shade = subject.shade
                category = subject.category
                maxAbsences = subject.maxAbsences
                loaded = true
            }
        }
    }

    val canSave = name.isNotBlank() && (isNew || original != null) && !saving

    fun save() {
        if (saving) return
        saving = true
        val base = original ?: Subject(name = "")
        val updated = base.copy(
            name = name.trim(),
            code = code.trim(),
            room = room.trim(),
            professor = professor.trim(),
            shade = shade,
            category = category,
            maxAbsences = maxAbsences,
        )
        vm.saveSubject(updated) { id -> if (isNew) onCreated(id) else onClose() }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(if (isNew) "New Subject" else "Edit Subject", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onClose) { Icon(Icons.Filled.Close, contentDescription = "Close") }
                },
                actions = {
                    TextButton(onClick = ::save, enabled = canSave) {
                        Text("Save", style = MaterialTheme.typography.titleSmall)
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
            GroupedSection {
                FormTextField(name, { name = it }, placeholder = "Subject name", capitalization = KeyboardCapitalization.Words)
                RowDivider()
                FormTextField(code, { code = it }, placeholder = "Code (e.g. MATH 101)", capitalization = KeyboardCapitalization.Characters)
            }
            GroupedSection {
                FormTextField(room, { room = it }, placeholder = "Room", capitalization = KeyboardCapitalization.Words)
                RowDivider()
                FormTextField(professor, { professor = it }, placeholder = "Professor", capitalization = KeyboardCapitalization.Words)
            }
            GroupedSection(header = "Category icon") {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SubjectCategory.entries.forEach { item ->
                        val selected = item.name == category
                        Column(
                            Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                .border(
                                    width = if (selected) 1.5.dp else 0.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Transparent,
                                    shape = RoundedCornerShape(14.dp),
                                )
                                .clickable { category = item.name }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                painter = painterResource(item.iconRes),
                                contentDescription = item.label,
                                tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                item.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
            GroupedSection(header = "Color accent", footer = "Helps you tell subjects apart at a glance.") {
                Row(
                    Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    for (i in 0 until SHADE_COUNT) {
                        ShadeOption(index = i, selected = shade == i, onClick = { shade = i })
                    }
                }
            }
            GroupedSection(header = "Attendance limit", footer = "Track how many absences you have left for this subject.") {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        "Max allowed absences",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        val canDecrease = maxAbsences > 1
                        val canIncrease = maxAbsences < 20
                        Box(
                            Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable(enabled = canDecrease) {
                                    maxAbsences = (maxAbsences - 1).coerceAtLeast(1)
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "-",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (canDecrease) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            )
                        }
                        Text(
                            maxAbsences.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.widthIn(min = 24.dp),
                        )
                        Box(
                            Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable(enabled = canIncrease) {
                                    maxAbsences = (maxAbsences + 1).coerceAtMost(20)
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "+",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (canIncrease) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            )
                        }
                    }
                }
            }

            if (!isNew && original != null) {
                GroupedSection {
                    ListRow(
                        title = "Delete subject",
                        onClick = { confirmDelete = true },
                        showChevron = false,
                        titleColor = MaterialTheme.colorScheme.error,
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = { Text("Delete ${original?.name ?: "subject"}?") },
            text = { Text("Its class times will be removed. Its tasks will stay, without a subject.") },
            confirmButton = {
                TextButton(onClick = {
                    original?.let { vm.deleteSubject(it) }
                    confirmDelete = false
                    onDeleted()
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun ShadeOption(index: Int, selected: Boolean, onClick: () -> Unit) {
    val ringWidth by animateDpAsState(if (selected) 2.dp else 0.dp, label = "ring")
    Box(
        Modifier
            .size(44.dp)
            .clip(CircleShape)
            .border(ringWidth, MaterialTheme.colorScheme.primary, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(32.dp).clip(CircleShape).background(subjectShade(index)))
    }
}
