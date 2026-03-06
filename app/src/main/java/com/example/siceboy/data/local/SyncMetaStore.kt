package com.example.siceboy.data.local

import android.content.Context
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.syncDataStore by preferencesDataStore(name = "sync_meta")

object SyncMetaStore {

    private fun key(feature: String) = longPreferencesKey("last_updated_$feature")

    suspend fun setLastUpdated(context: Context, feature: String, millis: Long) {
        context.syncDataStore.edit { prefs ->
            prefs[key(feature)] = millis
        }
    }

    fun lastUpdatedFlow(context: Context, feature: String): Flow<Long?> =
        context.syncDataStore.data.map { prefs -> prefs[key(feature)] }
}