package com.glasswidgets.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val AuroraCyan = Color(0xFF5EEAD4)
val AuroraBlue = Color(0xFF60A5FA)
val AuroraViolet = Color(0xFFA78BFA)
val DeepSpace = Color(0xFF0B1020)
val DeepSurface = Color(0xFF141B30)
val GlassBorder = Color(0x55FFFFFF)

private val GlassColorScheme = darkColorScheme(
    primary = AuroraCyan,
    secondary = AuroraBlue,
    tertiary = AuroraViolet,
    background = DeepSpace,
    surface = DeepSurface,
    onPrimary = Color(0xFF042F2E),
    onBackground = Color(0xFFF8FAFC),
    onSurface = Color(0xFFF8FAFC)
)

@Composable
fun GlassWidgetsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GlassColorScheme,
        content = content
    )
}
