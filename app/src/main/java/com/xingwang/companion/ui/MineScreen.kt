package com.xingwang.companion.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.xingwang.companion.core.AppUiState
import com.xingwang.companion.core.LocalSkinPalette
import com.xingwang.companion.core.SkinButton
import com.xingwang.companion.core.SkinCard
import com.xingwang.companion.core.SkinText
import com.xingwang.companion.core.TopBar
import com.xingwang.companion.data.RunCardRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MineScreen(ui: AppUiState, onOpenSettings: () -> Unit) {
    val palette = LocalSkinPalette.current
    val context = LocalContext.current
    val repo = remember { RunCardRepository(context) }
    val scope = rememberCoroutineScope()
    val formatter = remember { SimpleDateFormat("MM-dd HH:mm", Locale.CHINA) }

    var entries by remember { mutableStateOf(repo.localEntries()) }
    var syncing by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var preview by remember { mutableStateOf<RunCardRepository.CardEntry?>(null) }

    fun sync() {
        if (syncing) return
        syncing = true
        message = null
        scope.launch {
            val result = repo.sync(ui.pcServer)
            result.onSuccess {
                entries = it
                message = if (it.isEmpty()) "电脑上还没有战绩图（打完一局会自动生成）" else "已同步 ${it.size} 张战绩"
            }.onFailure {
                entries = repo.localEntries()
                message = "同步失败：${it.message}"
            }
            syncing = false
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(palette.background)) {
        TopBar(title = "我的", subtitle = "RunCard 战绩 · ${entries.size} 张") {
            SkinText(
                text = if (syncing) "同步中…" else "同步",
                color = if (syncing) palette.textTertiary else palette.primary,
                size = 13,
                modifier = Modifier
                    .clickable(enabled = !syncing) { sync() }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = palette.pagePadding,
                end = palette.pagePadding,
                top = 8.dp,
                bottom = 20.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                SkinCard {
                    SkinText(text = "电脑端图库", size = 13, color = palette.textSecondary)
                    Spacer(Modifier.height(4.dp))
                    SkinText(
                        text = ui.pcServer.ifBlank { "未设置：到设置里填电脑地址，或直接扫描局域网" },
                        size = 15,
                        weight = FontWeight.Medium,
                        maxLines = 2,
                    )
                    if (message != null) {
                        Spacer(Modifier.height(6.dp))
                        SkinText(text = message!!, size = 12, color = palette.textSecondary)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SkinButton(
                            text = "同步战绩",
                            onClick = { sync() },
                            enabled = !syncing,
                            modifier = Modifier.weight(1f),
                        )
                        SkinButton(
                            text = "设置地址",
                            onClick = onOpenSettings,
                            filled = false,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            if (entries.isEmpty()) {
                item {
                    SkinCard(padding = PaddingValues(20.dp)) {
                        SkinText(text = "还没有战绩图", size = 16, weight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        SkinText(
                            text = "在游戏里结束一局后，RunCard 会自动生成 PNG 并放到电脑的图库里，点上面的「同步战绩」拉过来。",
                            size = 13,
                            color = palette.textSecondary,
                        )
                    }
                }
            } else {
                items(entries, key = { it.name }) { entry ->
                    SkinCard(padding = PaddingValues(0.dp), onClick = { preview = entry }) {
                        val bitmap = remember(entry.name, entry.time) {
                            runCatching { BitmapFactory.decodeFile(entry.file.absolutePath) }.getOrNull()
                        }
                        if (bitmap != null) {
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = entry.title,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(palette.cardRadius))
                                    .height(150.dp),
                                contentScale = ContentScale.Crop,
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(150.dp)
                                    .background(palette.surfaceAlt),
                                contentAlignment = Alignment.Center,
                            ) {
                                SkinText(text = "图片损坏", size = 13, color = palette.textTertiary)
                            }
                        }
                        Column(modifier = Modifier.padding(12.dp)) {
                            SkinText(text = entry.title, size = 13, weight = FontWeight.Medium, maxLines = 1)
                            Spacer(Modifier.height(2.dp))
                            SkinText(
                                text = formatter.format(Date(entry.time)),
                                size = 11,
                                color = palette.textTertiary,
                            )
                        }
                    }
                }
            }
        }
    }

    val card = preview
    if (card != null) {
        val bitmap = remember(card.name, card.time) {
            runCatching { BitmapFactory.decodeFile(card.file.absolutePath) }.getOrNull()
        }
        Dialog(onDismissRequest = { preview = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(palette.cardRadius))
                    .background(palette.surface)
                    .padding(12.dp),
            ) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = card.title,
                        modifier = Modifier.fillMaxWidth(),
                        contentScale = ContentScale.Fit,
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    SkinButton(
                        text = "关闭",
                        onClick = { preview = null },
                        filled = false,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}
