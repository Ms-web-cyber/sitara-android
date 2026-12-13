package com.sitara.assistant.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.sitara.assistant.data.prefs.AppSettings

// Roamies-inspired LED palette: deep ink teal, mint glow, muted cool text.
val SitaraBg = Color(0xFF051214)
val SitaraBgRaised = Color(0xFF071A1C)
val SitaraPanel = Color(0xFF0A2224)
val SitaraPanelHi = Color(0xFF0D2C2E)
val SitaraInk = Color(0xFFE8FFFA)
val SitaraInk2 = Color(0xFFB4D8D1)
val SitaraInk3 = Color(0xFF7FA8A2)
val SitaraLine = Color(0xFF1D4A48)
val SitaraLineHi = Color(0xFF2F7C74)
val SitaraMint = Color(0xFF78FFE2)
val SitaraMintHi = Color(0xFFA8FFED)
val SitaraDanger = Color(0xFFFFB4A8)
val SitaraWarning = Color(0xFFFFD28A)
val SitaraInfo = Color(0xFF9FD8FF)

val LocalSitaraAccent = staticCompositionLocalOf { SitaraMint }
val LocalSitaraDark = staticCompositionLocalOf { true }

fun accentColor(name: String): Color = when (name) {
    "ice" -> SitaraInfo
    "amber" -> SitaraWarning
    "rose" -> Color(0xFFFFB4C8)
    else -> SitaraMint
}

private fun accentForLight(name: String): Color = when (name) {
    "ice" -> Color(0xFF1465B4)
    "amber" -> Color(0xFF8A5900)
    "rose" -> Color(0xFFA83A5C)
    else -> Color(0xFF087A66)
}

private val SitaraType = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        letterSpacing = 3.sp,
        lineHeight = 38.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        letterSpacing = 1.sp,
        lineHeight = 30.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        letterSpacing = 0.6.sp,
        lineHeight = 25.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        letterSpacing = 0.8.sp,
        lineHeight = 16.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 12.sp,
        lineHeight = 17.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        letterSpacing = 1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        letterSpacing = 0.6.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        letterSpacing = 0.4.sp
    )
)


@Composable
fun SitaraTheme(settings: AppSettings, content: @Composable () -> Unit) {
    val dark = when (settings.themeMode) {
        "light" -> false
        "system" -> isSystemInDarkTheme()
        else -> true
    }
    val accent = if (dark) accentColor(settings.accent) else accentForLight(settings.accent)

    val scheme = if (dark) {
        darkColorScheme(
            primary = accent,
            onPrimary = Color(0xFF032722),
            primaryContainer = Color(0xFF0B3B36),
            onPrimaryContainer = accent,
            secondary = SitaraInk2,
            onSecondary = SitaraBg,
            background = SitaraBg,
            onBackground = SitaraInk,
            surface = SitaraBgRaised,
            onSurface = SitaraInk,
            surfaceVariant = SitaraPanel,
            onSurfaceVariant = SitaraInk2,
            surfaceContainer = SitaraPanel,
            surfaceContainerHigh = SitaraPanelHi,
            outline = SitaraLine,
            outlineVariant = SitaraLineHi,
            error = SitaraDanger,
            onError = Color(0xFF3A0A00)
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = Color.White,
            primaryContainer = Color(0xFFD3F6EE),
            onPrimaryContainer = Color(0xFF06211D),
            secondary = Color(0xFF3C625C),
            onSecondary = Color.White,
            background = Color(0xFFF3FBF9),
            onBackground = Color(0xFF06211D),
            surface = Color.White,
            onSurface = Color(0xFF06211D),
            surfaceVariant = Color(0xFFE4F4F0),
            onSurfaceVariant = Color(0xFF3C625C),
            surfaceContainer = Color(0xFFEAF7F3),
            surfaceContainerHigh = Color(0xFFDFF1EC),
            outline = Color(0xFFB7D8D2),
            outlineVariant = Color(0xFFD5EAE6),
            error = Color(0xFFB3261E)
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity
            if (activity != null) {
                val controller = WindowCompat.getInsetsController(activity.window, view)
                controller.isAppearanceLightStatusBars = !dark
                controller.isAppearanceLightNavigationBars = !dark
            }
        }
    }

    CompositionLocalProvider(
        LocalSitaraAccent provides accent,
        LocalSitaraDark provides dark
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = SitaraType,
            content = content
        )
    }
}
