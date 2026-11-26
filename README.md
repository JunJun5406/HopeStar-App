# 星望伴侣（Xingwang Companion）

星望整合包的手机端伴侣 App：图鉴、联机大厅、RunCard 战绩同步，两套皮肤。

- 技术栈：Kotlin + Jetpack Compose（Compose 1.12 系），AGP 8.13.2 / Kotlin 2.4.20 / compileSdk 36 / minSdk 26
- 组件库：默认 COUI（`io.github.suqi8.coui.kmp:coui-ui-android:2.1.0`），小米设备自动切 Miuix（`top.yukonga.miuix.kmp:miuix-ui-android:0.9.4`）
- 出包：GitHub Actions（`.github/workflows/build-apk.yml`），本机不需要装 JDK / Android SDK

## 目录

```
xingwang-app/
├─ app/src/main/java/com/xingwang/companion/
│  ├─ MainActivity.kt              入口，edge-to-edge
│  ├─ core/                        偏好、皮肤、状态、自绘控件
│  │  ├─ AppPrefs.kt               三个地址 + 皮肤/深浅色
│  │  ├─ AppUiState.kt             可观察设置状态
│  │  ├─ Skin.kt                   COUI / Miuix 两套色板
│  │  ├─ SkinHost.kt               COUITheme / MiuixTheme 主题宿主
│  │  └─ Widgets.kt                Card / Button / Chip / TopBar / TabBar
│  ├─ data/
│  │  ├─ RunCardRepository.kt      拉列表 + 下载 PNG + 本地缓存
│  │  └─ LanScanner.kt             /24 网段扫 8787 端口
│  └─ ui/
│     ├─ AppRoot.kt                四个 Tab 的壳
│     ├─ WebPane.kt                共用 WebView
│     ├─ GuideScreen.kt            图鉴（腾讯文档）
│     ├─ LobbyScreen.kt            联机大厅
│     ├─ MineScreen.kt             我的（RunCard 战绩）
│     └─ SettingsScreen.kt         皮肤 / 深浅色 / 地址 / 扫描
├─ app/src/main/res/               主题、图标、字符串
└─ .github/workflows/build-apk.yml
```

## 五个需求怎么落地的

1. **图鉴**：`GuideScreen` 内嵌 WebView 打开腾讯文档智能表格《星望整合包百科》（默认 `docs.qq.com/smartsheet/DQ0tBZUNVRnhtZFNy?tab=t00i2h&viewId=vxmpgs`），地址可在设置里改，支持刷新与"用浏览器打开"。数据始终以腾讯文档为准，App 不缓存表格内容。
2. **联机大厅**：`LobbyScreen` 内嵌打开 `http://8.155.137.197:8787/`（你的国内云主机，`/health` 已验通），打开即看到实时房间列表；地址在设置里可改，清空则该页退回引导卡片。页面里复制大厅码后按提示贴到 Steam 启动项 `+connect_lobby <码>`。
3. **战绩同步到「我的」**：`MineScreen` 从电脑端 RunCard 插件的局域网接口拉取 PNG 列表，下载到 App 私有目录，离线可翻、点开看大图；顶部有"同步"按钮，支持"设置地址"跳转。
4. **RunCard 结束游戏自动出图**：插件新增 `AutoExportOnRunEnd`（默认开）。结算界面一出现就静默生成 PNG（不弹预览、不写剪贴板），文件名 `RunCard_角色_时间戳.png`，落在 `图片/RunCard`（`OutputFolder` 可改）。
5. **两套皮肤 + 深浅色**：见下节。

## 皮肤体系

- `SkinMode`：`AUTO`（默认）/ `COUI` / `MIUIX`。
- `AUTO` 用 `Build.BRAND`、`Build.MANUFACTURER` 判断，命中 `xiaomi / redmi / poco` 就用 Miuix，否则 COUI。
- `AppearanceMode`：`SYSTEM`（默认，跟随系统深浅色）/ `LIGHT` / `DARK`。
- `SkinHost` 把整棵 UI 包进真正的 `COUITheme(controller = ThemeController(...))` 或 `MiuixTheme(...)`，同时下发该皮肤的色板（背景、卡片、圆角、控件高度、主色）。
- COUI 色板取 ColorOS 17 的浅灰底 `#F0F1F2` + 白卡片 + `#0080FF`，卡片 26dp 圆角；Miuix 取 HyperOS 3 的冷灰底 `#F5F5F7` + 20dp 圆角 + `#3482FF`。
- 页面控件（卡片、按钮、Chip、顶栏、Tab）是自绘的，因为图鉴/大厅是 WebView、战绩是图片流，组件库本身不覆盖这两类内容；换库里的 `Card`/`Button` 只需改 `Widgets.kt` 一处。设置里保留了皮肤切换入口，随时可强制指定。

