package com.novapdf.app.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.novaDataStore by preferencesDataStore(name = "nova_preferences")

class UserPreferencesRepository(private val context: Context) {
    private val themeKey = stringPreferencesKey("theme_mode")
    private val reduceMotionKey = booleanPreferencesKey("reduce_motion")
    private val languageKey = stringPreferencesKey("app_language")

    val themeMode: Flow<String> = context.novaDataStore.data.map { it[themeKey] ?: "system" }
    val reduceMotion: Flow<Boolean> = context.novaDataStore.data.map { it[reduceMotionKey] ?: false }
    val language: Flow<String> = context.novaDataStore.data.map { it[languageKey] ?: "es" }

    suspend fun setThemeMode(value: String) {
        context.novaDataStore.edit { it[themeKey] = value }
    }

    suspend fun setReduceMotion(value: Boolean) {
        context.novaDataStore.edit { it[reduceMotionKey] = value }
    }

    suspend fun setLanguage(value: String) {
        context.novaDataStore.edit { it[languageKey] = value }
    }
}
