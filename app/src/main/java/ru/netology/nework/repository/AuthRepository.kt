package ru.netology.nework.repository

interface AuthRepository {
    suspend fun register(login: String, pass: String, name: String, avatar: okhttp3.MultipartBody.Part?)
    suspend fun authenticate(login: String, pass: String)
}