package ru.netology.nework.api

import okhttp3.MultipartBody
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Body
import retrofit2.http.Multipart
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query
import ru.netology.nework.data.dto.MediaUpload
import ru.netology.nework.data.dto.Post
import ru.netology.nework.data.dto.PostDto
import ru.netology.nework.data.dto.UserDto

interface PostsApiService {

    @Multipart
    @POST("api/media")
    suspend fun uploadMedia(@Part file: MultipartBody.Part): MediaUpload

    @GET("api/posts/latest")
    suspend fun getLatest(@Query("count") count: Int = 20): List<PostDto>

    @GET("api/posts/{id}/before")
    suspend fun getBefore(
        @Path("id") id: Long,
        @Query("count") count: Int = 20,
    ): List<PostDto>

    @GET("api/posts/{id}/after")
    suspend fun getAfter(
        @Path("id") id: Long,
        @Query("count") count: Int = 20,
    ): List<PostDto>

    @POST("api/posts")
    suspend fun save(@Body post: PostDto): PostDto

    @POST("api/posts/{id}/likes")
    suspend fun likeById(@Path("id") id: Long): PostDto

    @DELETE("api/posts/{id}")
    suspend fun deleteById(@Path("id") id: Long)

    @DELETE("api/posts/{id}/likes")
    suspend fun dislikeById(@Path("id") id: Long): PostDto

    @GET("api/users/{id}")
    suspend fun getUser(@Path("id") id: Long): UserDto
}