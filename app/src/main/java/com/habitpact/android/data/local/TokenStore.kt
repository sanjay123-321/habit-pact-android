package com.habitpact.android.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "session")

data class Session(val token: String, val userId: Long, val username: String)

/** Saves the JWT and user info so the user stays signed in between app launches. */
class TokenStore(private val context: Context) {

    private object Keys {
        val TOKEN = stringPreferencesKey("token")
        val USER_ID = longPreferencesKey("user_id")
        val USERNAME = stringPreferencesKey("username")
    }

    /** In-memory copy so the OkHttp interceptor can read it without blocking. */
    @Volatile
    var cachedToken: String? = null
        private set

    val session: Flow<Session?> = context.dataStore.data.map { prefs ->
        val token = prefs[Keys.TOKEN]
        cachedToken = token
        if (token == null) null
        else Session(token, prefs[Keys.USER_ID] ?: -1L, prefs[Keys.USERNAME].orEmpty())
    }

    suspend fun load(): Session? = session.first()

    suspend fun save(session: Session) {
        cachedToken = session.token
        context.dataStore.edit { prefs ->
            prefs[Keys.TOKEN] = session.token
            prefs[Keys.USER_ID] = session.userId
            prefs[Keys.USERNAME] = session.username
        }
    }

    suspend fun clear() {
        cachedToken = null
        context.dataStore.edit { it.clear() }
    }
}
