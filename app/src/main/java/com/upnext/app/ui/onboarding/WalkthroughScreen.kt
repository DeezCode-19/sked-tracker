package com.upnext.app.ui.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.upnext.app.ui.theme.AlloRoundedFamily
import com.upnext.app.ui.theme.LimeAccent
import com.upnext.app.ui.theme.LimeDeep
import com.upnext.app.ui.theme.LimeInk
import com.upnext.app.ui.theme.LimeLight
import com.upnext.app.ui.theme.LimeMuted
import com.upnext.app.ui.theme.MonoBlack
import com.upnext.app.ui.theme.MonoWhite
import com.upnext.app.ui.theme.card
import kotlinx.coroutines.launch

private data class WalkthroughPage(
    val kicker: String,
    val title: String,
    val description: String,
)

private val Pages = listOf(
    WalkthroughPage(
        kicker = "100% OFFLINE OCR",
        title = "Upload your COR",
        description = "Drop a screenshot of your COR or class schedule. Sked Tracker reads subjects, days, times, and rooms locally so you can import them in one tap.",
    ),
    WalkthroughPage(
        kicker = "LIVE SCHEDULE",
        title = "Always know what is next",
        description = "Your Today screen shows your next class, compact exam countdown pills, and automatic reminders before class starts.",
    ),
    WalkthroughPage(
        kicker = "TASKS & ATTENDANCE",
        title = "Track tasks and absences",
        description = "Tap the center + button anytime for a quick task, and log Present, Late, or Absent per subject to watch your remaining absence limit.",
    ),
    WalkthroughPage(
        kicker = "WIDGETS & BACKUP",
        title = "Offline and ready to share",
        description = "Add 6 home screen widgets, upload your profile picture in Settings, and share your class schedule file with classmates.",
    ),
)

@Composable
fun WalkthroughScreen(onFinish: () -> Unit) {
    val pagerState = rememberPagerState(pageCount = { Pages.size })
    val scope = rememberCoroutineScope()
    val isLast = pagerState.currentPage == Pages.lastIndex

    BackHandler(enabled = pagerState.currentPage > 0) {
        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Top bar: slide counter on left, Skip button on right
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                "${pagerState.currentPage + 1} of ${Pages.size}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 6.dp),
            )
            TextButton(onClick = onFinish) {
                Text(
                    "Skip",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Swipeable pages
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) { pageIndex ->
            val page = Pages[pageIndex]
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                WalkthroughIllustration(pageIndex)

                Spacer(Modifier.height(32.dp))

                Text(
                    page.kicker,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = LimeInk,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(LimeAccent)
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                )

                Spacer(Modifier.height(14.dp))

                Text(
                    page.title,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = AlloRoundedFamily,
                        fontWeight = FontWeight.Black,
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    page.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 6.dp),
                )
            }
        }

        // Bottom controls: dot indicators + Next / Get Started button
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(Pages.size) { idx ->
                    val active = idx == pagerState.currentPage
                    val dotW by animateDpAsState(if (active) 26.dp else 8.dp, label = "dotW")
                    val dotColor by animateColorAsState(
                        if (active) LimeAccent else MaterialTheme.colorScheme.outlineVariant,
                        label = "dotColor",
                    )
                    Box(
                        Modifier
                            .height(8.dp)
                            .width(dotW)
                            .clip(CircleShape)
                            .background(dotColor)
                            .clickable {
                                scope.launch { pagerState.animateScrollToPage(idx) }
                            }
                    )
                }
            }

            Spacer(Modifier.height(22.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (pagerState.currentPage > 0) {
                    TextButton(
                        onClick = {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                        },
                        modifier = Modifier.height(52.dp),
                    ) {
                        Text("Back", style = MaterialTheme.typography.labelLarge)
                    }
                }
                Button(
                    onClick = {
                        if (isLast) {
                            onFinish()
                        } else {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                        }
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LimeAccent,
                        contentColor = LimeInk,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                ) {
                    Text(
                        if (isLast) "Start using Sked Tracker" else "Next",
                        style = MaterialTheme.typography.titleSmall,
                        color = LimeInk,
                    )
                }
            }
        }
    }
}

