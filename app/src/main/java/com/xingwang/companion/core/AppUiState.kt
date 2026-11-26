package com.xingwang.companion.core

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** 可观察的设置状态，改完立刻写回 SharedPreferences。 */
class AppUiState(private val prefs: AppPrefs) {

    var skinMode by mutableStateOf(prefs.readSkinMode())
        private set
    var appearance by mutableStateOf(prefs.readAppearance())
        private set
    var guideUrl by mutableStateOf(prefs.guideUrl)
        private set
    var lobbyUrl by mutableStateOf(prefs.lobbyUrl)
        private set
    var pcServer by mutableStateOf(prefs.pcServer)
        private set

    fun setSkinMode(value: SkinMode) {
        skinMode = value
        prefs.skinMode = value.name
    }

    fun setAppearance(value: AppearanceMode) {
        appearance = value
        prefs.appearance = value.name
    }

    fun setGuideUrl(value: String) {
        guideUrl = value
        prefs.guideUrl = value
    }

    fun setLobbyUrl(value: String) {
        lobbyUrl = value
        prefs.lobbyUrl = value
    }

    fun setPcServer(value: String) {
        pcServer = value
        prefs.pcServer = value
    }
}
