package com.upnext.app.ui.onboarding

import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.upnext.app.ui.theme.AlloRoundedFamily
import com.upnext.app.ui.theme.LimeAccent
import com.upnext.app.ui.theme.LocalDarkTheme
import com.upnext.app.ui.theme.MonoBlack
import com.upnext.app.ui.theme.MonoWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val AppleExpoOut = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
private val AppleSmooth = CubicBezierEasing(0.45f, 0f, 0.2f, 1f)

/**
 * Minimalist logo-morphing intro:
 * lime dot -> obsidian squircle -> staggered schedule bars & lime cue dot -> blur-up wordmark.
 */
@Composable
fun IntroScreen(onComplete: () -> Unit) {
    val dotAppear = remember { Animatable(0f) }
    val morph = remember { Animatable(0f) }
    val lift = remember { Animatable(0f) }
    val bar1 = remember { Animatable(0f) }
    val bar2 = remember { Animatable(0f) }
    val bar3 = remember { Animatable(0f) }
    val cueDot = remember { Animatable(0f) }
    val word1 = remember { Animatable(0f) }
    val word2 = remember { Animatable(0f) }
    val word3 = remember { Animatable(0f) }
    val subtitle = remember { Animatable(0f) }
    val exitAlpha = remember { Animatable(1f) }

    val isDark = LocalDarkTheme.current
    val bg = if (isDark) Color(0xFF0D0D0F) else MonoWhite

    LaunchedEffect(Unit) {
        delay(60)
        // 1. Lime dot pops into center
        dotAppear.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow),
        )
        // 2. Smooth shape morph: lime circle -> obsidian rounded squircle
        launch {
            morph.animateTo(1f, tween(640, easing = AppleSmooth))
        }
        delay(360)
        // 3. Gentle upward lift + staggered bars morph inside squircle
        launch {
            lift.animateTo(1f, tween(580, easing = AppleExpoOut))
        }
        launch { bar1.animateTo(1f, tween(420, easing = AppleExpoOut)) }
        delay(95)
        launch { bar2.animateTo(1f, tween(420, easing = AppleExpoOut)) }
        delay(95)
        launch { bar3.animateTo(1f, tween(420, easing = AppleExpoOut)) }
        delay(100)
        launch {
            cueDot.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMedium),
            )
        }
        // 4. Apple-style word-by-word blur-up reveal
        launch { word1.animateTo(1f, tween(520, easing = AppleExpoOut)) }
        delay(95)
        launch { word2.animateTo(1f, tween(520, easing = AppleExpoOut)) }
        delay(95)
        launch { word3.animateTo(1f, tween(520, easing = AppleExpoOut)) }
        delay(150)
        subtitle.animateTo(1f, tween(500, easing = AppleExpoOut))

        delay(620)
        exitAlpha.animateTo(0f, tween(220, easing = FastOutSlowInEasing))
        onComplete()
    }

    val m = morph.value
    val iconSize = lerp(28.dp, 108.dp, m)
    val cornerRadius = lerp(14.dp, 28.dp, m)
    val iconColor = lerp(LimeAccent, MonoBlack, m)
    val iconShape = RoundedCornerShape(cornerRadius)
    val shadowElev = lerp(4.dp, 20.dp, m)

    Box(
        Modifier
            .fillMaxSize()
            .background(bg)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onComplete,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(horizontal = 28.dp)
                .graphicsLayer {
                    alpha = exitAlpha.value
                    val s = 0.96f + 0.04f * exitAlpha.value
                    scaleX = s
                    scaleY = s
                },
        ) {
            // Fixed layout slot so icon morphing never shifts the wordmark below
            Box(
                Modifier
                    .size(124.dp)
                    .graphicsLayer {
                        translationY = -12.dp.toPx() * lift.value
                    },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier
                        .size(iconSize)
                        .graphicsLayer {
                            val s = dotAppear.value
                            scaleX = s
                            scaleY = s
                            alpha = s.coerceIn(0f, 1f)
                        }
                        .then(
                            if (!isDark) {
                                Modifier.shadow(
                                    elevation = shadowElev,
                                    shape = iconShape,
                                    ambientColor = Color.Black.copy(alpha = 0.22f),
                                    spotColor = Color.Black.copy(alpha = 0.22f),
                                )
                            } else {
                                Modifier
                            }
                        )
                        .clip(iconShape)
                        .background(iconColor)
                        .then(
                            if (isDark && m > 0.35f) {
                                Modifier.border(
                                    width = 1.dp,
                                    color = Color.White.copy(alpha = 0.10f * m),
                                    shape = iconShape,
                                )
                            } else {
                                Modifier
                            }
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (m > 0.35f) {
                        Canvas(
                            Modifier
                                .size(68.dp)
                                .graphicsLayer {
                                    alpha = ((m - 0.35f) / 0.65f).coerceIn(0f, 1f)
                                }
                        ) {
                            val h = size.height * 0.16f
                            val r = CornerRadius(h / 2f, h / 2f)

                            if (bar1.value > 0f) {
                                val w1 = size.width * (0.10f + 0.45f * bar1.value)
                                val x1 = size.width * (0.40f - 0.25f * bar1.value)
                                drawRoundRect(
                                    color = MonoWhite,
                                    topLeft = Offset(x1, size.height * 0.19f),
                                    size = Size(w1, h),
                                    cornerRadius = r,
                                )
                            }
                            if (bar2.value > 0f) {
                                val w2 = size.width * (0.10f + 0.45f * bar2.value)
                                val x2 = size.width * (0.47f - 0.17f * bar2.value)
                                drawRoundRect(
                                    color = LimeAccent,
                                    topLeft = Offset(x2, size.height * 0.42f),
                                    size = Size(w2, h),
                                    cornerRadius = r,
                                )
                            }
                            if (bar3.value > 0f) {
                                val w3 = size.width * (0.10f + 0.29f * bar3.value)
                                val x3 = size.width * (0.40f - 0.25f * bar3.value)
                                drawRoundRect(
                                    color = MonoWhite,
                                    topLeft = Offset(x3, size.height * 0.65f),
                                    size = Size(w3, h),
                                    cornerRadius = r,
                                )
                            }
                            if (cueDot.value > 0f) {
                                drawCircle(
                                    color = LimeAccent,
                                    radius = (h / 2f) * cueDot.value.coerceAtMost(1.15f),
                                    center = Offset(size.width * 0.75f, size.height * 0.65f + h / 2f),
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BlurWord("Meet", word1.value)
                BlurWord("Sked", word2.value)
                BlurWord("Tracker.", word3.value)
            }

            Spacer(Modifier.height(8.dp))

            val subBlur = ((1f - subtitle.value) * 8f).dp
            Text(
                text = "Your school day, clearly organized.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .graphicsLayer {
                        alpha = subtitle.value
                        translationY = (1f - subtitle.value) * 14.dp.toPx()
                    }
                    .then(
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && subBlur > 0.2.dp) {
                            Modifier.blur(subBlur)
                        } else {
                            Modifier
                        }
                    ),
            )
        }
    }
}

@Composable
private fun BlurWord(text: String, progress: Float) {
    val blurRadius = ((1f - progress) * 12f).dp
    Text(
        text = text,
        style = MaterialTheme.typography.headlineMedium.copy(
            fontFamily = AlloRoundedFamily,
            fontWeight = FontWeight.Black,
        ),
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier
            .graphicsLayer {
                alpha = progress
                translationY = (1f - progress) * 18.dp.toPx()
                val s = 0.96f + 0.04f * progress
                scaleX = s
                scaleY = s
            }
            .then(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurRadius > 0.2.dp) {
                    Modifier.blur(blurRadius)
                } else {
                    Modifier
                }
            ),
    )
}
