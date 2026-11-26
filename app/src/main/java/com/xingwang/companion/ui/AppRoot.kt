package com.xingwang.companion.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import com.xingwang.companion.core.AppearanceMode
import com.xingwang.companion.core.AppPrefs
import com.xingwang.companion.core.AppUiState
import com.xingwang.companion.core.LocalSkinPalette
import com.xingwang.companion.core.SkinHost
import com.xingwang.companion.core.TabBar
import com.xingwang.companion.core.resolveSkinKind

@Composable
fun AppRoot(prefs: AppPrefs) {
    val ui = remember { AppUiState(prefs) }
    val systemDark = isSystemInDarkTheme()
    val isDark = when (ui.appearance) {
        AppearanceMode.SYSTEM -> systemDark
        AppearanceMode.LIGHT -> false
        AppearanceMode.DARK -> true
    }
    val kind = resolveSkinKind(ui.skinMode)
    var tab by remember { mutableStateOf(0) }

    val activity = findActivity(LocalContext.current)
    SideEffect {
        activity?.window?.let { window ->
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            controller.isAppearanceLightStatusBars = !isDark
            controller.isAppearanceLightNavigationBars = !isDark
        }
    }

    SkinHost(kind = kind, isDark = isDark) {
        val palette = LocalSkinPalette.current
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background)
                .safeDrawingPadding(),
        ) {
            Box(modifier = Modifier.weight(1f)) {
                when (tab) {
                    0 -> GuideScreen(ui)
                    1 -> LobbyScreen(ui, onOpenSettings = { tab = 3 })
                    2 -> MineScreen(ui, onOpenSettings = { tab = 3 })
                    else -> SettingsScreen(ui)
                }
            }
            TabBar(
                tabs = listOf(
                    "▤" to "图鉴",
                    "◎" to "大厅",
                    "★" to "我的",
                    "⚙" to "设置",
                ),
                selected = tab,
                onSelect = { tab = it },
            )
        }
    }
}

private fun findActivity(context: Context): Activity? {
    var ctx = context
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}
