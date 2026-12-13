package com.sitara.assistant.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sitaraDataStore: DataStore<Preferences> by preferencesDataStore(name = "sitara_settings")

data class AppSettings(
    val onboardingDone: Boolean = false,
    val userName: String = "",
    val assistantName: String = "Sitara",
    /** mint | ice | amber | rose */
    val accent: String = "mint",
    /** dark | light | system */
    val themeMode: String = "dark",
    /** orb | pixel | ring */
    val orbStyle: String = "orb",
    val orbSize: Float = 1f,
    val animation: Float = 1f,
    val reduceMotion: Boolean = false,
    val memoryEnabled: Boolean = true,
    val speakReplies: Boolean = false,
    val speechRate: Float = 1f,
    val speechPitch: Float = 1f,
    val allowNetworkIntegrations: Boolean = false,
    val allowBackgroundAgents: Boolean = false,
    val allowRemoteSkills: Boolean = false,
    val agentsPaused: Boolean = false,
    val activeProviderId: String = ""
)

class SettingsStore(private val context: Context) {

    private object Keys {
        val onboarding = booleanPreferencesKey("onboarding_done")
        val userName = stringPreferencesKey("user_name")
        val assistantName = stringPreferencesKey("assistant_name")
        val accent = stringPreferencesKey("accent")
        val themeMode = stringPreferencesKey("theme_mode")
        val orbStyle = stringPreferencesKey("orb_style")
        val orbSize = floatPreferencesKey("orb_size")
        val animation = floatPreferencesKey("animation")
        val reduceMotion = booleanPreferencesKey("reduce_motion")
        val memoryEnabled = booleanPreferencesKey("memory_enabled")
        val speakReplies = booleanPreferencesKey("speak_replies")
        val speechRate = floatPreferencesKey("speech_rate")
        val speechPitch = floatPreferencesKey("speech_pitch")
        val allowNetwork = booleanPreferencesKey("allow_network")
        val allowBackground = booleanPreferencesKey("allow_background")
        val allowRemoteSkills = booleanPreferencesKey("allow_remote_skills")
        val agentsPaused = booleanPreferencesKey("agents_paused")
        val activeProviderId = stringPreferencesKey("active_provider_id")
    }

    val settings: Flow<AppSettings> = context.sitaraDataStore.data.map { p ->
        AppSettings(
            onboardingDone = p[Keys.onboarding] ?: false,
            userName = p[Keys.userName].orEmpty(),
            assistantName = p[Keys.assistantName] ?: "Sitara",
            accent = p[Keys.accent] ?: "mint",
            themeMode = p[Keys.themeMode] ?: "dark",
            orbStyle = p[Keys.orbStyle] ?: "orb",
            orbSize = p[Keys.orbSize] ?: 1f,
            animation = p[Keys.animation] ?: 1f,
            reduceMotion = p[Keys.reduceMotion] ?: false,
            memoryEnabled = p[Keys.memoryEnabled] ?: true,
            speakReplies = p[Keys.speakReplies] ?: false,
            speechRate = p[Keys.speechRate] ?: 1f,
            speechPitch = p[Keys.speechPitch] ?: 1f,
            allowNetworkIntegrations = p[Keys.allowNetwork] ?: false,
            allowBackgroundAgents = p[Keys.allowBackground] ?: false,
            allowRemoteSkills = p[Keys.allowRemoteSkills] ?: false,
            agentsPaused = p[Keys.agentsPaused] ?: false,
            activeProviderId = p[Keys.activeProviderId].orEmpty()
        )
    }

    suspend fun save(s: AppSettings) {
        context.sitaraDataStore.edit { p ->
            p[Keys.onboarding] = s.onboardingDone
            p[Keys.userName] = s.userName
            p[Keys.assistantName] = s.assistantName
            p[Keys.accent] = s.accent
            p[Keys.themeMode] = s.themeMode
            p[Keys.orbStyle] = s.orbStyle
            p[Keys.orbSize] = s.orbSize
            p[Keys.animation] = s.animation
            p[Keys.reduceMotion] = s.reduceMotion
            p[Keys.memoryEnabled] = s.memoryEnabled
            p[Keys.speakReplies] = s.speakReplies
            p[Keys.speechRate] = s.speechRate
            p[Keys.speechPitch] = s.speechPitch
            p[Keys.allowNetwork] = s.allowNetworkIntegrations
            p[Keys.allowBackground] = s.allowBackgroundAgents
            p[Keys.allowRemoteSkills] = s.allowRemoteSkills
            p[Keys.agentsPaused] = s.agentsPaused
            p[Keys.activeProviderId] = s.activeProviderId
        }
    }

    suspend fun reset() {
        context.sitaraDataStore.edit { it.clear() }
    }
}