@Composable
private fun WalkthroughIllustration(pageIndex: Int) {
    when (pageIndex) {
        0 -> {
            // Slide 1: Upload COR preview card
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(MaterialTheme.colorScheme.card)
                    .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(26.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("COR_2ndSem.png", style = MaterialTheme.typography.labelLarge)
                    Text(
                        "3 detected",
                        style = MaterialTheme.typography.labelSmall,
                        color = LimeInk,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(LimeAccent)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                WalkthroughCorRow("Web Development", "IS 204 · MWF 9:00 AM · Lab 302")
                WalkthroughCorRow("Database Systems", "IS 208 · TTh 1:00 PM · Room 204")
                WalkthroughCorRow("HCI Design", "IS 212 · MWF 3:00 PM · Room 108")
            }
        }

        1 -> {
            // Slide 2: Up Next lime card + 1-line countdown pill
            Column(
                Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(Brush.linearGradient(listOf(LimeLight, LimeAccent, LimeDeep)))
                        .padding(20.dp),
                ) {
                    Text("Up Next", style = MaterialTheme.typography.labelMedium, color = LimeMuted)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "in 15 min",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontFamily = AlloRoundedFamily,
                            fontWeight = FontWeight.Black,
                        ),
                        color = LimeInk,
                    )
                    Text("Web Development", style = MaterialTheme.typography.titleMedium, color = LimeInk)
                    Text("9:00 AM - 10:30 AM · Lab 302", style = MaterialTheme.typography.bodySmall, color = LimeMuted)
                }
                Row(
                    Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.card)
                        .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                        .padding(start = 6.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "4d left",
                        style = MaterialTheme.typography.labelSmall,
                        color = LimeInk,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(LimeAccent)
                            .padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Midterm Exam", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        2 -> {
            // Slide 3: Absence Tracker + Quick-Add hint
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(MaterialTheme.colorScheme.card)
                    .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(26.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Absences: 1 / 5", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "4 left",
                        style = MaterialTheme.typography.labelSmall,
                        color = LimeInk,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(LimeAccent)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(0.2f)
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(LimeAccent),
                    )
                }
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        "Present",
                        style = MaterialTheme.typography.labelMedium,
                        color = LimeInk,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(LimeAccent)
                            .padding(vertical = 8.dp),
                    )
                    Text(
                        "Late",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(vertical = 8.dp),
                    )
                    Text(
                        "Absent",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.error.copy(alpha = 0.12f))
                            .padding(vertical = 8.dp),
                    )
                }
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Filled.Add,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Text(
                        "Tap + in the bottom bar for instant tasks",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        else -> {
            // Slide 4: 6 Widgets + Offline Sharing preview
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(
                    Modifier
                        .weight(1f)
                        .height(148.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(LimeAccent)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("UP NEXT", style = MaterialTheme.typography.labelSmall, color = LimeMuted)
                    Column {
                        Text(
                            "in 15m",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                            color = LimeInk,
                        )
                        Text("Lab 302", style = MaterialTheme.typography.bodySmall, color = LimeMuted)
                    }
                }
                Column(
                    Modifier
                        .weight(1f)
                        .height(148.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(MonoBlack)
                        .border(0.75.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("6 WIDGETS", style = MaterialTheme.typography.labelSmall, color = Color(0xFF9A9AA3))
                    Column {
                        Text(
                            "100%",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                            color = MonoWhite,
                        )
                        Text("Offline & shareable", style = MaterialTheme.typography.bodySmall, color = LimeAccent)
                    }
                }
            }
        }
    }
}

@Composable
private fun WalkthroughCorRow(title: String, meta: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(LimeAccent),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Filled.Check,
                contentDescription = null,
                tint = LimeInk,
                modifier = Modifier.size(14.dp),
            )
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(meta, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
