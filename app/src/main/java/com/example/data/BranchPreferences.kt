package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.branchDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "newcastle_vw_branch_prefs"
)

class BranchPreferences(private val context: Context) {
    private val selectedBranchKey = stringPreferencesKey("selected_branch_id")

    val selectedBranchId: Flow<String?> = context.branchDataStore.data.map { prefs ->
        prefs[selectedBranchKey]
    }

    suspend fun setSelectedBranchId(branchId: String) {
        context.branchDataStore.edit { prefs ->
            prefs[selectedBranchKey] = branchId
        }
    }
}
