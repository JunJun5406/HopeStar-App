package com.xingwang.companion.core

import android.os.Build
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** 两套皮肤 */
enum class SkinKind { COUI, MIUIX }

/** 皮肤设置：跟随设备 / 强制 COUI / 强制 Miuix */
enum class SkinMode { AUTO, COUI, MIUIX }

/** 深浅色：跟随系统 / 浅色 / 深色 */
enum class AppearanceMode { SYSTEM, LIGHT, DARK }

/**
 * 皮肤色板。COUI 取 ColorOS 17 的浅灰底 + 白卡片 + 蓝色主色；
 * Miuix 取 HyperOS 3 的冷灰底 + 更方的卡片 + 略深的蓝。
 */
data class SkinPalette(
    val kind: SkinKind,
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceAlt: Color,
    val topBar: Color,
    val tabBar: Color,
    val primary: Color,
    val onPrimary: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val divider: Color,
    val chipBg: Color,
    val cardRadius: Dp,
    val buttonRadius: Dp,
    val controlHeight: Dp,
    val pagePadding: Dp,
)

val LocalSkinPalette = staticCompositionLocalOf { couiPalette(isDark = false) }

fun isXiaomiDevice(): Boolean {
    val brand = Build.BRAND.lowercase()
    val manufacturer = Build.MANUFACTURER.lowercase()
    return listOf("xiaomi", "redmi", "poco").any { brand.contains(it) || manufacturer.contains(it) }
}

/** AUTO：小米设备用 Miuix，其余用 COUI */
fun resolveSkinKind(mode: SkinMode): SkinKind = when (mode) {
    SkinMode.COUI -> SkinKind.COUI
    SkinMode.MIUIX -> SkinKind.MIUIX
    SkinMode.AUTO -> if (isXiaomiDevice()) SkinKind.MIUIX else SkinKind.COUI
}

fun couiPalette(isDark: Boolean): SkinPalette = if (!isDark) {
    SkinPalette(
        kind = SkinKind.COUI,
        isDark = false,
        background = Color(0xFFF0F1F2),
        surface = Color(0xFFFFFFFF),
        surfaceAlt = Color(0xFFF7F8FA),
        topBar = Color(0xFFFAFAFA),
        tabBar = Color(0xFFFAFAFA),
        primary = Color(0xFF0080FF),
        onPrimary = Color(0xFFFFFFFF),
        textPrimary = Color(0xE6000000),
        textSecondary = Color(0x8A000000),
        textTertiary = Color(0x42000000),
        divider = Color(0x1F000000),
        chipBg = Color(0x260080FF),
        cardRadius = 26.dp,
        buttonRadius = 26.dp,
        controlHeight = 48.dp,
        pagePadding = 16.dp,
    )
} else {
    SkinPalette(
        kind = SkinKind.COUI,
        isDark = true,
        background = Color(0xFF000000),
        surface = Color(0xFF1A1A1A),
        surfaceAlt = Color(0xFF242424),
        topBar = Color(0xFF0A0A0A),
        tabBar = Color(0xFF0A0A0A),
        primary = Color(0xFF3A9BFF),
        onPrimary = Color(0xFFFFFFFF),
        textPrimary = Color(0xE6FFFFFF),
        textSecondary = Color(0x99FFFFFF),
        textTertiary = Color(0x5CFFFFFF),
        divider = Color(0x33FFFFFF),
        chipBg = Color(0x3D3A9BFF),
        cardRadius = 26.dp,
        buttonRadius = 26.dp,
        controlHeight = 48.dp,
        pagePadding = 16.dp,
    )
}

fun miuixPalette(isDark: Boolean): SkinPalette = if (!isDark) {
    SkinPalette(
        kind = SkinKind.MIUIX,
        isDark = false,
        background = Color(0xFFF5F5F7),
        surface = Color(0xFFFFFFFF),
        surfaceAlt = Color(0xFFF0F0F3),
        topBar = Color(0xFFF5F5F7),
        tabBar = Color(0xFFF7F7FA),
        primary = Color(0xFF3482FF),
        onPrimary = Color(0xFFFFFFFF),
        textPrimary = Color(0xFF1A1A1A),
        textSecondary = Color(0xFF7A7A7E),
        textTertiary = Color(0xFFB0B0B5),
        divider = Color(0xFFE5E5EA),
        chipBg = Color(0x1F3482FF),
        cardRadius = 20.dp,
        buttonRadius = 20.dp,
        controlHeight = 46.dp,
        pagePadding = 14.dp,
    )
} else {
    SkinPalette(
        kind = SkinKind.MIUIX,
        isDark = true,
        background = Color(0xFF000000),
        surface = Color(0xFF1C1C1E),
        surfaceAlt = Color(0xFF2C2C2E),
        topBar = Color(0xFF0D0D0F),
        tabBar = Color(0xFF0D0D0F),
        primary = Color(0xFF5A9BFF),
        onPrimary = Color(0xFFFFFFFF),
        textPrimary = Color(0xFFF5F5F7),
        textSecondary = Color(0xFF9E9EA4),
        textTertiary = Color(0xFF6A6A70),
        divider = Color(0xFF2E2E33),
        chipBg = Color(0x335A9BFF),
        cardRadius = 20.dp,
        buttonRadius = 20.dp,
        controlHeight = 46.dp,
        pagePadding = 14.dp,
    )
}

fun paletteFor(kind: SkinKind, isDark: Boolean): SkinPalette =
    if (kind == SkinKind.MIUIX) miuixPalette(isDark) else couiPalette(isDark)
