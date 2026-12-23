package ru.igrolov.app

import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

internal object Pulse {
    val canvas = Color(0xFF101016)
    val panel = Color(0xFF1D1D27)
    val raised = Color(0xFF292937)
    val ink = Color(0xFFF7F6FD)
    val muted = Color(0xFFB7B6C7)
    val line = Color(0xFF404051)
    val violet = Color(0xFFC19AFF)
    val selected = Color(0xFF503879)
    val lime = Color(0xFFC0FA63)
    val danger = Color(0xFFFF979F)
    val scheme = darkColorScheme(
        primary = violet, onPrimary = canvas, primaryContainer = selected, onPrimaryContainer = ink,
        secondary = lime, onSecondary = canvas, secondaryContainer = Color(0xFF293C27),
        onSecondaryContainer = lime, tertiary = Color(0xFF9BCBFF), onTertiary = canvas,
        tertiaryContainer = raised, onTertiaryContainer = ink,
        background = canvas, onBackground = ink, surface = panel, onSurface = ink,
        surfaceVariant = raised, onSurfaceVariant = muted, outline = Color(0xFF79788D),
        outlineVariant = line, error = danger, onError = canvas
    )
}
