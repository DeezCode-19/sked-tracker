package com.upnext.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.upnext.app.data.ScheduleEntry
import com.upnext.app.data.TaskEntry
import com.upnext.app.data.TaskKind
import com.upnext.app.ui.dayName
import com.upnext.app.ui.dueLabel
import com.upnext.app.ui.formatTime
import com.upnext.app.ui.isOverdue
import com.upnext.app.ui.theme.LimeAccent
import com.upnext.app.ui.theme.LimeInk
import com.upnext.app.ui.theme.LocalDarkTheme
import com.upnext.app.ui.theme.SubjectCategory
import com.upnext.app.ui.theme.card
import com.upnext.app.ui.theme.iconRes
import com.upnext.app.ui.theme.subjectShade
import com.upnext.app.ui.theme.subjectTileBg
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeChild
import java.time.LocalDate

@Composable
fun LargeTitle(title: String, modifier: Modifier = Modifier, eyebrow: String? = null) {
    Column(modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 10.dp)) {
        if (eyebrow != null) {
            Text(
                eyebrow,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(2.dp))
        }
        Text(title, style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
    }
}

/** Circular icon badge for subject and task rows. */
@Composable
fun CategorySvgTile(
    @DrawableRes iconRes: Int,
    shade: Int,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    iconSize: Dp = 19.dp,
) {
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(subjectTileBg(shade)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = subjectShade(shade),
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
fun GroupedSection(
    modifier: Modifier = Modifier,
    header: String? = null,
    footer: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        if (header != null) {
            Text(
                header,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(start = 6.dp, bottom = 10.dp),
            )
        }
        Column(
            Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.card)
                .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium),
            content = content,
        )
        if (footer != null) {
            Text(
                footer,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 6.dp),
            )
        }
    }
}

@Composable
fun RowDivider(startIndent: Dp = 16.dp) {
    HorizontalDivider(
        modifier = Modifier.padding(start = startIndent),
        thickness = 0.75.dp,
        color = MaterialTheme.colorScheme.outlineVariant,
    )
}

@Composable
fun ListRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    showChevron: Boolean = onClick != null,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    Row(
        modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .heightIn(min = 58.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = titleColor, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
        if (showChevron) {
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
fun ValueRow(label: String, value: String, onClick: (() -> Unit)? = null) {
    ListRow(
        title = label,
        onClick = onClick,
        trailing = {
            Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        },
    )
}

@Composable
fun AddRow(label: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .heightIn(min = 52.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
fun RoundCheck(checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val fill by animateColorAsState(if (checked) LimeAccent else Color.Transparent, label = "fill")
    val ring by animateColorAsState(if (checked) LimeAccent else MaterialTheme.colorScheme.outline, label = "ring")
    Box(
        modifier
            .size(40.dp)
            .clip(CircleShape)
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = onCheckedChange),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(23.dp)
                .clip(CircleShape)
                .background(fill)
                .border(1.5.dp, ring, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedVisibility(visible = checked, enter = scaleIn() + fadeIn(), exit = fadeOut()) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = LimeInk, modifier = Modifier.size(14.dp))
            }
        }
    }
}

@Composable
fun SubjectDot(shade: Int, size: Dp = 10.dp) {
    Box(Modifier.size(size).clip(CircleShape).background(subjectShade(shade)))
}

@Composable
fun Badge(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

@Composable
fun EmptyState(title: String, message: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 40.dp, vertical = 44.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(12.dp))
            TextButton(onClick = onAction) { Text(actionLabel, style = MaterialTheme.typography.labelLarge) }
        }
    }
}

