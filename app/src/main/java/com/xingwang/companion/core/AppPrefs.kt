package com.xingwang.companion.core

import android.content.Context
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty

/**
 * 轻量偏好存储：皮肤、外观、三个地址。
 */
class AppPrefs(context: Context) {

    private val sp = context.applicationContext.getSharedPreferences("xingwang_companion", Context.MODE_PRIVATE)

    var skinMode: String by stringPref(KEY_SKIN, SkinMode.AUTO.name)
    var appearance: String by stringPref(KEY_APPEARANCE, AppearanceMode.SYSTEM.name)
    var guideUrl: String by stringPref(KEY_GUIDE, DEFAULT_GUIDE_URL)
    var lobbyUrl: String by stringPref(KEY_LOBBY, DEFAULT_LOBBY_URL)
    var pcServer: String by stringPref(KEY_PC, "")

    private fun stringPref(key: String, def: String): ReadWriteProperty<Any?, String> =
        object : ReadWriteProperty<Any?, String> {
            override fun getValue(thisRef: Any?, property: KProperty<*>): String =
                sp.getString(key, def) ?: def

            override fun setValue(thisRef: Any?, property: KProperty<*>, value: String) {
                sp.edit().putString(key, value).apply()
            }
        }

    fun readSkinMode(): SkinMode = runCatching { SkinMode.valueOf(skinMode) }.getOrDefault(SkinMode.AUTO)
    fun readAppearance(): AppearanceMode =
        runCatching { AppearanceMode.valueOf(appearance) }.getOrDefault(AppearanceMode.SYSTEM)

    companion object {
        /** 《星望整合包百科》智能表格（画册视图） */
        const val DEFAULT_GUIDE_URL =
            "https://docs.qq.com/smartsheet/DQ0tBZUNVRnhtZFNy?tab=t00i2h&viewId=vxmpgs"

        /** 星望联机大厅（自建 Node 服务，国内云主机） */
        const val DEFAULT_LOBBY_URL = "http://8.155.137.197:8787/"

        /** 空地址时给用户的示例 */
        const val LOBBY_HINT = "http://8.155.137.197:8787"

        const val KEY_SKIN = "skin_mode"
        const val KEY_APPEARANCE = "appearance"
        const val KEY_GUIDE = "guide_url"
        const val KEY_LOBBY = "lobby_url"
        const val KEY_PC = "pc_server"
    }
}
