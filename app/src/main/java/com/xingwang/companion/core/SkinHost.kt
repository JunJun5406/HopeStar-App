package com.xingwang.companion.core

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.ColorSchemeMode
import io.github.suqi8.coui.kmp.theme.ThemeController
import top.yukonga.miuix.kmp.theme.ColorSchemeMode as MiuixColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController as MiuixThemeController

/**
 * 皮肤宿主：把内容包进对应的组件库主题里，再把该皮肤的自绘色板下发。
 *
 * 图鉴 / 大厅是 WebView，战绩是图片流，这两类内容组件库本来也不提供，
 * 所以控件走自绘（ColorOS 17 / HyperOS 3 的色板与圆角），
 * 主题层仍然由 COUITheme / MiuixTheme 真实接管，
 * 后续要换用库里的 Card / Button / TopAppBar 只需改 Widgets.kt。
 */
@Composable
fun SkinHost(
    kind: SkinKind,
    isDark: Boolean,
    content: @Composable () -> Unit,
) {
    val palette = paletteFor(kind, isDark)
    when (kind) {
        SkinKind.COUI -> {
            val controller = remember(isDark) {
                ThemeController(if (isDark) ColorSchemeMode.Dark else ColorSchemeMode.Light)
            }
            COUITheme(controller = controller) {
                CompositionLocalProvider(LocalSkinPalette provides palette) {
                    content()
                }
            }
        }

        SkinKind.MIUIX -> {
            val controller = remember(isDark) {
                MiuixThemeController(
                    if (isDark) MiuixColorSchemeMode.Dark else MiuixColorSchemeMode.Light
                )
            }
            MiuixTheme(controller = controller) {
                CompositionLocalProvider(LocalSkinPalette provides palette) {
                    content()
                }
            }
        }
    }
}
