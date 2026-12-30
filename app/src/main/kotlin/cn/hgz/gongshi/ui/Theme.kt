package cn.hgz.gongshi.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class AccentSpec(
    val id: String,
    val name: String,
    val lightColor: Color,
    val light2: Color,
    val lightSoft: Color,
    val lightInk: Color,
    val darkColor: Color,
    val dark2: Color,
    val darkSoft: Color,
    val darkInk: Color,
)

val ACCENT_SPECS = listOf(
    AccentSpec(
        "amber", "琥珀",
        Color(0xFFF97316), Color(0xFFFB923C), Color(0xFFFFF1E6), Color(0xFFC2410C),
        Color(0xFFFDBA74), Color(0xFFFB923C), Color(0xFF3A2718), Color(0xFFFDBA74),
    ),
    AccentSpec(
        "rose", "玫瑰",
        Color(0xFFF43F5E), Color(0xFFE11D48), Color(0xFFFFE4E9), Color(0xFFBE123C),
        Color(0xFFFDA4AF), Color(0xFFFB7185), Color(0xFF3B1B23), Color(0xFFFDA4AF),
    ),
    AccentSpec(
        "teal", "青绿",
        Color(0xFF14B8A6), Color(0xFF0D9488), Color(0xFFD7F5F1), Color(0xFF0F766E),
        Color(0xFF5EEAD4), Color(0xFF2DD4BF), Color(0xFF0F2E2B), Color(0xFF5EEAD4),
    ),
    AccentSpec(
        "indigo", "靛蓝",
        Color(0xFF6366F1), Color(0xFF4F46E5), Color(0xFFE6E7FE), Color(0xFF4338CA),
        Color(0xFFA5B4FC), Color(0xFF818CF8), Color(0xFF1E1B3A), Color(0xFFA5B4FC),
    ),
    AccentSpec(
        "graphite", "石墨",
        Color(0xFF57534E), Color(0xFF44403C), Color(0xFFEFEDEA), Color(0xFF292524),
        Color(0xFFD6D3D1), Color(0xFFA8A29E), Color(0xFF2A2725), Color(0xFFD6D3D1),
    ),
)

fun accentSpec(id: String?): AccentSpec =
    ACCENT_SPECS.firstOrNull { it.id == id } ?: ACCENT_SPECS.first()

data class GsColors(
    val isDark: Boolean,
    val bg: Color,
    val bg2: Color,
    val surface: Color,
    val surface2: Color,
    val line: Color,
    val fg: Color,
    val fgDim: Color,
    val fgFaint: Color,
    val accent: Color,
    val accent2: Color,
    val accentSoft: Color,
    val accentInk: Color,
    val accentBtn: Color,
    val onPrimary: Color,
    val arc1: Color,
    val arc2: Color,
    val ok: Color,
    val warn: Color,
    val track: Color,
    val bar0: Color,
    val cardBorder: Color,
    val sheen: Color,
    val inputFill: Color,
)

fun buildGsColors(dark: Boolean, accentId: String?): GsColors {
    val a = accentSpec(accentId)
    return if (dark) {
        GsColors(
            isDark = true,
            bg = Color(0xFF16120F),
            bg2 = Color(0xFF1B1613),
            surface = Color(0xFF221B16),
            surface2 = Color(0xFF2A211B),
            line = Color(0xFF332921),
            fg = Color(0xFFF5EFE9),
            fgDim = Color(0xFFA8A29E),
            fgFaint = Color(0xFF78716C),
            accent = a.darkColor,
            accent2 = a.dark2,
            accentSoft = a.darkSoft,
            accentInk = a.darkInk,
            accentBtn = a.darkColor,
            onPrimary = Color(0xFF1A1613),
            arc1 = a.darkColor,
            arc2 = a.dark2,
            ok = Color(0xFF10B981),
            warn = Color(0xFFF87171),
            track = Color(0x21FFFFFF),
            bar0 = Color(0xFF3A302A),
            cardBorder = Color(0x33FFFFFF),
            sheen = Color(0x33FDBA74),
            inputFill = Color(0xFF2A211B),
        )
    } else {
        GsColors(
            isDark = false,
            bg = Color(0xFFFBF7F2),
            bg2 = Color(0xFFF5EFE7),
            surface = Color(0xFFFFFFFF),
            surface2 = Color(0xFFF8F4EF),
            line = Color(0xFFEDE4DA),
            fg = Color(0xFF1C1917),
            fgDim = Color(0xFF6E6862),
            fgFaint = Color(0xFF8A837C),
            accent = a.lightColor,
            accent2 = a.light2,
            accentSoft = a.lightSoft,
            accentInk = a.lightInk,
            accentBtn = a.light2,
            onPrimary = Color.White,
            arc1 = a.lightColor,
            arc2 = a.light2,
            ok = Color(0xFF10B981),
            warn = Color(0xFFEF4444),
            track = Color(0x2B1C1917),
            bar0 = Color(0xFFDCD1C3),
            cardBorder = Color(0x1278716C),
            sheen = Color(0x8CFFFFFF),
            inputFill = Color(0xFFF8F4EF),
        )
    }
}

enum class AnimMode { Full, Simple }

/** Master high-frame-rate switch: all animations are allowed to run at display refresh rate (120Hz on supported devices). */
val LocalHighFps = staticCompositionLocalOf { true }

val LocalAnimMode = staticCompositionLocalOf { AnimMode.Full }

val LocalGsColors = staticCompositionLocalOf { buildGsColors(false, "amber") }

val gsColors: GsColors
    @Composable get() = LocalGsColors.current

@Composable
fun GsThemeProvider(dark: Boolean, accent: String, content: @Composable () -> Unit) {
    val colors = remember(dark, accent) { buildGsColors(dark, accent) }
    CompositionLocalProvider(LocalGsColors provides colors, content = content)
}
