package com.opencookie.admin.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PinStore @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {
    suspend fun isPinConfigured(): Boolean =
        dataStore.data.map { it[KEY_PIN_HASH] != null }.first()

    suspend fun verifyPin(pin: String): Boolean {
        val storedHash = dataStore.data.map { it[KEY_PIN_HASH] }.first() ?: return false
        return storedHash == hashPin(pin)
    }

    suspend fun savePin(pin: String) {
        dataStore.edit { it[KEY_PIN_HASH] = hashPin(pin) }
    }

    private fun hashPin(pin: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest("$PIN_SALT$pin".toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    companion object {
        private val KEY_PIN_HASH = stringPreferencesKey("pin_hash")
        private const val PIN_SALT = "open-cookie-admin-pin-v1"
        const val PIN_LENGTH = 6
    }
}
