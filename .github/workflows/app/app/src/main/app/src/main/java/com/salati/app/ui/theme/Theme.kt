package com.salati.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class AppTheme(val title: String) {
    EMERALD_DARK("الزمردي"),
    MIDNIGHT_BLUE("الأزرق الليلي"),
    DESERT_GOLD("الرملي"),
    CLASSIC_LIGHT("النهاري")
}

private val EmeraldDarkScheme = darkColorScheme(
    primary = Color(0xFF10B981),
    secondary = Color(0xFFD4AF37),
    background = Color(0xFF0B1311),
    surface = Color(0xFF13201C),
    onPrimary = Color.Black,
    onBackground = Color(0xFFECFDF5),
    onSurface = Color(0xFFD1FAE5)
)

private val MidnightBlueScheme = darkColorScheme(
    primary = Color(0xFF38BDF8),
    secondary = Color(0xFFFBBF24),
    background = Color(0xFF090D16),
    surface = Color(0xFF111827),
    onPrimary = Color.Black,
    onBackground = Color(0xFFF8FAFC),
    onSurface = Color(0xFFE2E8F0)
)

private val DesertGoldScheme = darkColorScheme(
    primary = Color(0xFFEAB308),
    secondary = Color(0xFFFB923C),
    background = Color(0xFF18120B),
    surface = Color(0xFF261D12),
    onPrimary = Color.Black,
    onBackground = Color(0xFFFEFCE8),
    onSurface = Color(0xFFFEF08A)
)

private val ClassicLightScheme = lightColorScheme(
    primary = Color(0xFF047857),
    secondary = Color(0xFFB45309),
    background = Color(0xFFF8FAFC),
    surface = Color(0xFFFFFFFF),
    onPrimary = Color.White,
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF1E293B)
)

@Composable
fun SalatiTheme(
    selectedTheme: AppTheme = AppTheme.EMERALD_DARK,
    content: @Composable () -> Unit
) {
    val colorScheme = when (selectedTheme) {
        AppTheme.EMERALD_DARK -> EmeraldDarkScheme
        AppTheme.MIDNIGHT_BLUE -> MidnightBlueScheme
        AppTheme.DESERT_GOLD -> DesertGoldScheme
        AppTheme.CLASSIC_LIGHT -> ClassicLightScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
