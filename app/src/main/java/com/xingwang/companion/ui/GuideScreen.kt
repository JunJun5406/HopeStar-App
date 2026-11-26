package com.xingwang.companion.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.xingwang.companion.core.AppUiState
import com.xingwang.companion.core.LocalSkinPalette
import com.xingwang.companion.core.SkinText
import com.xingwang.companion.core.TopBar

@Composable
fun GuideScreen(ui: AppUiState) {
    val palette = LocalSkinPalette.current
    val handle = remember { WebHandle() }
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize().background(palette.background)) {
        TopBar(title = "图鉴", subtitle = "星望整合包百科 · 腾讯文档") {
            SkinText(
                text = "刷新",
                color = palette.primary,
                size = 13,
                modifier = Modifier
                    .clickable { handle.reload() }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            )
            SkinText(
                text = "浏览器",
                color = palette.textSecondary,
                size = 13,
                modifier = Modifier
                    .clickable {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(ui.guideUrl))
                            )
                        }
                    }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            )
        }
        WebPane(
            url = ui.guideUrl,
            handle = handle,
            modifier = Modifier.fillMaxSize(),
        )
    }
}
