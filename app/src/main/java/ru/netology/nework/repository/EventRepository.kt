package ru.netology.nework.repository

import okhttp3.MultipartBody
import ru.netology.nework.data.dto.Event
import ru.netology.nework.data.dto.MediaUpload

interface EventRepository {
    suspend fun getLatest(): List<Event>
    suspend fun getBefore(id: Long): List<Event>
    suspend fun getAfter(id: Long): List<Event>
    suspend fun save(event: Event): Event
    suspend fun likeById(id: Long): Event
    suspend fun dislikeById(id: Long): Event
    suspend fun deleteById(id: Long)
    suspend fun uploadMedia(part: MultipartBody.Part): MediaUpload
    suspend fun getEventById(id: Long): Event
}