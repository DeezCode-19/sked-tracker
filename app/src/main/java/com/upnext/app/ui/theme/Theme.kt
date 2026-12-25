package com.upnext.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.upnext.app.R

const val APP_NAME = "Sked Tracker"
const val APP_VERSION = "1.0.0"

/*
 * Monochrome + Electric Lime palette:
 * - LimeAccent  #DCF473 (hero card, active nav highlight, switches, progress)
 * - LimeDeep    #CBE856 (subtle hero gradient end)
 * - LimeInk     #141416 (crisp charcoal ink on lime)
 * - LimeMuted   #424A1F (secondary label ink on lime)
 */
val MonoWhite = Color(0xFFFFFFFF)
val MonoOffWhite = Color(0xFFF7F7F8)
val MonoBlack = Color(0xFF141416)
val MonoMutedLight = Color(0xFF76767C)
val MonoMutedDark = Color(0xFF9A9AA2)

val LimeAccent = Color(0xFFDCF473)
val LimeLight = Color(0xFFE7FB8A)
val LimeDeep = Color(0xFFCDE957)
val LimeInk = Color(0xFF141416)
val LimeMuted = Color(0xFF434C1E)

val LocalDarkTheme = staticCompositionLocalOf { false }

/**
 * Allo Variable typeface with Roundness (ROND) locked to 100 and weights up to 900 (Black).
 */
@OptIn(ExperimentalTextApi::class)
val AlloRoundedFamily = FontFamily(
    Font(
        resId = R.font.allo_variable,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(450),
            FontVariation.Setting("ROND", 100f),
        ),
    ),
    Font(
        resId = R.font.allo_variable,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(550),
            FontVariation.Setting("ROND", 100f),
        ),
    ),
    Font(
        resId = R.font.allo_variable,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(680),
            FontVariation.Setting("ROND", 100f),
        ),
    ),
    Font(
        resId = R.font.allo_variable,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(800),
            FontVariation.Setting("ROND", 100f),
        ),
    ),
    Font(
        resId = R.font.allo_variable,
        weight = FontWeight.Black,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(900),
            FontVariation.Setting("ROND", 100f),
        ),
    ),
)

private val LightColors = lightColorScheme(
    primary = MonoBlack,
    onPrimary = MonoWhite,
    primaryContainer = LimeAccent,
    onPrimaryContainer = LimeInk,
    secondary = Color(0xFF3A3A3E),
    onSecondary = MonoWhite,
    secondaryContainer = Color(0xFFF2F2F4),
    onSecondaryContainer = MonoBlack,
    tertiary = LimeAccent,
    onTertiary = LimeInk,
    background = MonoOffWhite,
    onBackground = MonoBlack,
    surface = MonoOffWhite,
    onSurface = MonoBlack,
    surfaceVariant = Color(0xFFF0F0F2),
    onSurfaceVariant = MonoMutedLight,
    surfaceTint = Color.Transparent,
    outline = Color(0xFFD4D4D8),
    outlineVariant = Color(0xFFEAEAEF),
    error = Color(0xFF2C2C30),
    onError = MonoWhite,
    inverseSurface = MonoBlack,
    inverseOnSurface = MonoWhite,
    inversePrimary = LimeAccent,
    surfaceBright = MonoWhite,
    surfaceContainerLowest = MonoWhite,
    surfaceContainerLow = MonoWhite,
    surfaceContainer = MonoWhite,
    surfaceContainerHigh = MonoWhite,
    surfaceContainerHighest = Color(0xFFEBEBEE),
)

