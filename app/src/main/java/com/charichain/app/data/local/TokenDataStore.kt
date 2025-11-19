package com.charichain.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore("charichain_prefs")

class TokenDataStore(private val context: Context) {
    private val KEY_TOKEN = stringPreferencesKey("jwt_token")
    private val KEY_NAME  = stringPreferencesKey("user_name")
    private val KEY_EMAIL = stringPreferencesKey("user_email")
    private val KEY_ROLE  = stringPreferencesKey("user_role")

    val token: Flow<String?> = context.dataStore.data.map { it[KEY_TOKEN] }
    val name:  Flow<String?> = context.dataStore.data.map { it[KEY_NAME] }
    val email: Flow<String?> = context.dataStore.data.map { it[KEY_EMAIL] }
    val role:  Flow<String?> = context.dataStore.data.map { it[KEY_ROLE] }

    suspend fun saveToken(token: String) {
        context.dataStore.edit { it[KEY_TOKEN] = token }
    }
    suspend fun saveUser(name: String, email: String, role: String) {
        context.dataStore.edit {
            it[KEY_NAME] = name
            it[KEY_EMAIL] = email
            it[KEY_ROLE] = role
        }
    }
    suspend fun clear() {
        context.dataStore.edit {
            it.remove(KEY_TOKEN)
            it.remove(KEY_NAME)
            it.remove(KEY_EMAIL)
            it.remove(KEY_ROLE)
        }
    }
}
