package ru.netology.nework.api

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import ru.netology.nework.data.dto.Token

interface UsersApiService {

    @Multipart
    @POST("api/users/registration")
    suspend fun register(
        @Part("login") login: RequestBody,
        @Part("pass") pass: RequestBody,
        @Part("name") name: RequestBody,
        @Part file: MultipartBody.Part?,
    ): Token

    @Multipart
    @POST("api/users/authentication")
    suspend fun authenticate(
        @Part("login") login: RequestBody,
        @Part("pass") pass: RequestBody,
    ): Token
}