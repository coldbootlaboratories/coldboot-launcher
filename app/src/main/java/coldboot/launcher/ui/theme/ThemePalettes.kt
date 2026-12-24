package coldboot.launcher.ui.theme

import androidx.compose.ui.graphics.Color
import coldboot.launcher.model.PaletteId

data class ThemePalette(
    val primary: Color,
    val primaryDim: Color,
    val secondary: Color,
    val secondaryText: Color,
    val accentLine: Color,
    val ring: Color,
)

object ThemePalettes {
    fun resolve(paletteId: PaletteId): ThemePalette = when (paletteId) {
        PaletteId.AMBER_CYAN -> ThemePalette(
            primary = Color(0xFFF59E0B),
            primaryDim = Color(0x3DF59E0B),
            secondary = Color(0xFF38BDF8),
            secondaryText = Color(0xFF04121C),
            accentLine = Color(0xFF10B981),
            ring = Color.White,
        )
        PaletteId.PHOSPHOR -> ThemePalette(
            primary = Color(0xFF22C55E),
            primaryDim = Color(0x3822C55E),
            secondary = Color(0xFF86EFAC),
            secondaryText = Color(0xFF052E16),
            accentLine = Color(0xFF15803D),
            ring = Color(0xFF4ADE80),
        )
        PaletteId.CRIMSON -> ThemePalette(
            primary = Color(0xFFEF4444),
            primaryDim = Color(0x3DEF4444),
            secondary = Color(0xFFF59E0B),
            secondaryText = Color(0xFF1C0A00),
            accentLine = Color(0xFFB91C1C),
            ring = Color(0xFFF87171),
        )
        PaletteId.MONO -> ThemePalette(
            primary = Color(0xFFE5E7EB),
            primaryDim = Color(0x33E5E7EB),
            secondary = Color(0xFF94A3B8),
            secondaryText = Color(0xFF090D16),
            accentLine = Color(0xFF64748B),
            ring = Color.White,
        )
    }
}