## 构建

**GitHub Actions（推荐）**

1. 把 `xingwang-app` 推到 GitHub 仓库（公开私有都行）。
2. Actions 跑 `Build APK`，下载 artifact `xingwang-companion-debug` 里的 `app-debug.apk`。
3. 直接装机：`adb install -r app-debug.apk`，或传到手机上点安装（需允许"安装未知来源"）。

CI 里用的是 Gradle 8.14.3 + Temurin JDK 17 + Android platform 36，首次跑会下载依赖，约 5~10 分钟。

**本地（可选，需要 JDK 17 + Android SDK 36）**

```bash
gradle assembleDebug
# 产物：app/build/outputs/apk/debug/app-debug.apk
```

工程没有带 gradle-wrapper.jar，用系统 `gradle` 或 Android Studio 直接打开即可（Studio 会用自己的 Gradle 发行版）。

## 电脑端：RunCard 局域网图库

插件已改好并部署：

- 源码：`modfix/rc/rebuild/`（`Plugin.cs` 加了自动导出，`RunCardServer.cs` 是局域网服务）
- 部署：`...\profiles\unlock\BepInEx\plugins\SoxZCorp-RunCard\RunCard.dll`（旧版备份 `RunCard.dll.bak-20261126-autolan`）

配置项（`BepInEx/config/soxzcorp.runcard.cfg`，首次启动自动生成）：

```ini
[General]
## 结算界面出现就自动出图
AutoExportOnRunEnd = true
## 局域网图库服务
LanServer = true
LanServerPort = 8787
## 图片输出目录，留空 = 我的图片/RunCard
OutputFolder =
```

接口（手机 App 用的就是这三个）：

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/health` | `{"ok":true}`，探活用 |
| GET | `/api/runcards` | 列表：`{"ok":true,"count":n,"items":[{"name","title","size","time","url"}]}`，按修改时间倒序 |
| GET | `/runcards/<文件名>` | PNG 原图 |

服务是裸 `TcpListener` 手写的 HTTP/1.1，不依赖 HttpListener，**不需要管理员权限、不需要 urlacl**。

手机端：设置 → 电脑图库地址填 `http://电脑内网IP:8787`，或点"扫描局域网"自动找。Windows 第一次启动游戏会弹防火墙提示，选"允许访问"（专用网络）；UDP 不用管，TCP 8787 放行即可。

## 常见问题

- **图鉴页空白/要求登录**：腾讯文档在非微信/QQ 环境可能要求登录，点右上角"浏览器"用系统浏览器打开并登录一次，回来再刷新。
- **大厅页打不开**：确认服务器地址不带 `/api`、手机连的是同一网络（外网访问用公网 IP + 安全组放行 8787）。
- **同步失败**：先在手机浏览器打开 `http://电脑IP:8787/health`，能出 `{"ok":true}` 说明通；不通就是防火墙/不同网段/端口被占。
- **没有新图**：只在"结算界面出现"时才会自动出图；中途退到主菜单的那局不会生成。确认 `AutoExportOnRunEnd = true`，并看 `BepInEx/LogOutput.log` 里的 `Auto-saved ...`。
- **端口冲突**：改 `LanServerPort`，App 里地址端口一起改，扫描会按你填的端口扫。

## 已知约束

- 未做 iOS / 平板适配，纯手机竖屏布局；横屏能跑但没专门排版。
- 图鉴不做离线缓存（需求是"数据来源为腾讯文档在线查看"）。
- 战绩图只做只读展示，不做分享/删除。
- COUI / Miuix 都是实验期库，API 可能变；升级版本时看 `SkinHost.kt` 与 `build.gradle.kts` 里两处坐标。
