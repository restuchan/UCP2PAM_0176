package com.restu.ternakku.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionStore by preferencesDataStore(name = "session")

/** Menyimpan token JWT dan username di DataStore supaya sesi login bertahan setelah aplikasi ditutup. */
class TokenManager(private val context: Context) {

    private val tokenKey = stringPreferencesKey("jwt_token")
    private val usernameKey = stringPreferencesKey("username")

    val token: Flow<String?> = context.sessionStore.data.map { it[tokenKey] }
    val username: Flow<String?> = context.sessionStore.data.map { it[usernameKey] }

    suspend fun save(token: String, username: String) {
        context.sessionStore.edit {
            it[tokenKey] = token
            it[usernameKey] = username
        }
    }

    suspend fun clear() {
        context.sessionStore.edit { it.clear() }
    }
}