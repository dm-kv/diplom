package ru.netology.nework.repository

import jakarta.inject.Singleton
import ru.netology.nework.api.UsersApiService
import jakarta.inject.Inject
import ru.netology.nework.data.auth.AuthStore
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.MediaType.Companion.toMediaTypeOrNull

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val api: UsersApiService,
    private val auth: AuthStore,
) : AuthRepository {

    override suspend fun register(login: String, pass: String, name: String) {
        val token = api.register(
            login.toRequestBody(), pass.toRequestBody(), name.toRequestBody(), null
        )
        auth.saveToken(token.token)
        auth.saveId(token.id)
    }

    override suspend fun authenticate(login: String, pass: String) {
        val token = api.authenticate(login.toRequestBody(), pass.toRequestBody())
        auth.saveToken(token.token)
        auth.saveId(token.id)
    }

    private fun String.toRequestBody() =
        this.toRequestBody("text/plain".toMediaTypeOrNull())
}