package com.m3e.miremote.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

const val PAL_DYNAMIC = 0
const val PAL_MI_BLUE = 1
const val PAL_TEAL = 2
const val PAL_CORAL = 3
const val PAL_INDIGO = 4

@Immutable
data class RemoteExtras(
    val powerRed: Color,
    val irGreen: Color,
    val isDark: Boolean
)

val LocalRemoteExtras = staticCompositionLocalOf {
    RemoteExtras(powerRed = Color(0xFFD93025), irGreen = Color(0xFF1E8E3E), isDark = false)
}

private val MiBlueLight = lightColorScheme(
    primary = Color(0xFF1B6EF3), onPrimary = Color.White,
    primaryContainer = Color(0xFFD4E3FF), onPrimaryContainer = Color(0xFF001C3B),
    secondary = Color(0xFF535F70), onSecondary = Color.White,
    secondaryContainer = Color(0xFFD8E2F6), onSecondaryContainer = Color(0xFF121C2E),
    tertiary = Color(0xFF3E6363), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFC6ECEB), onTertiaryContainer = Color(0xFF002020),
    background = Color(0xFFF5F8FF), onBackground = Color(0xFF171B24),
    surface = Color(0xFFF5F8FF), onSurface = Color(0xFF171B24),
    surfaceVariant = Color(0xFFDFE6F3), onSurfaceVariant = Color(0xFF434856),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEEF2FC),
    surfaceContainer = Color(0xFFE6ECF7),
    surfaceContainerHigh = Color(0xFFDFE6F3),
    surfaceContainerHighest = Color(0xFFD7DFEE),
    outlineVariant = Color(0xFFC3C8D6)
)

private val MiBlueDark = darkColorScheme(
    primary = Color(0xFFA5C8FF), onPrimary = Color(0xFF003063),
    primaryContainer = Color(0xFF00478D), onPrimaryContainer = Color(0xFFD4E3FF),
    secondary = Color(0xFFBAC7DC), onSecondary = Color(0xFF253140),
    secondaryContainer = Color(0xFF3B475C), onSecondaryContainer = Color(0xFFD8E2F6),
    tertiary = Color(0xFFA9D0CF), onTertiary = Color(0xFF133535),
    tertiaryContainer = Color(0xFF2D4B4B), onTertiaryContainer = Color(0xFFC6ECEB),
    background = Color(0xFF101319), onBackground = Color(0xFFE0E3EC),
    surface = Color(0xFF101319), onSurface = Color(0xFFE0E3EC),
    surfaceVariant = Color(0xFF262C38), onSurfaceVariant = Color(0xFFC2C7D6),
    surfaceContainerLowest = Color(0xFF0B0E13),
    surfaceContainerLow = Color(0xFF181C24),
    surfaceContainer = Color(0xFF1D222C),
    surfaceContainerHigh = Color(0xFF262C38),
    surfaceContainerHighest = Color(0xFF313846),
    outlineVariant = Color(0xFF424754)
)

private val TealLight = lightColorScheme(
    primary = Color(0xFF006A5E), onPrimary = Color.White,
    primaryContainer = Color(0xFF8EF7E5), onPrimaryContainer = Color(0xFF00201C),
    secondaryContainer = Color(0xFFCDE8E3), onSecondaryContainer = Color(0xFF07201C),
    tertiaryContainer = Color(0xFFC7E3FB), onTertiaryContainer = Color(0xFF001E30),
    background = Color(0xFFF3FAF9), onBackground = Color(0xFF161D1C),
    surface = Color(0xFFF3FAF9), onSurface = Color(0xFF161D1C),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFECF4F3),
    surfaceContainer = Color(0xFFE4EEED),
    surfaceContainerHigh = Color(0xFFDDE7E6),
    surfaceContainerHighest = Color(0xFFD5E0DF)
)

private val TealDark = darkColorScheme(
    primary = Color(0xFF6DDAC9), onPrimary = Color(0xFF003731),
    primaryContainer = Color(0xFF005047), onPrimaryContainer = Color(0xFF8EF7E5),
    secondaryContainer = Color(0xFF2E4946), onSecondaryContainer = Color(0xFFCBE8E3),
    tertiaryContainer = Color(0xFF2C455A), onTertiaryContainer = Color(0xFFC6E2FA),
    background = Color(0xFF0E1514), onBackground = Color(0xFFDDE4E3),
    surface = Color(0xFF0E1514), onSurface = Color(0xFFDDE4E3),
    surfaceContainerLowest = Color(0xFF090F0E),
    surfaceContainerLow = Color(0xFF151E1D),
    surfaceContainer = Color(0xFF192423),
    surfaceContainerHigh = Color(0xFF232E2D),
    surfaceContainerHighest = Color(0xFF2E3A39)
)

