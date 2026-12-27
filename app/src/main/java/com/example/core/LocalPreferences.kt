package com.example.core

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.DEFAULT_SHAMELA_BOOK_IDS
import com.example.data.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "ai_islam_prefs")

class LocalPreferences(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_code")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_PALETTE = stringPreferencesKey("accent_palette")
        val FONT_SCALE = doublePreferencesKey("font_scale")
        val MADHHAB = stringPreferencesKey("madhhab")
        val RESPONSE_STYLE = stringPreferencesKey("response_style")
        val INCLUDE_ARABIC = booleanPreferencesKey("include_arabic_sources")
        val STREAMING = booleanPreferencesKey("streaming_enabled")
        val AUTO_SPEAK = booleanPreferencesKey("auto_speak_replies")
        val SPEECH_RATE = doublePreferencesKey("speech_rate")
        val SHAMELA_BOOKS = stringSetPreferencesKey("selected_shamela_books")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            languageCode = prefs[Keys.LANGUAGE] ?: "en",
            themeMode = prefs[Keys.THEME_MODE] ?: "SYSTEM",
            accentPalette = prefs[Keys.ACCENT_PALETTE] ?: "EMERALD",
            fontScale = prefs[Keys.FONT_SCALE] ?: 1.0,
            madhhab = prefs[Keys.MADHHAB] ?: "GENERAL",
            responseStyle = prefs[Keys.RESPONSE_STYLE] ?: "BALANCED",
            includeArabicSources = prefs[Keys.INCLUDE_ARABIC] ?: true,
            streamingEnabled = prefs[Keys.STREAMING] ?: true,
            autoSpeakReplies = prefs[Keys.AUTO_SPEAK] ?: false,
            speechRate = prefs[Keys.SPEECH_RATE] ?: 1.0,
            selectedShamelaBooks = prefs[Keys.SHAMELA_BOOKS]?.toList() ?: DEFAULT_SHAMELA_BOOK_IDS
        )
    }

    suspend fun save(settings: UserSettings) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = settings.languageCode
            prefs[Keys.THEME_MODE] = settings.themeMode
            prefs[Keys.ACCENT_PALETTE] = settings.accentPalette
            prefs[Keys.FONT_SCALE] = settings.fontScale
            prefs[Keys.MADHHAB] = settings.madhhab
            prefs[Keys.RESPONSE_STYLE] = settings.responseStyle
            prefs[Keys.INCLUDE_ARABIC] = settings.includeArabicSources
            prefs[Keys.STREAMING] = settings.streamingEnabled
            prefs[Keys.AUTO_SPEAK] = settings.autoSpeakReplies
            prefs[Keys.SPEECH_RATE] = settings.speechRate
            prefs[Keys.SHAMELA_BOOKS] = settings.selectedShamelaBooks.toSet()
        }
    }
}
