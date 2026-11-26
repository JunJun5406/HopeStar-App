package com.xingwang.companion.ui

import android.app.AlertDialog
import android.content.Context
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.xingwang.companion.core.AppearanceMode
import com.xingwang.companion.core.AppUiState
import com.xingwang.companion.core.LocalSkinPalette
import com.xingwang.companion.core.SectionLabel
import com.xingwang.companion.core.SettingRow
import com.xingwang.companion.core.SkinButton
import com.xingwang.companion.core.SkinCard
import com.xingwang.companion.core.SkinChip
import com.xingwang.companion.core.SkinMode
import com.xingwang.companion.core.SkinText
import com.xingwang.companion.core.TopBar
import com.xingwang.companion.core.DividerLine
import com.xingwang.companion.core.isXiaomiDevice
import com.xingwang.companion.core.resolveSkinKind
import com.xingwang.companion.data.LanScanner
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(ui: AppUiState) {
    val palette = LocalSkinPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var scanState by remember { mutableStateOf("") }
    var scanning by remember { mutableStateOf(false) }

    val activeSkin = resolveSkinKind(ui.skinMode)

    fun scan() {
        if (scanning) return
        scanning = true
        scanState = "正在扫描局域网…"
        val port = portOf(ui.pcServer)
        scope.launch {
            val hosts = LanScanner.scan(context, port)
            scanning = false
            if (hosts.isEmpty()) {
                scanState = "没找到开着 $port 端口的电脑，确认游戏电脑和手机在同一个 Wi-Fi"
            } else {
                scanState = "找到 ${hosts.size} 台"
                AlertDialog.Builder(context)
                    .setTitle("选择你的电脑")
                    .setItems(hosts.map { "$it:$port" }.toTypedArray()) { _, which ->
                        ui.setPcServer("http://${hosts[which]}:$port")
                        scanState = "已切换到 ${hosts[which]}"
                    }
                    .setNegativeButton("取消", null)
                    .show()
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(palette.background)) {
        TopBar(title = "设置", subtitle = "皮肤 · 地址 · 同步")
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = palette.pagePadding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(Modifier.height(4.dp))

            SectionLabel("外观")
            SkinCard {
                SkinText(text = "皮肤", size = 15, weight = FontWeight.Medium)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SkinChip("跟随设备", ui.skinMode == SkinMode.AUTO, onClick = { ui.setSkinMode(SkinMode.AUTO) })
                    SkinChip("COUI", ui.skinMode == SkinMode.COUI, onClick = { ui.setSkinMode(SkinMode.COUI) })
                    SkinChip("Miuix", ui.skinMode == SkinMode.MIUIX, onClick = { ui.setSkinMode(SkinMode.MIUIX) })
                }
                Spacer(Modifier.height(8.dp))
                SkinText(
                    text = "当前生效：${if (activeSkin.name == "MIUIX") "Miuix" else "COUI"}" +
                        "（本机${if (isXiaomiDevice()) "是" else "不是"}小米设备）",
                    size = 12,
                    color = palette.textSecondary,
                )
                Spacer(Modifier.height(14.dp))
                SkinText(text = "深浅色", size = 15, weight = FontWeight.Medium)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SkinChip("跟随系统", ui.appearance == AppearanceMode.SYSTEM, onClick = { ui.setAppearance(AppearanceMode.SYSTEM) })
                    SkinChip("浅色", ui.appearance == AppearanceMode.LIGHT, onClick = { ui.setAppearance(AppearanceMode.LIGHT) })
                    SkinChip("深色", ui.appearance == AppearanceMode.DARK, onClick = { ui.setAppearance(AppearanceMode.DARK) })
                }
                Spacer(Modifier.height(8.dp))
                SkinText(
                    text = "默认跟随系统；选了浅/深色则覆盖系统，重启后仍生效。",
                    size = 12,
                    color = palette.textSecondary,
                )
            }

            SectionLabel("地址")
            SkinCard(padding = androidx.compose.foundation.layout.PaddingValues(0.dp)) {
                SettingRow(
                    title = "图鉴地址",
                    subtitle = "腾讯文档智能表格，改网址即换数据源",
                    value = "腾讯文档",
                    onClick = {
                        showEditDialog(context, "图鉴地址", ui.guideUrl, "https://docs.qq.com/…") {
                            ui.setGuideUrl(it)
                        }
                    },
                )
                DividerLine()
                SettingRow(
                    title = "联机大厅地址",
                    subtitle = "自建大厅服务，末尾不要带 /api",
                    value = ui.lobbyUrl.ifBlank { "未设置" },
                    onClick = {
                        showEditDialog(context, "联机大厅地址", ui.lobbyUrl, "http://你的服务器:8787") {
                            ui.setLobbyUrl(it)
                        }
                    },
                )
                DividerLine()
                SettingRow(
                    title = "电脑图库地址",
                    subtitle = "RunCard 局域网服务，端口一般是 8787",
                    value = ui.pcServer.ifBlank { "未设置" },
                    onClick = {
                        showEditDialog(context, "电脑图库地址", ui.pcServer, "http://192.168.1.10:8787") {
                            ui.setPcServer(it)
                        }
                    },
                )
            }

            SectionLabel("战绩同步")
            SkinCard {
                SkinText(
                    text = "游戏电脑和手机连同一个 Wi-Fi，点下面扫描就能找到开着 RunCard 服务的电脑。",
                    size = 13,
                    color = palette.textSecondary,
                )
                if (scanState.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    SkinText(text = scanState, size = 12, color = palette.textPrimary)
                }
                Spacer(Modifier.height(12.dp))
                SkinButton(
                    text = if (scanning) "扫描中…" else "扫描局域网",
                    onClick = { scan() },
                    enabled = !scanning,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            SectionLabel("关于")
            SkinCard(padding = androidx.compose.foundation.layout.PaddingValues(0.dp)) {
                SettingRow(title = "版本", value = "1.0.0")
                DividerLine()
                SettingRow(title = "组件库", value = "COUI 2.1.0 / Miuix 0.9.4")
                DividerLine()
                SettingRow(title = "数据来源", value = "腾讯文档 · RunCard")
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

private fun portOf(server: String): Int {
    val afterColon = server.substringAfterLast(':', "")
    return afterColon.takeWhile { it.isDigit() }.toIntOrNull() ?: 8787
}

private fun showEditDialog(
    context: Context,
    title: String,
    initial: String,
    hintText: String,
    onSave: (String) -> Unit,
) {
    val input = EditText(context).apply {
        setText(initial)
        hint = hintText
        setSingleLine(false)
        setSelection(text.length)
    }
    val container = FrameLayout(context).apply {
        setPadding(56, 20, 56, 0)
        addView(
            input,
            ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
        )
    }
    AlertDialog.Builder(context)
        .setTitle(title)
        .setView(container)
        .setPositiveButton("保存") { _, _ -> onSave(input.text.toString().trim()) }
        .setNegativeButton("取消", null)
        .show()
}
