package com.habitpact.android.data.remote

import com.habitpact.android.data.local.TokenStore
import okhttp3.Interceptor
import okhttp3.Response

/** Adds "Authorization: Bearer <token>" to every request once the user is signed in. */
class AuthInterceptor(private val tokenStore: TokenStore) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = tokenStore.cachedToken
        val request = if (token.isNullOrBlank()) {
            chain.request()
        } else {
            chain.request().newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        }
        return chain.proceed(request)
    }
}