/** Pill segmented control with an elevated active pill inside a rounded track. */
@Composable
fun SegmentedControl(options: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(4.dp),
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            val bg by animateColorAsState(
                if (selected) MaterialTheme.colorScheme.surfaceBright else Color.Transparent,
                label = "segment",
            )
            Box(
                Modifier
                    .weight(1f)
                    .then(if (selected) Modifier.shadow(2.dp, CircleShape) else Modifier)
                    .clip(CircleShape)
                    .background(bg)
                    .clickable { onSelect(index) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun DayStrip(
    selected: Set<Int>,
    onToggle: (Int) -> Unit,
    modifier: Modifier = Modifier,
    today: Int? = null,
    marked: Set<Int> = emptySet(),
    circleSize: Dp = 42.dp,
    shortLabels: Boolean = false,
) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        for (day in 1..7) {
            val isSelected = day in selected
            val bg by animateColorAsState(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent, label = "day-bg")
            val fg by animateColorAsState(
                when {
                    isSelected -> MaterialTheme.colorScheme.onPrimary
                    day == today -> MaterialTheme.colorScheme.onSurface
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
                label = "day-fg",
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier
                        .size(circleSize)
                        .clip(CircleShape)
                        .background(bg)
                        .then(
                            if (!isSelected && day == today) Modifier.border(1.25.dp, MaterialTheme.colorScheme.outline, CircleShape)
                            else Modifier
                        )
                        .clickable { onToggle(day) },
                    contentAlignment = Alignment.Center,
                ) {
                    val label = dayName(day, short = true)
                    Text(
                        if (shortLabels) label.take(2) else label,
                        style = MaterialTheme.typography.labelMedium,
                        color = fg,
                    )
                }
                if (marked.isNotEmpty() || today != null) {
                    Spacer(Modifier.height(4.dp))
                    Box(
                        Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(if (day in marked) MaterialTheme.colorScheme.onSurface else Color.Transparent)
                    )
                }
            }
        }
    }
}

@Composable
fun ClassRow(entry: ScheduleEntry, onClick: () -> Unit, dimmed: Boolean = false, badge: String? = null) {
    val category = SubjectCategory.from(entry.category)
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .alpha(if (dimmed) 0.45f else 1f)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CategorySvgTile(iconRes = category.iconRes, shade = entry.shade)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(entry.subjectName, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val details = listOf(entry.subjectCode, entry.room).filter { it.isNotBlank() }.joinToString(" · ")
            if (details.isNotEmpty()) {
                Text(details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
        }
        Spacer(Modifier.width(8.dp))
        if (badge != null) {
            Badge(badge)
        } else {
            Column(horizontalAlignment = Alignment.End) {
                Text(formatTime(entry.session.startMinute), style = MaterialTheme.typography.labelLarge)
                Text(
                    formatTime(entry.session.endMinute),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun TaskRow(
    entry: TaskEntry,
    today: LocalDate,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit,
    showSubject: Boolean = true,
) {
    val task = entry.task
    val kind = TaskKind.from(task.kind)
    val titleColor by animateColorAsState(
        if (task.isDone) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
        label = "task-title",
    )
    val primaryColor = MaterialTheme.colorScheme.onSurface
    val subtitle = buildAnnotatedString {
        val parts = mutableListOf<String>()
        if (showSubject && entry.subjectName != null) parts += entry.subjectName
        parts += kind.label
        append(parts.joinToString(" · "))
        dueLabel(task.dueEpochDay, today)?.let { due ->
            append(" · ")
            if (!task.isDone && isOverdue(task.dueEpochDay, today)) {
                withStyle(SpanStyle(color = primaryColor, fontWeight = FontWeight.SemiBold)) { append(due) }
            } else {
                append(due)
            }
        }
    }

    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .heightIn(min = 60.dp)
            .padding(start = 8.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RoundCheck(checked = task.isDone, onCheckedChange = onToggle)
        Spacer(Modifier.width(6.dp))
        Column(Modifier.weight(1f).padding(vertical = 4.dp)) {
            Text(
                task.title,
                style = MaterialTheme.typography.bodyLarge,
                color = titleColor,
                textDecoration = if (task.isDone) TextDecoration.LineThrough else null,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        CategorySvgTile(
            iconRes = kind.iconRes(),
            shade = entry.shade ?: 1,
            size = 34.dp,
            iconSize = 16.dp,
        )
    }
}

data class FloatingTabItem(
    val route: String,
    val label: String,
    @DrawableRes val iconRes: Int,
)

/**
 * Floating frosted-glass pill navigation bar with a spring-animated sliding
 * electric-lime indicator pill and a centered quick-add "+" task button.
 */
@Composable
fun FloatingPillNavBar(
    leftTabs: List<FloatingTabItem>,
    rightTabs: List<FloatingTabItem>,
    selectedRoute: String?,
    hazeState: HazeState,
    onSelectTab: (String) -> Unit,
    onQuickAddClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalDarkTheme.current
    val hazeStyle = remember(isDark) {
        val glassTint = if (isDark) Color(0xFF161619).copy(alpha = 0.66f) else Color.White.copy(alpha = 0.72f)
        HazeStyle(
            backgroundColor = if (isDark) Color(0xFF0D0D0F) else Color(0xFFF7F7F8),
            tints = listOf(HazeTint(glassTint)),
            blurRadius = 16.dp,
            noiseFactor = 0f,
        )
    }
    val glassBorder = remember(isDark) {
        Brush.verticalGradient(
            if (isDark) {
                listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.06f))
            } else {
                listOf(Color.White.copy(alpha = 0.95f), Color.Black.copy(alpha = 0.09f))
            }
        )
    }

    val activeSlot = when (selectedRoute) {
        leftTabs.getOrNull(0)?.route -> 0
        leftTabs.getOrNull(1)?.route -> 1
        rightTabs.getOrNull(0)?.route -> 3
        rightTabs.getOrNull(1)?.route -> 4
        else -> 0
    }

    Box(
        modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 22.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .shadow(
                    elevation = if (isDark) 14.dp else 16.dp,
                    shape = CircleShape,
                    ambientColor = Color.Black.copy(alpha = if (isDark) 0.50f else 0.16f),
                    spotColor = Color.Black.copy(alpha = if (isDark) 0.50f else 0.16f),
                )
                .clip(CircleShape)
                .hazeChild(
                    state = hazeState,
                    style = hazeStyle,
                )
                .border(1.dp, glassBorder, CircleShape)
                .padding(horizontal = 10.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            val slotWidth = maxWidth / 5
            val pillSize = 46.dp
            val indicatorOffsetState = animateDpAsState(
                targetValue = slotWidth * activeSlot + (slotWidth - pillSize) / 2,
                animationSpec = spring(
                    dampingRatio = 0.78f,
                    stiffness = 520f,
                ),
                label = "nav-pill-offset",
            )

            // Sliding electric-lime indicator circle; offset read deferred to layout phase
            Box(
                Modifier
                    .offset { IntOffset(indicatorOffsetState.value.roundToPx(), 0) }
                    .size(pillSize)
                    .clip(CircleShape)
                    .background(LimeAccent)
            )

            Row(
                Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                leftTabs.forEach { tab ->
                    PillNavButton(
                        tab = tab,
                        selected = selectedRoute == tab.route,
                        onClick = { onSelectTab(tab.route) },
                        modifier = Modifier.weight(1f),
                    )
                }

                // Centered "+" quick-add button (slot 2, tasks only)
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                            .clickable(onClick = onQuickAddClick),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Filled.Add,
                            contentDescription = "Quick add task",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }

                rightTabs.forEach { tab ->
                    PillNavButton(
                        tab = tab,
                        selected = selectedRoute == tab.route,
                        onClick = { onSelectTab(tab.route) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun PillNavButton(
    tab: FloatingTabItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val iconScaleState = animateFloatAsState(
        targetValue = if (selected) 1.08f else 1.0f,
        animationSpec = spring(
            dampingRatio = 0.76f,
            stiffness = 520f,
        ),
        label = "tab-scale",
    )
    val tint by animateColorAsState(
        if (selected) LimeInk else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "tab-tint",
    )
    Box(
        modifier.fillMaxHeight(),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(46.dp)
                .clip(CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(tab.iconRes),
                contentDescription = tab.label,
                tint = tint,
                modifier = Modifier
                    .size(22.dp)
                    .graphicsLayer {
                        val s = iconScaleState.value
                        scaleX = s
                        scaleY = s
                    },
            )
        }
    }
}

/** Quick-add sheet launched from the centered "+" button. Strictly for tasks only. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAddTaskSheet(
    onDismiss: () -> Unit,
    onAddTask: (title: String, kind: TaskKind, dueEpochDay: Long?) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("") }
    var selectedKind by remember { mutableStateOf(TaskKind.Assignment) }
    var dueOffsetDays by remember { mutableStateOf<Long?>(0L) }

    fun submit() {
        val clean = title.trim()
        if (clean.isEmpty()) return
        val due = dueOffsetDays?.let { LocalDate.now().toEpochDay() + it }
        onAddTask(clean, selectedKind, due)
        onDismiss()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.card,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Text("Quick Add Task", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(14.dp))

            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                BasicTextField(
                    value = title,
                    onValueChange = { title = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(onDone = { submit() }),
                    modifier = Modifier.fillMaxWidth(),
                    decorationBox = { inner ->
                        if (title.isEmpty()) {
                            Text("What do you need to get done?", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        inner()
                    },
                )
            }

            Spacer(Modifier.height(14.dp))

            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TaskKind.entries.forEach { k ->
                    val active = selectedKind == k
                    Row(
                        Modifier
                            .clip(CircleShape)
                            .background(if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { selectedKind = k }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painter = painterResource(k.iconRes()),
                            contentDescription = null,
                            tint = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            k.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0L to "Today", 1L to "Tomorrow", null to "No date").forEach { (offset, label) ->
                    val active = dueOffsetDays == offset
                    Text(
                        label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { dueOffsetDays = offset }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            Button(
                onClick = ::submit,
                enabled = title.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
                Text("Add Task", style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}

@Composable
fun FormTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    minLines: Int = 1,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.Sentences,
) {
    val textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface)
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 15.dp),
        textStyle = textStyle,
        singleLine = singleLine,
        minLines = minLines,
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        keyboardOptions = KeyboardOptions(capitalization = capitalization),
        decorationBox = { inner ->
            Box {
                if (value.isEmpty()) {
                    Text(placeholder, style = textStyle.copy(color = MaterialTheme.colorScheme.outline))
                }
                inner()
            }
        },
    )
}
