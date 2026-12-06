package ru.netology.nework.data.auth

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val authStore: AuthStore) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val builder = chain.request().newBuilder()

        val state = runBlocking { authStore.auth.first() }
        val token = state.token
        if (!token.isNullOrBlank()) {
            builder.header("Authorization", token)
        }

        return chain.proceed(builder.build())
    }
}