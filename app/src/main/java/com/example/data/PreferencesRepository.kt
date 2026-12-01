package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "goushisanj_prefs")

class PreferencesRepository(private val context: Context) {

    private val recentQueriesKey = stringPreferencesKey("recent_queries")
    private val darkThemeOverrideKey = booleanPreferencesKey("dark_theme_override")
    private val hasThemeOverrideKey = booleanPreferencesKey("has_theme_override")

    val recentQueries: Flow<List<String>> = context.dataStore.data.map { prefs ->
        val raw = prefs[recentQueriesKey].orEmpty()
        if (raw.isBlank()) emptyList()
        else raw.split("|||").filter { it.isNotBlank() }
    }

    val darkThemePreference: Flow<Boolean?> = context.dataStore.data.map { prefs ->
        if (prefs[hasThemeOverrideKey] == true) prefs[darkThemeOverrideKey] else null
    }

    suspend fun saveRecentQuery(query: String) {
        val clean = query.trim()
        if (clean.isBlank()) return
        context.dataStore.edit { prefs ->
            val current = prefs[recentQueriesKey]
                .orEmpty()
                .split("|||")
                .filter { it.isNotBlank() && it != clean }
            val updated = (listOf(clean) + current).take(6)
            prefs[recentQueriesKey] = updated.joinToString("|||")
        }
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[hasThemeOverrideKey] = true
            prefs[darkThemeOverrideKey] = isDark
        }
    }
}
