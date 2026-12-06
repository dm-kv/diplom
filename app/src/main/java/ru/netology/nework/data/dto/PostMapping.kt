package ru.netology.nework.data.dto

fun PostDto.toPost(): Post = Post(
    id = id,
    author = author,
    authorJob = authorJob,
    authorAvatar = authorAvatar,
    content = content,
    published = published,
    likedByMe = likedByMe,
    likes = likeOwnerIds.size,
    attachment = attachment?.let { Attachment(url = it.url, type = it.type) }
)

fun Post.toPostDto(): PostDto = PostDto(
    id = id,
    authorId = 0L,
    author = author,
    authorJob = authorJob,
    authorAvatar = authorAvatar,
    content = content,
    published = published,
    likedByMe = likedByMe,
    likeOwnerIds = List(likes) { 0L },
    attachment = attachment?.let { AttachmentDto(url = it.url, type = it.type) }
)