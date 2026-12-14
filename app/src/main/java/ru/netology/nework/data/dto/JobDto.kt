package ru.netology.nework.data.dto

data class JobDto(
    val id: Long,
    val name: String,
    val position: String,
    val link: String? = null,
    val start: String,
    val finish: String? = null,
)