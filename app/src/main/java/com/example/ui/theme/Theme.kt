package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class OpsSemanticColors(
    val amberAccent: Color,
    val amberContainer: Color,
    val onAmberContainer: Color,
    val revenue: Color,
    val revenueContainer: Color,
    val onRevenueContainer: Color,
    val journeys: Color,
    val journeysContainer: Color,
    val fault: Color,
    val faultContainer: Color,
    val onFaultContainer: Color,
    val warning: Color,
    val warningContainer: Color
)

private val LightOpsColors = OpsSemanticColors(
    amberAccent = LineAmber,
    amberContainer = LineAmberContainer,
    onAmberContainer = LineAmberOnContainer,
    revenue = RevenueEmerald,
    revenueContainer = RevenueEmeraldContainer,
    onRevenueContainer = RevenueEmeraldOnContainer,
    journeys = JourneySteel,
    journeysContainer = JourneySteelContainer,
    fault = FaultCrimson,
    faultContainer = FaultCrimsonContainer,
    onFaultContainer = FaultCrimsonOnContainer,
    warning = SeverityMediumAmber,
    warningContainer = SeverityMediumContainer
)

private val DarkOpsColors = OpsSemanticColors(
    amberAccent = LineAmberBright,
    amberContainer = Color(0xFF423100),
    onAmberContainer = Color(0xFFFFDF8E),
    revenue = RevenueEmeraldLight,
    revenueContainer = Color(0xFF0E3A2B),
    onRevenueContainer = Color(0xFFBDF2DC),
    journeys = JourneySteelLight,
    journeysContainer = Color(0xFF103247),
    fault = FaultCrimsonLight,
    faultContainer = Color(0xFF4A181A),
    onFaultContainer = Color(0xFFFFDAD6),
    warning = Color(0xFFFFB74D),
    warningContainer = Color(0xFF432C08)
)

val LocalOpsColors = staticCompositionLocalOf { LightOpsColors }

private val LightColorScheme = lightColorScheme(
    primary = OpsNavy,
    onPrimary = Color.White,
    primaryContainer = OpsNavyContainer,
    onPrimaryContainer = OpsNavy,
    secondary = LineAmber,
    onSecondary = Color.White,
    secondaryContainer = LineAmberContainer,
    onSecondaryContainer = LineAmberOnContainer,
    tertiary = JourneySteel,
    onTertiary = Color.White,
    tertiaryContainer = JourneySteelContainer,
    onTertiaryContainer = Color(0xFF001E30),
    error = FaultCrimson,
    onError = Color.White,
    errorContainer = FaultCrimsonContainer,
    onErrorContainer = FaultCrimsonOnContainer,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant
)

private val DarkColorScheme = darkColorScheme(
    primary = OpsNavyLight,
    onPrimary = Color(0xFF00243C),
    primaryContainer = Color(0xFF1A3C58),
    onPrimaryContainer = Color(0xFFD6E5F3),
    secondary = LineAmberBright,
    onSecondary = Color(0xFF3A2700),
    secondaryContainer = Color(0xFF533C00),
    onSecondaryContainer = Color(0xFFFFE08D),
    tertiary = JourneySteelLight,
    onTertiary = Color(0xFF002E47),
    tertiaryContainer = Color(0xFF124461),
    onTertiaryContainer = Color(0xFFCDEAFF),
    error = FaultCrimsonLight,
    onError = Color(0xFF5C0006),
    errorContainer = Color(0xFF4A181A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant
)

val OpsShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun PyOperationsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val opsColors = if (darkTheme) DarkOpsColors else LightOpsColors

    CompositionLocalProvider(LocalOpsColors provides opsColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = OpsShapes,
            content = content
        )
    }
}
