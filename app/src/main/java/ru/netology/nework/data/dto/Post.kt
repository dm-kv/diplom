package ru.netology.nework.data.dto

data class Post(
    val id: Long,
    val authorId: Long? = null,
    val author: String,
    val authorJob: String?,
    val authorAvatar: String?,
    val content: String,
    val published: String,
    val coords: CoordinatesDto? = null,
    val link: String? = null,
    val likedByMe: Boolean,
    val likes: Int,
    val attachment: Attachment? = null,
    val mentionIds: List<Long> = emptyList(),
    val users: Map<String, EventUser> = emptyMap(),
)

data class Attachment(
    val url: String,
    val type: String,
)