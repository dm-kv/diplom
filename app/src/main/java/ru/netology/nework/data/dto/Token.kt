package ru.netology.nework.data.dto

data class Token(
    val id: Long,
    val token: String,
    val avatar: String? = null,
)