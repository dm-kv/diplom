package ru.netology.nework.data.dto

data class PostDto(
    val id: Long,
    val authorId: Long,
    val author: String,
    val authorJob: String? = null,
    val authorAvatar: String? = null,
    val content: String,
    val published: String,
    val coords: CoordinatesDto? = null,
    val link: String? = null,
    val mentionIds: List<Long> = emptyList(),
    val mentionedMe: Boolean = false,
    val likeOwnerIds: List<Long> = emptyList(),
    val likedByMe: Boolean = false,
    val attachment: AttachmentDto? = null,
    val users: Map<String, EventUser> = emptyMap(),
)

data class AttachmentDto(
    val url: String,
    val type: String
)

data class CoordinatesDto(
    val lat: Double,
    val long: Double
)