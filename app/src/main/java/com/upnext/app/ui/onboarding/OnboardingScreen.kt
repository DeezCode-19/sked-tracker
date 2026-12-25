package com.upnext.app.ui.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import com.upnext.app.ui.theme.MonoBlack
import com.upnext.app.ui.theme.MonoWhite
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.upnext.app.ui.components.CategorySvgTile
import com.upnext.app.ui.components.DayStrip
import com.upnext.app.ui.components.FormTextField
import com.upnext.app.ui.components.GroupedSection
import com.upnext.app.ui.greetingText
import com.upnext.app.ui.initialsOf
import com.upnext.app.ui.theme.APP_NAME
import com.upnext.app.ui.theme.LimeAccent
import com.upnext.app.ui.theme.LimeDeep
import com.upnext.app.ui.theme.LimeInk
import com.upnext.app.ui.theme.LimeLight
import com.upnext.app.ui.theme.LimeMuted
import com.upnext.app.ui.theme.SubjectCategory
import com.upnext.app.ui.theme.card
import java.time.LocalDateTime

@Composable
fun OnboardingScreen(
    initialName: String = "",
    initialSemester: String = "School Year 2026",
    onFinish: (name: String, semester: String, schoolDays: Set<Int>, loadExamples: Boolean) -> Unit,
) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    var name by rememberSaveable { mutableStateOf(initialName) }
    var semester by rememberSaveable { mutableStateOf(initialSemester) }
    var schoolDays by rememberSaveable { mutableStateOf(listOf(1, 2, 3, 4, 5)) }
    var loadExamples by rememberSaveable { mutableStateOf(true) }

    BackHandler(enabled = step > 0) { step -= 1 }

    val (salutation, previewName) = greetingText(LocalDateTime.now(), name.ifBlank { "Al-dison Ahadain" })

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(16.dp))

        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(MonoBlack),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(Modifier.size(22.dp)) {
                        val h = size.height * 0.17f
                        val r = CornerRadius(h / 2f, h / 2f)
                        drawRoundRect(MonoWhite, Offset(size.width * 0.12f, size.height * 0.16f), Size(size.width * 0.56f, h), r)
                        drawRoundRect(LimeAccent, Offset(size.width * 0.30f, size.height * 0.42f), Size(size.width * 0.56f, h), r)
                        drawRoundRect(MonoWhite, Offset(size.width * 0.12f, size.height * 0.68f), Size(size.width * 0.40f, h), r)
                        drawCircle(LimeAccent, h / 2f, Offset(size.width * 0.77f, size.height * 0.68f + h / 2f))
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(APP_NAME, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                    Text("Schedule & Tasks", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(3) { index ->
                    val active = index == step
                    Box(
                        Modifier
                            .height(6.dp)
                            .width(if (active) 24.dp else 8.dp)
                            .clip(CircleShape)
                            .background(if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                    )
                }
            }
        }

        Spacer(Modifier.height(28.dp))

        Box(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            AnimatedContent(targetState = step, label = "onboarding-step") { currentStep ->
                when (currentStep) {
                    0 -> NameStep(
                        name = name,
                        onNameChange = { name = it },
                        salutation = salutation,
                        previewName = previewName,
                    )
                    1 -> WeekStep(
                        semester = semester,
                        onSemesterChange = { semester = it },
                        schoolDays = schoolDays.toSet(),
                        onToggleDay = { day ->
                            val set = schoolDays.toMutableSet()
                            if (day in set && set.size > 1) set.remove(day) else set.add(day)
                            schoolDays = set.sorted()
                        },
                    )
                    else -> CategoriesStep(
                        loadExamples = loadExamples,
                        onToggleExamples = { loadExamples = it },
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            Modifier.fillMaxWidth().padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (step > 0) {
                TextButton(onClick = { step -= 1 }) {
                    Text("Back", style = MaterialTheme.typography.titleSmall)
                }
            }
            Button(
                onClick = {
                    if (step < 2) {
                        step += 1
                    } else {
                        onFinish(name, semester, schoolDays.toSet(), loadExamples)
                    }
                },
                enabled = step != 0 || name.isNotBlank(),
                modifier = Modifier.weight(1f).height(54.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
                Text(
                    if (step < 2) "Continue" else "Get Started",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

@Composable
private fun NameStep(
    name: String,
    onNameChange: (String) -> Unit,
    salutation: String,
    previewName: String,
) {
    Column {
        Text(
            "Stay ahead of every class and deadline.",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "First, what should we call you? We will use this for your daily greeting.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(22.dp))

        Row(
            Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.large)
                .background(Brush.linearGradient(listOf(LimeLight, LimeAccent, LimeDeep)))
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(LimeInk.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(initialsOf(previewName), style = MaterialTheme.typography.titleSmall, color = LimeInk)
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text(salutation, style = MaterialTheme.typography.bodySmall, color = LimeMuted)
                Text(previewName, style = MaterialTheme.typography.titleLarge, color = LimeInk)
            }
        }

        Spacer(Modifier.height(20.dp))

        GroupedSection(header = "Your Name", modifier = Modifier.padding(horizontal = 0.dp)) {
            FormTextField(
                value = name,
                onValueChange = onNameChange,
                placeholder = "e.g. Al-dison Ahadain",
                capitalization = KeyboardCapitalization.Words,
            )
        }
    }
}

@Composable
private fun WeekStep(
    semester: String,
    onSemesterChange: (String) -> Unit,
    schoolDays: Set<Int>,
    onToggleDay: (Int) -> Unit,
) {
    Column {
        Text(
            "Set up your school week.",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Works for junior high, senior high, and any college program.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(24.dp))

        Column(
            Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.card)
                .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium)
                .padding(16.dp),
        ) {
            Text("Active School Days", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(14.dp))
            DayStrip(
                selected = schoolDays,
                onToggle = onToggleDay,
                circleSize = 38.dp,
                shortLabels = true,
            )
        }

        Spacer(Modifier.height(16.dp))

        GroupedSection(header = "Grade or Current Term", modifier = Modifier.padding(horizontal = 0.dp)) {
            FormTextField(
                value = semester,
                onValueChange = onSemesterChange,
                placeholder = "e.g. Grade 9 or 2nd Sem 2026",
                capitalization = KeyboardCapitalization.Words,
            )
        }
    }
}

@Composable
private fun CategoriesStep(
    loadExamples: Boolean,
    onToggleExamples: (Boolean) -> Unit,
) {
    val examples = listOf(
        Triple(SubjectCategory.Math, "Mathematics", "MATH 101 · Room 204"),
        Triple(SubjectCategory.Science, "General Science", "SCI 102 · Lab 3"),
        Triple(SubjectCategory.Languages, "English & Literature", "ENG 101 · Room 108"),
        Triple(SubjectCategory.Social, "World History", "HIST 105 · Room 310"),
    )

    Column {
        Text(
            "Flexible categories for any student.",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Math, Science, Languages, Social, Arts, Tech, PE, and General. Each comes with its own SVG icon.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(18.dp))

        Column(
            Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.card)
                .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            examples.forEach { (category, title, subtitle) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CategorySvgTile(iconRes = category.iconRes, shade = category.defaultShade)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        category.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Row(
            Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.card)
                .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium)
                .clickable { onToggleExamples(!loadExamples) }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("Pre-load sample classes and tasks", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    "Recommended so you can explore right away.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(12.dp))
            Switch(
                checked = loadExamples,
                onCheckedChange = onToggleExamples,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = LimeInk,
                    checkedTrackColor = LimeAccent,
                ),
            )
        }
    }
}