private val CoralLight = lightColorScheme(
    primary = Color(0xFFC74A1C), onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDBD0), onPrimaryContainer = Color(0xFF380D00),
    secondaryContainer = Color(0xFFFFDBD0), onSecondaryContainer = Color(0xFF2C160C),
    tertiaryContainer = Color(0xFFF0E4A9), onTertiaryContainer = Color(0xFF211B00),
    background = Color(0xFFFFF8F5), onBackground = Color(0xFF221A16),
    surface = Color(0xFFFFF8F5), onSurface = Color(0xFF221A16),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFDF1EC),
    surfaceContainer = Color(0xFFF6E9E3),
    surfaceContainerHigh = Color(0xFFF0E2DB),
    surfaceContainerHighest = Color(0xFFE8D9D2)
)

private val CoralDark = darkColorScheme(
    primary = Color(0xFFFFB49D), onPrimary = Color(0xFF5B1B04),
    primaryContainer = Color(0xFF7D2E10), onPrimaryContainer = Color(0xFFFFDBD0),
    secondaryContainer = Color(0xFF573E34), onSecondaryContainer = Color(0xFFFFDBD0),
    tertiaryContainer = Color(0xFF4F461B), onTertiaryContainer = Color(0xFFF0E4A9),
    background = Color(0xFF181210), onBackground = Color(0xFFEDE0DB),
    surface = Color(0xFF181210), onSurface = Color(0xFFEDE0DB),
    surfaceContainerLowest = Color(0xFF120C0B),
    surfaceContainerLow = Color(0xFF211A17),
    surfaceContainer = Color(0xFF261E1B),
    surfaceContainerHigh = Color(0xFF312824),
    surfaceContainerHighest = Color(0xFF3C322D)
)

private val IndigoLight = lightColorScheme(
    primary = Color(0xFF3E52BA), onPrimary = Color.White,
    primaryContainer = Color(0xFFDDE1FF), onPrimaryContainer = Color(0xFF00115A),
    secondaryContainer = Color(0xFFDFE1F9), onSecondaryContainer = Color(0xFF161B2E),
    tertiaryContainer = Color(0xFFFFD7F1), onTertiaryContainer = Color(0xFF2D1027),
    background = Color(0xFFF7F7FF), onBackground = Color(0xFF181B25),
    surface = Color(0xFFF7F7FF), onSurface = Color(0xFF181B25),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF0F1FC),
    surfaceContainer = Color(0xFFEAEBF8),
    surfaceContainerHigh = Color(0xFFE3E4F3),
    surfaceContainerHighest = Color(0xFFDBDCEE)
)

private val IndigoDark = darkColorScheme(
    primary = Color(0xFFB8C4FF), onPrimary = Color(0xFF1B2B78),
    primaryContainer = Color(0xFF324295), onPrimaryContainer = Color(0xFFDDE1FF),
    secondaryContainer = Color(0xFF3E4259), onSecondaryContainer = Color(0xFFDFE1F9),
    tertiaryContainer = Color(0xFF5C3A53), onTertiaryContainer = Color(0xFFFFD7F0),
    background = Color(0xFF11131C), onBackground = Color(0xFFE3E2EE),
    surface = Color(0xFF11131C), onSurface = Color(0xFFE3E2EE),
    surfaceContainerLowest = Color(0xFF0C0E16),
    surfaceContainerLow = Color(0xFF191B26),
    surfaceContainer = Color(0xFF1E212E),
    surfaceContainerHigh = Color(0xFF282B3A),
    surfaceContainerHighest = Color(0xFF333647)
)

@Composable
fun MiRemoteM3ETheme(
    themeMode: Int,
    palette: Int,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val dark = themeMode == 2 || (themeMode == 0 && systemDark)
    val ctx = LocalContext.current

    val cs = when {
        palette == PAL_DYNAMIC && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (dark) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        }
        palette == PAL_TEAL -> if (dark) TealDark else TealLight
        palette == PAL_CORAL -> if (dark) CoralDark else CoralLight
        palette == PAL_INDIGO -> if (dark) IndigoDark else IndigoLight
        else -> if (dark) MiBlueDark else MiBlueLight
    }

    val extras = RemoteExtras(
        powerRed = if (dark) Color(0xFFFF6B6B) else Color(0xFFD93025),
        irGreen = if (dark) Color(0xFF81C995) else Color(0xFF1E8E3E),
        isDark = dark
    )

    CompositionLocalProvider(LocalRemoteExtras provides extras) {
        MaterialTheme(colorScheme = cs, content = content)
    }
}
