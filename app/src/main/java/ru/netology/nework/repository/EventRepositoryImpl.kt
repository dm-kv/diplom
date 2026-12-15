package ru.netology.nework.repository

import okhttp3.MultipartBody
import ru.netology.nework.api.EventsApiService
import ru.netology.nework.api.PostsApiService
import ru.netology.nework.data.dto.Event
import ru.netology.nework.data.dto.MediaUpload
import ru.netology.nework.data.dto.toEvent
import ru.netology.nework.data.dto.toEventDto
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EventRepositoryImpl @Inject constructor(
    private val api: EventsApiService,
    private val mediaApi: PostsApiService,
) : EventRepository {

    override suspend fun getLatest(): List<Event> =
        api.getLatest().map { it.toEvent() }

    override suspend fun getBefore(id: Long): List<Event> =
        api.getBefore(id).map { it.toEvent() }

    override suspend fun getAfter(id: Long): List<Event> =
        api.getAfter(id).map { it.toEvent() }

    override suspend fun save(event: Event): Event =
        api.save(event.toEventDto()).toEvent()

    override suspend fun likeById(id: Long): Event =
        api.likeById(id).toEvent()

    override suspend fun dislikeById(id: Long): Event =
        api.dislikeById(id).toEvent()

    override suspend fun deleteById(id: Long) {
        api.deleteById(id)
    }

    override suspend fun uploadMedia(part: MultipartBody.Part): MediaUpload =
        mediaApi.uploadMedia(part)

    override suspend fun getEventById(id: Long): Event =
        api.getEventById(id).toEvent()

}