package ru.netology.nework.api

import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Body
import retrofit2.http.Path
import retrofit2.http.Query
import ru.netology.nework.data.dto.EventDto

interface EventsApiService {

    @GET("api/events/latest")
    suspend fun getLatest(@Query("count") count: Int = 20): List<EventDto>

    @GET("api/events/{id}/before")
    suspend fun getBefore(
        @Path("id") id: Long,
        @Query("count") count: Int = 20,
    ): List<EventDto>

    @GET("api/events/{id}/after")
    suspend fun getAfter(
        @Path("id") id: Long,
        @Query("count") count: Int = 20,
    ): List<EventDto>

    @POST("api/events")
    suspend fun save(@Body event: EventDto): EventDto

    @DELETE("api/events/{id}")
    suspend fun deleteById(@Path("id") id: Long)

    @POST("api/events/{id}/likes")
    suspend fun likeById(@Path("id") id: Long): EventDto

    @DELETE("api/events/{id}/likes")
    suspend fun dislikeById(@Path("id") id: Long): EventDto

    @GET("api/events/{id}")
    suspend fun getEventById(@Path("id") id: Long): EventDto
}