package ru.netology.nework.data.dto

data class EventDto(
    val id: Long,
    val authorId: Long,
    val author: String,
    val authorJob: String? = null,
    val authorAvatar: String? = null,
    val content: String,
    val published: String,
    val datetime: String,
    val coords: CoordinatesDto? = null,
    val type: String,
    val likeOwnerIds: List<Long> = emptyList(),
    val likedByMe: Boolean = false,
    val speakerIds: List<Long> = emptyList(),
    val participantsIds: List<Long> = emptyList(),
    val participatedByMe: Boolean = false,
    val attachment: AttachmentDto? = null,
    val link: String? = null,
    val ownedByMe: Boolean = false,
)

data class EventUser(
    val name: String,
    val avatar: String? = null,
)

data class Event(
    val id: Long,
    val authorId: Long,
    val author: String,
    val authorJob: String?,
    val authorAvatar: String?,
    val content: String,
    val published: String,
    val datetime: String,
    val type: String,
    val coords: CoordinatesDto? = null,
    val link: String? = null,
    val likedByMe: Boolean,
    val likes: Int,
    val participatedByMe: Boolean,
    val speakerIds: List<Long> = emptyList(),
    val participants: Int,
    val attachment: Attachment? = null,
)

fun EventDto.toEvent(): Event = Event(
    id = id,
    authorId = authorId,
    author = author,
    authorJob = authorJob,
    authorAvatar = authorAvatar,
    content = content,
    published = published,
    datetime = datetime,
    type = type,
    coords = coords,
    link = link,
    likedByMe = likedByMe,
    likes = likeOwnerIds.size,
    participatedByMe = participatedByMe,
    speakerIds = speakerIds,
    participants = participantsIds.size,
    attachment = attachment?.let { Attachment(url = it.url, type = it.type) },
)

fun Event.toEventDto(): EventDto = EventDto(
    id = id,
    authorId = authorId,
    author = author,
    authorJob = authorJob,
    authorAvatar = authorAvatar,
    content = content,
    published = published,
    datetime = datetime,
    type = type,
    coords = coords,
    link = link,
    likedByMe = likedByMe,
    speakerIds = speakerIds,
    attachment = attachment?.let { AttachmentDto(url = it.url, type = it.type) },
)