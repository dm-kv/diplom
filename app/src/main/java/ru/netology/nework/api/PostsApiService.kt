package ru.netology.nework.api

import okhttp3.RequestBody
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Body
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query
import ru.netology.nework.data.dto.PostDto
import ru.netology.nework.data.dto.UserDto

interface PostsApiService {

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

    @POST("api/posts/{id}/like")
    suspend fun likeById(@Path("id") id: Long): PostDto

    @DELETE("api/posts/{id}")
    suspend fun deleteById(@Path("id") id: Long)

    @GET("api/users/{id}")
    suspend fun getUser(@Path("id") id: Long): UserDto

    @Multipart
    @PATCH("api/users/{id}")
    suspend fun updateUser(
        @Path("id") id: Long,
        @Part("name") name: RequestBody,
        @Part("job") job: RequestBody?,
    ): UserDto
}