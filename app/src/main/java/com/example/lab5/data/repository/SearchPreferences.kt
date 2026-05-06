package com.example.lab5.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "search_prefs")

class SearchPreferences(private val context: Context) {

    companion object {
        private val KEY_LAST_QUERY = stringPreferencesKey("last_query")
    }

    val lastQuery: Flow<String> = context.dataStore.data
        .map { prefs -> prefs[KEY_LAST_QUERY] ?: "" }

    suspend fun saveQuery(query: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_LAST_QUERY] = query
        }
    }
}
