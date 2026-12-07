package ru.netology.nework.repository

import okhttp3.MultipartBody

interface AuthRepository {
    suspend fun register(login: String, pass: String, name: String, avatar: MultipartBody.Part?)
    suspend fun authenticate(login: String, pass: String)
    suspend fun updateProfile(name: String, job: String?, avatar: MultipartBody.Part?)
}