package ru.netology.nework.data.auth

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val auth: AuthStore) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val builder = chain.request().newBuilder()

        val token = runBlocking { auth.token.first() }
        if (!token.isNullOrBlank()) {
            builder.header("Authorization", token)
        }

        return chain.proceed(builder.build())
    }
}