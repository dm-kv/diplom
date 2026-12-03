package ru.netology.nework.data.dto

data class Post(
    val id: Long,
    val authorId: Long,
    val author: String,
    val authorAvatar: String?,
    val authorJob: String?,
    val content: String,
    val published: String,
    val coords: Coordinates?,
    val link: String?,
    val likeOwnerIds: List<Long> = emptyList(),
    val likedByMe: Boolean = false,
    val attachment: Attachment?,
    val ownedByMe: Boolean = false,
    val users: Map<Long, UserPreview> = emptyMap(),
)

data class Coordinates(
    val lat: Double,
    val long: Double,
)

data class Attachment(
    val url: String,
    val type: String,
)

data class UserPreview(
    val name: String,
    val avatar: String?,
)