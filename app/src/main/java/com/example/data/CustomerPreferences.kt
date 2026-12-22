package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.customerDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "docrat_vw_customer_prefs"
)

class CustomerPreferences(private val context: Context) {
    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val profileAdapter = moshi.adapter(CachedCustomerProfile::class.java)
    private val vehicleListType = Types.newParameterizedType(List::class.java, CachedSavedVehicle::class.java)
    private val vehiclesAdapter = moshi.adapter<List<CachedSavedVehicle>>(vehicleListType)

    private fun profileKey(uid: String) = stringPreferencesKey("profile_$uid")
    private fun garageKey(uid: String) = stringPreferencesKey("garage_$uid")

    fun observeProfile(uid: String): Flow<CustomerProfile?> =
        context.customerDataStore.data.map { prefs ->
            prefs[profileKey(uid)]?.let { raw ->
                runCatching { profileAdapter.fromJson(raw)?.toModel() }.getOrNull()
            }
        }

    fun observeGarage(uid: String): Flow<List<SavedVehicle>> =
        context.customerDataStore.data.map { prefs ->
            prefs[garageKey(uid)]?.let { raw ->
                runCatching {
                    vehiclesAdapter.fromJson(raw)?.map { it.toModel() }.orEmpty()
                }.getOrDefault(emptyList())
            }.orEmpty()
        }

    suspend fun saveProfile(profile: CustomerProfile) {
        if (profile.uid.isBlank()) return
        val json = profileAdapter.toJson(CachedCustomerProfile.fromModel(profile))
        context.customerDataStore.edit { prefs ->
            prefs[profileKey(profile.uid)] = json
        }
    }

    suspend fun saveGarage(uid: String, vehicles: List<SavedVehicle>) {
        if (uid.isBlank()) return
        val json = vehiclesAdapter.toJson(vehicles.map { CachedSavedVehicle.fromModel(it) })
        context.customerDataStore.edit { prefs ->
            prefs[garageKey(uid)] = json
        }
    }

    suspend fun readProfile(uid: String): CustomerProfile? {
        return observeProfile(uid).first()
    }

    suspend fun readGarage(uid: String): List<SavedVehicle> {
        return observeGarage(uid).first()
    }

    suspend fun clearUserData(uid: String) {
        if (uid.isBlank()) return
        context.customerDataStore.edit { prefs ->
            prefs.remove(profileKey(uid))
            prefs.remove(garageKey(uid))
        }
    }
}
