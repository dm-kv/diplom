package ru.netology.nework.repository

import okhttp3.MultipartBody
import ru.netology.nework.data.dto.MediaUpload
import ru.netology.nework.data.dto.Post

interface PostRepository {
    suspend fun getLatest(): List<Post>
    suspend fun getBefore(id: Long): List<Post>
    suspend fun getAfter(id: Long): List<Post>
    suspend fun save(post: Post): Post
    suspend fun likeById(id: Long): Post
    suspend fun deleteById(id: Long)
    suspend fun dislikeById(id: Long): Post
    suspend fun uploadMedia(part: MultipartBody.Part): MediaUpload
    suspend fun getById(id: Long): Post
}