package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.shopDataStore: DataStore<Preferences> by preferencesDataStore(name = "kas_toko_prefs")

data class ShopSettings(
    val shopName: String = "Toko Buku & Fotocopy",
    val activeRecorderName: String = "Pemilik",
    val activeRecorderRole: RecorderRole = RecorderRole.PEMILIK,
    val ownerPin: String = "",
)

class ShopPreferencesRepository(private val context: Context) {
    private object Keys {
        val SHOP_NAME = stringPreferencesKey("shop_name")
        val ACTIVE_RECORDER_NAME = stringPreferencesKey("active_recorder_name")
        val ACTIVE_RECORDER_ROLE = stringPreferencesKey("active_recorder_role")
        val OWNER_PIN = stringPreferencesKey("owner_pin")
    }

    val settings: Flow<ShopSettings> = context.shopDataStore.data.map { prefs ->
        ShopSettings(
            shopName = prefs[Keys.SHOP_NAME]?.takeIf { it.isNotBlank() } ?: "Toko Buku & Fotocopy",
            activeRecorderName = prefs[Keys.ACTIVE_RECORDER_NAME]?.takeIf { it.isNotBlank() } ?: "Pemilik",
            activeRecorderRole = RecorderRole.fromString(
                prefs[Keys.ACTIVE_RECORDER_ROLE] ?: RecorderRole.PEMILIK.name
            ),
            ownerPin = prefs[Keys.OWNER_PIN] ?: "",
        )
    }

    suspend fun updateShopName(name: String) {
        val trimmed = name.trim()
        if (trimmed.isNotEmpty()) {
            context.shopDataStore.edit { prefs ->
                prefs[Keys.SHOP_NAME] = trimmed
            }
        }
    }

    suspend fun setActiveRecorder(name: String, role: RecorderRole) {
        context.shopDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_RECORDER_NAME] = name.trim()
            prefs[Keys.ACTIVE_RECORDER_ROLE] = role.name
        }
    }

    suspend fun updateOwnerPin(pin: String) {
        context.shopDataStore.edit { prefs ->
            prefs[Keys.OWNER_PIN] = pin.trim()
        }
    }
}
