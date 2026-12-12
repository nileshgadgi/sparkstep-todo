package com.nileshgadgi.sparkstep.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.nileshgadgi.sparkstep.data.EnergyLevel
import com.nileshgadgi.sparkstep.data.ThemeMode

val TealPrimary = Color(0xFF0F766E)
val TealLightContainer = Color(0xFFCCFBF1)
val TealDarkPrimary = Color(0xFF5EEAD4)
val TealDarkContainer = Color(0xFF134E4A)

val AmberAccent = Color(0xFFD97706)
val AmberLightContainer = Color(0xFFFEF3C7)

val LowEnergyColor = Color(0xFF0284C7)
val LowEnergyContainer = Color(0xFFE0F2FE)
val SteadyEnergyColor = Color(0xFF0F766E)
val SteadyEnergyContainer = Color(0xFFCCFBF1)
val HighEnergyColor = Color(0xFFD97706)
val HighEnergyContainer = Color(0xFFFEF3C7)

private val LightColorScheme = lightColorScheme(
    primary = TealPrimary,
    onPrimary = Color.White,
    primaryContainer = TealLightContainer,
    onPrimaryContainer = Color(0xFF042F2E),
    secondary = AmberAccent,
    onSecondary = Color.White,
    secondaryContainer = AmberLightContainer,
    onSecondaryContainer = Color(0xFF451A03),
    background = Color(0xFFF6F9F8),
    onBackground = Color(0xFF111827),
    surface = Color.White,
    onSurface = Color(0xFF111827),
    surfaceVariant = Color(0xFFE6EFED),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFCBD5E1)
)

private val DarkColorScheme = darkColorScheme(
    primary = TealDarkPrimary,
    onPrimary = Color(0xFF042F2E),
    primaryContainer = TealDarkContainer,
    onPrimaryContainer = Color(0xFFCCFBF1),
    secondary = Color(0xFFFBBF24),
    onSecondary = Color(0xFF451A03),
    secondaryContainer = Color(0xFF78350F),
    onSecondaryContainer = Color(0xFFFEF3C7),
    background = Color(0xFF0B1312),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF121D1B),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1E2D2A),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF334155)
)

private val SparkTypography = Typography(
    headlineSmall = TextStyle(
        fontSize = 24.sp,
        lineHeight = 30.sp,
        fontWeight = FontWeight.Bold
    ),
    titleLarge = TextStyle(
        fontSize = 20.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.SemiBold
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium
    )
)

@Composable
fun SparkStepTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val useDarkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    MaterialTheme(
        colorScheme = if (useDarkTheme) DarkColorScheme else LightColorScheme,
        typography = SparkTypography,
        content = content
    )
}

@Composable
fun energyColors(energy: EnergyLevel, isDark: Boolean): Pair<Color, Color> {
    return if (isDark) {
        when (energy) {
            EnergyLevel.LOW -> Color(0xFF38BDF8) to Color(0xFF0C4A6E)
            EnergyLevel.STEADY -> Color(0xFF5EEAD4) to Color(0xFF134E4A)
            EnergyLevel.HIGH -> Color(0xFFFBBF24) to Color(0xFF78350F)
        }
    } else {
        when (energy) {
            EnergyLevel.LOW -> LowEnergyColor to LowEnergyContainer
            EnergyLevel.STEADY -> SteadyEnergyColor to SteadyEnergyContainer
            EnergyLevel.HIGH -> HighEnergyColor to HighEnergyContainer
        }
    }
}

