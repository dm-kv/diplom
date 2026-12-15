package ru.netology.nework.data.dto

fun PostDto.toPost(): Post = Post(
    id = id,
    authorId = authorId,
    author = author,
    authorJob = authorJob,
    authorAvatar = authorAvatar,
    content = content,
    published = published,
    coords = coords,
    link = link,
    likedByMe = likedByMe,
    likes = likeOwnerIds.size,
    attachment = attachment?.let { Attachment(url = it.url, type = it.type) },
    mentionIds = mentionIds,
    users = users,
)

fun Post.toPostDto(): PostDto = PostDto(
    id = id,
    authorId = authorId ?: 0L,
    author = author,
    authorJob = authorJob,
    authorAvatar = authorAvatar,
    content = content,
    published = published,
    coords = coords,
    link = link,
    likedByMe = likedByMe,
    likeOwnerIds = emptyList(),
    attachment = attachment?.let { AttachmentDto(url = it.url, type = it.type) },
    mentionIds = mentionIds,
)