package ru.netology.nework.api

import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import ru.netology.nework.data.dto.Post
import retrofit2.http.Query

interface PostsApiService {

    @GET("api/posts/latest")
    suspend fun getLatest(@Query("count") count: Int = 20): List<Post>

    @GET("api/posts/{id}/before")
    suspend fun getBefore(
        @Path("id") id: Long,
    ): List<Post>

    @GET("api/posts/{id}/after")
    suspend fun getAfter(
        @Path("id") id: Long,
    ): List<Post>

    @POST("api/posts")
    suspend fun save(@retrofit2.http.Body post: Post): Post

    @POST("api/posts/{id}/like")
    suspend fun likeById(@Path("id") id: Long): Post

    @DELETE("api/posts/{id}")
    suspend fun deleteById(@Path("id") id: Long)
}