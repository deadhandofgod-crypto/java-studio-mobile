package com.javastudio.mobile.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.javastudio.mobile.ui.theme.AccentChoice
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studioDataStore: DataStore<Preferences> by preferencesDataStore("studio_preferences")

enum class ThemeMode(val label: String) {
    Dark("Dark"),
    Light("Light"),
    System("System"),
}

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.Dark,
    val accent: AccentChoice = AccentChoice.Blue,
    val editorFontSize: Int = 14,
    val consoleFontSize: Int = 12,
    val tabWidth: Int = 4,
    val lineNumbers: Boolean = true,
    val syntaxHighlighting: Boolean = true,
    val autoSave: Boolean = true,
    val autoIndent: Boolean = true,
    val wordWrap: Boolean = false,
    val showKeyboardToolbar: Boolean = true,
    val executionTimeoutSeconds: Int = 10,
)

class SettingsRepository(private val context: Context) {
    private object Keys {
        val theme = stringPreferencesKey("theme_mode")
        val accent = stringPreferencesKey("accent")
        val editorFont = intPreferencesKey("editor_font_size")
        val consoleFont = intPreferencesKey("console_font_size")
        val tabWidth = intPreferencesKey("tab_width")
        val lineNumbers = booleanPreferencesKey("line_numbers")
        val syntax = booleanPreferencesKey("syntax_highlighting")
        val autoSave = booleanPreferencesKey("auto_save")
        val autoIndent = booleanPreferencesKey("auto_indent")
        val wordWrap = booleanPreferencesKey("word_wrap")
        val toolbar = booleanPreferencesKey("keyboard_toolbar")
        val timeout = intPreferencesKey("execution_timeout")
    }

    val settings: Flow<AppSettings> = context.studioDataStore.data.map { prefs ->
        AppSettings(
            themeMode = runCatching { ThemeMode.valueOf(prefs[Keys.theme] ?: ThemeMode.Dark.name) }
                .getOrDefault(ThemeMode.Dark),
            accent = runCatching { AccentChoice.valueOf(prefs[Keys.accent] ?: AccentChoice.Blue.name) }
                .getOrDefault(AccentChoice.Blue),
            editorFontSize = (prefs[Keys.editorFont] ?: 14).coerceIn(10, 26),
            consoleFontSize = (prefs[Keys.consoleFont] ?: 12).coerceIn(10, 22),
            tabWidth = (prefs[Keys.tabWidth] ?: 4).coerceIn(2, 8),
            lineNumbers = prefs[Keys.lineNumbers] ?: true,
            syntaxHighlighting = prefs[Keys.syntax] ?: true,
            autoSave = prefs[Keys.autoSave] ?: true,
            autoIndent = prefs[Keys.autoIndent] ?: true,
            wordWrap = prefs[Keys.wordWrap] ?: false,
            showKeyboardToolbar = prefs[Keys.toolbar] ?: true,
            executionTimeoutSeconds = (prefs[Keys.timeout] ?: 10).coerceIn(2, 60),
        )
    }

    suspend fun setTheme(mode: ThemeMode) = edit { it[Keys.theme] = mode.name }
    suspend fun setAccent(accent: AccentChoice) = edit { it[Keys.accent] = accent.name }
    suspend fun setEditorFontSize(value: Int) = edit { it[Keys.editorFont] = value.coerceIn(10, 26) }
    suspend fun setConsoleFontSize(value: Int) = edit { it[Keys.consoleFont] = value.coerceIn(10, 22) }
    suspend fun setTabWidth(value: Int) = edit { it[Keys.tabWidth] = value.coerceIn(2, 8) }
    suspend fun setLineNumbers(value: Boolean) = edit { it[Keys.lineNumbers] = value }
    suspend fun setSyntaxHighlighting(value: Boolean) = edit { it[Keys.syntax] = value }
    suspend fun setAutoSave(value: Boolean) = edit { it[Keys.autoSave] = value }
    suspend fun setAutoIndent(value: Boolean) = edit { it[Keys.autoIndent] = value }
    suspend fun setWordWrap(value: Boolean) = edit { it[Keys.wordWrap] = value }
    suspend fun setKeyboardToolbar(value: Boolean) = edit { it[Keys.toolbar] = value }
    suspend fun setExecutionTimeout(value: Int) = edit { it[Keys.timeout] = value.coerceIn(2, 60) }

    private suspend fun edit(block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        context.studioDataStore.edit(block)
    }
}
