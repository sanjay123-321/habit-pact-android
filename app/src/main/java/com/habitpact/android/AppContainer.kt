package com.habitpact.android

import android.content.Context
import com.habitpact.android.data.local.TokenStore
import com.habitpact.android.data.remote.NetworkModule
import com.habitpact.android.data.repository.AuthRepository
import com.habitpact.android.data.repository.PactRepository

/** Simple manual dependency injection: one shared instance of each dependency. */
class AppContainer(context: Context) {
    val tokenStore = TokenStore(context.applicationContext)
    private val api = NetworkModule.createApi(tokenStore)
    val authRepository = AuthRepository(api, tokenStore)
    val pactRepository = PactRepository(api)
}
