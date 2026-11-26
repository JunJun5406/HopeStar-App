package com.xingwang.companion.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.xingwang.companion.core.AppPrefs
import com.xingwang.companion.core.AppUiState
import com.xingwang.companion.core.LocalSkinPalette
import com.xingwang.companion.core.SkinButton
import com.xingwang.companion.core.SkinCard
import com.xingwang.companion.core.SkinText
import com.xingwang.companion.core.TopBar

@Composable
fun LobbyScreen(ui: AppUiState, onOpenSettings: () -> Unit) {
    val palette = LocalSkinPalette.current
    val handle = remember { WebHandle() }
    val url = ui.lobbyUrl.trim()

    Column(modifier = Modifier.fillMaxSize().background(palette.background)) {
        TopBar(title = "大厅", subtitle = "星望联机大厅 · 实时房间列表") {
            if (url.isNotBlank()) {
                SkinText(
                    text = "刷新",
                    color = palette.primary,
                    size = 13,
                    modifier = Modifier
                        .clickable { handle.reload() }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                )
            }
        }
        if (url.isBlank()) {
            Column(modifier = Modifier.fillMaxSize().padding(18.dp)) {
                SkinCard {
                    SkinText(text = "还没配置大厅地址", size = 16, weight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    SkinText(
                        text = "星望联机大厅是自建的网页接口，装好服务后把地址填进来就能看当前开放的房间。",
                        size = 13,
                        color = palette.textSecondary,
                    )
                    Spacer(Modifier.height(10.dp))
                    SkinText(
                        text = "示例：${AppPrefs.LOBBY_HINT}",
                        size = 12,
                        color = palette.textTertiary,
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SkinButton(text = "去设置里填地址", onClick = onOpenSettings, modifier = Modifier.weight(1f))
                    }
                }
                Spacer(Modifier.height(12.dp))
                SkinCard(padding = androidx.compose.foundation.layout.PaddingValues(14.dp)) {
                    SkinText(text = "房间卡片上是大厅码", size = 13, weight = androidx.compose.ui.text.font.FontWeight.Medium)
                    Spacer(Modifier.height(4.dp))
                    SkinText(
                        text = "复制的数字填到 Steam 启动选项：+connect_lobby 123456789012345678，启动游戏即进房。",
                        size = 12,
                        color = palette.textSecondary,
                    )
                }
            }
        } else {
            WebPane(url = url, handle = handle, modifier = Modifier.fillMaxSize())
        }
    }
}