private val DarkColors = darkColorScheme(
    primary = MonoWhite,
    onPrimary = Color(0xFF111113),
    primaryContainer = LimeAccent,
    onPrimaryContainer = LimeInk,
    secondary = Color(0xFFD4D4D8),
    onSecondary = Color(0xFF111113),
    secondaryContainer = Color(0xFF232328),
    onSecondaryContainer = MonoWhite,
    tertiary = LimeAccent,
    onTertiary = LimeInk,
    background = Color(0xFF0D0D0F),
    onBackground = MonoWhite,
    surface = Color(0xFF0D0D0F),
    onSurface = MonoWhite,
    surfaceVariant = Color(0xFF202024),
    onSurfaceVariant = MonoMutedDark,
    surfaceTint = Color.Transparent,
    outline = Color(0xFF3A3A42),
    outlineVariant = Color(0xFF26262B),
    error = Color(0xFFE4E4E7),
    onError = Color(0xFF111113),
    inverseSurface = MonoWhite,
    inverseOnSurface = Color(0xFF111113),
    inversePrimary = LimeAccent,
    surfaceBright = Color(0xFF2B2B30),
    surfaceContainerLowest = Color(0xFF17171A),
    surfaceContainerLow = Color(0xFF17171A),
    surfaceContainer = Color(0xFF17171A),
    surfaceContainerHigh = Color(0xFF202024),
    surfaceContainerHighest = Color(0xFF2A2A2F),
)

val ColorScheme.card: Color get() = surfaceContainerLowest

private val AppTypography = Typography(
    displaySmall = TextStyle(fontFamily = AlloRoundedFamily, fontSize = 38.sp, lineHeight = 43.sp, fontWeight = FontWeight.Black, letterSpacing = (-0.9).sp),
    headlineLarge = TextStyle(fontFamily = AlloRoundedFamily, fontSize = 29.sp, lineHeight = 35.sp, fontWeight = FontWeight.Black, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontFamily = AlloRoundedFamily, fontSize = 25.sp, lineHeight = 31.sp, fontWeight = FontWeight.Black, letterSpacing = (-0.4).sp),
    headlineSmall = TextStyle(fontFamily = AlloRoundedFamily, fontSize = 21.sp, lineHeight = 27.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp),
    titleLarge = TextStyle(fontFamily = AlloRoundedFamily, fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.25).sp),
    titleMedium = TextStyle(fontFamily = AlloRoundedFamily, fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.2).sp),
    titleSmall = TextStyle(fontFamily = AlloRoundedFamily, fontSize = 14.5.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontFamily = AlloRoundedFamily, fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.Medium),
    bodyMedium = TextStyle(fontFamily = AlloRoundedFamily, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontFamily = AlloRoundedFamily, fontSize = 12.5.sp, lineHeight = 17.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontFamily = AlloRoundedFamily, fontSize = 13.5.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontFamily = AlloRoundedFamily, fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontFamily = AlloRoundedFamily, fontSize = 11.sp, lineHeight = 15.sp, fontWeight = FontWeight.SemiBold),
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

private val ShadesLight = listOf(Color(0xFF141416), Color(0xFF2E2E33), Color(0xFF47474E), Color(0xFF63636B), Color(0xFF82828A))
private val ShadesDark = listOf(Color(0xFFFFFFFF), Color(0xFFE4E4E7), Color(0xFFD4D4D8), Color(0xFFB4B4BC), Color(0xFF9A9AA2))

const val SHADE_COUNT = 5

@Composable
fun subjectShade(index: Int): Color {
    val list = if (LocalDarkTheme.current) ShadesDark else ShadesLight
    return list[index.mod(SHADE_COUNT)]
}

@Composable
fun subjectTileBg(index: Int): Color {
    return if (LocalDarkTheme.current) Color(0xFF242429) else Color(0xFFF3F3F5)
}

@Composable
fun UpNextTheme(dark: Boolean = false, content: @Composable () -> Unit) {
    val scheme = if (dark) DarkColors else LightColors
    CompositionLocalProvider(LocalDarkTheme provides dark) {
        MaterialTheme(
            colorScheme = scheme,
            typography = AppTypography,
            shapes = AppShapes,
        ) {
            // Ensure Text inside raw Box/Column cards always inherits white in dark mode, never default black.
            CompositionLocalProvider(LocalContentColor provides scheme.onSurface, content = content)
        }
    }
}
