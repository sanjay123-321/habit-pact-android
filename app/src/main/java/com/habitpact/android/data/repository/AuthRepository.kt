package com.habitpact.android.data.repository

import com.habitpact.android.data.local.Session
import com.habitpact.android.data.local.TokenStore
import com.habitpact.android.data.remote.HabitPactApi
import com.habitpact.android.data.remote.LoginRequest
import com.habitpact.android.data.remote.RegisterRequest

class AuthRepository(
    private val api: HabitPactApi,
    private val tokenStore: TokenStore,
) {
    val session = tokenStore.session

    suspend fun login(username: String, password: String): Result<Unit> =
        safeCall { api.login(LoginRequest(username.trim(), password)) }
            .mapCatching { tokenStore.save(Session(it.token, it.userId, it.username)) }

    suspend fun register(username: String, email: String, password: String): Result<Unit> =
        safeCall { api.register(RegisterRequest(username.trim(), email.trim(), password)) }
            .mapCatching { tokenStore.save(Session(it.token, it.userId, it.username)) }

    suspend fun logout() = tokenStore.clear()
}
