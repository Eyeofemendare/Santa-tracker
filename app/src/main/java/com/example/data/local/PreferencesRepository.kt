package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.santaDataStore: DataStore<Preferences> by preferencesDataStore(name = "santa_prefs")

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val CHILD_NAME = stringPreferencesKey("child_name")
        val TOTAL_STARS = intPreferencesKey("total_stars")
        val UNLOCK_ALL_ADVENT = booleanPreferencesKey("unlock_all_advent")
    }

    val soundEnabled: Flow<Boolean> = context.santaDataStore.data
        .map { it[Keys.SOUND_ENABLED] ?: true }

    val childName: Flow<String> = context.santaDataStore.data
        .map { it[Keys.CHILD_NAME] ?: "" }

    val totalStars: Flow<Int> = context.santaDataStore.data
        .map { it[Keys.TOTAL_STARS] ?: 0 }

    val unlockAllAdvent: Flow<Boolean> = context.santaDataStore.data
        .map { it[Keys.UNLOCK_ALL_ADVENT] ?: false }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.santaDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setChildName(name: String) {
        context.santaDataStore.edit { it[Keys.CHILD_NAME] = name.trim() }
    }

    suspend fun addStars(amount: Int) {
        if (amount <= 0) return
        context.santaDataStore.edit { prefs ->
            prefs[Keys.TOTAL_STARS] = (prefs[Keys.TOTAL_STARS] ?: 0) + amount
        }
    }

    suspend fun setUnlockAllAdvent(unlock: Boolean) {
        context.santaDataStore.edit { it[Keys.UNLOCK_ALL_ADVENT] = unlock }
    }
}
