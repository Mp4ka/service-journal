package com.example.servicejournal.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.example.servicejournal.domain.model.TicketStatus

private val LightColors = lightColorScheme(
    primary = Blue600,
    onPrimary = Color.White,
    primaryContainer = Blue100,
    onPrimaryContainer = Blue700,
    secondary = Teal600,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFC8F5EF),
    onSecondaryContainer = Color(0xFF00382F),
    tertiary = Amber600,
    onTertiary = Color(0xFF3A2600),
    error = Red600,
    onError = Color.White,
    background = SurfaceLight,
    onBackground = Color(0xFF1A1C1E),
    surface = SurfaceLight,
    onSurface = Color(0xFF1A1C1E),
    surfaceVariant = Grey100,
    onSurfaceVariant = Grey600,
    outline = Color(0xFF8E9196),
)

private val DarkColors = darkColorScheme(
    primary = Blue200,
    onPrimary = Color(0xFF002F63),
    primaryContainer = Color(0xFF00458F),
    onPrimaryContainer = Blue100,
    secondary = Teal200,
    onSecondary = Color(0xFF00382F),
    secondaryContainer = Color(0xFF005046),
    onSecondaryContainer = Color(0xFFC8F5EF),
    tertiary = Color(0xFFFFD180),
    onTertiary = Color(0xFF3A2600),
    error = Red200,
    onError = Color(0xFF5F1414),
    background = SurfaceDark,
    onBackground = Color(0xFFE3E2E6),
    surface = SurfaceDark,
    onSurface = Color(0xFFE3E2E6),
    surfaceVariant = Grey800,
    onSurfaceVariant = Color(0xFFBFC4CA),
    outline = Color(0xFF8E9196),
)

@Composable
fun ServiceJournalTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content,
    )
}

/** Цвета плашки статуса; подбираются под текущую светлую или тёмную тему. */
@Immutable
data class StatusPalette(val container: Color, val content: Color)

@Composable
fun statusPalette(status: TicketStatus): StatusPalette {
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    return when (status) {
        TicketStatus.DRAFT -> if (dark) {
            StatusPalette(Color(0xFF3A4046), Color(0xFFD5DBE1))
        } else {
            StatusPalette(Color(0xFFE3E6EA), Color(0xFF454A50))
        }

        TicketStatus.NEW -> if (dark) {
            StatusPalette(Color(0xFF123A66), Blue200)
        } else {
            StatusPalette(Blue100, Blue700)
        }

        TicketStatus.IN_PROGRESS -> if (dark) {
            StatusPalette(Color(0xFF4A3500), Color(0xFFFFD180))
        } else {
            StatusPalette(Color(0xFFFFEFC2), Amber900)
        }

        TicketStatus.DONE -> if (dark) {
            StatusPalette(Color(0xFF17401A), Green200)
        } else {
            StatusPalette(Color(0xFFD7F2D8), Green700)
        }
    }
}

/** Цвет плашки высокого приоритета. */
@Composable
fun highPriorityColors(): StatusPalette =
    if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) {
        StatusPalette(Color(0xFF4A1717), Red200)
    } else {
        StatusPalette(Color(0xFFFBE2E2), Red600)
    }
