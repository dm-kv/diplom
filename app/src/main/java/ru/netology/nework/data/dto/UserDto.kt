package ru.netology.nework.data.dto

import com.google.gson.annotations.SerializedName

data class UserDto(
    val id: Long,
    val name: String,
    val avatar: String? = null,
    @SerializedName("job")
    val job: String? = null,
    val login: String? = null,
    val password: String? = null,
)