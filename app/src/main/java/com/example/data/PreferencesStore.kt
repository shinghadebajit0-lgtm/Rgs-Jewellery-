package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.shinghaDataStore: DataStore<Preferences> by preferencesDataStore(name = "shingha_prefs")

class PreferencesStore(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("app_language")
        val LAST_BUDGET = doublePreferencesKey("last_budget")
    }

    val languageFlow: Flow<AppLanguage> = context.shinghaDataStore.data.map { prefs ->
        AppLanguage.fromCode(prefs[Keys.LANGUAGE])
    }

    val lastBudgetFlow: Flow<Double> = context.shinghaDataStore.data.map { prefs ->
        prefs[Keys.LAST_BUDGET] ?: 75000.0
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.shinghaDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language.code
        }
    }

    suspend fun setLastBudget(budget: Double) {
        context.shinghaDataStore.edit { prefs ->
            prefs[Keys.LAST_BUDGET] = budget.coerceIn(5000.0, 2000000.0)
        }
    }
}
