package ru.netology.nework.repository

interface AuthRepository {
    suspend fun register(login: String, pass: String, name: String)
    suspend fun authenticate(login: String, pass: String)
}