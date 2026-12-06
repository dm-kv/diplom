package ru.netology.nework.data.auth

data class AuthState(
    val id: Long? = null,
    val token: String? = null,
    val avatar: String? = null,
) {
    val authenticated: Boolean
        get() = token != null && id != null
}