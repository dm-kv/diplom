package ru.netology.nework.repository

import jakarta.inject.Inject
import jakarta.inject.Singleton
import kotlinx.coroutines.flow.first
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import ru.netology.nework.api.UsersApiService
import ru.netology.nework.data.auth.AuthState
import ru.netology.nework.data.auth.AuthStore

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val api: UsersApiService,
    private val authStore: AuthStore,
) : AuthRepository {

    override suspend fun register(
        login: String,
        pass: String,
        name: String,
        avatar: okhttp3.MultipartBody.Part?,
    ) {
        val dto = api.register(
            login.toRequestBody(), pass.toRequestBody(), name.toRequestBody(), avatar
        )
        authStore.save(
            AuthState(id = dto.id, token = dto.token, avatar = dto.avatar)
        )
    }

    override suspend fun authenticate(login: String, pass: String) {
        val dto = api.authenticate(login = login, pass = pass)
        authStore.save(
            AuthState(id = dto.id, token = dto.token, avatar = dto.avatar)
        )
    }

    private fun String.toRequestBody() =
        this.toRequestBody("text/plain".toMediaTypeOrNull())
}