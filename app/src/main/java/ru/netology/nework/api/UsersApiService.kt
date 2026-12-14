package ru.netology.nework.api

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import ru.netology.nework.data.dto.JobDto
import ru.netology.nework.data.dto.PostDto
import ru.netology.nework.data.dto.Token
import ru.netology.nework.data.dto.UserDto

interface UsersApiService {

    @Multipart
    @POST("api/users/registration")
    suspend fun register(
        @Part("login") login: RequestBody,
        @Part("pass") pass: RequestBody,
        @Part("name") name: RequestBody,
        @Part file: MultipartBody.Part?,
    ): Token

    @Multipart
    @POST("api/users/authentication")
    suspend fun authenticate(
        @Part("login") login: RequestBody,
        @Part("pass") pass: RequestBody,
    ): Token

    @Multipart
    @PATCH("api/my/profile")
    suspend fun updateMyProfile(
        @Part("name") name: RequestBody,
        @Part("job") job: RequestBody?,
        @Part file: MultipartBody.Part?,
    ): UserDto

    @GET("api/users")
    suspend fun getUsers(): List<UserDto>

    @GET("api/users/{id}")
    suspend fun getUser(@Path("id") id: Long): UserDto

    @GET("api/{id}/wall")
    suspend fun getUserWall(@Path("id") id: Long): List<PostDto>

    @GET("api/{id}/jobs")
    suspend fun getUserJobs(@Path("id") id: Long): List<JobDto>

    @GET("api/my/jobs")
    suspend fun getMyJobs(): List<JobDto>

    @POST("api/my/jobs")
    suspend fun saveJob(@Body jobDto: JobDto): JobDto

    @PUT("api/my/jobs/{id}")
    suspend fun updateJob(@Path("id") id: Long, @Body jobDto: JobDto): JobDto

    @DELETE("api/my/jobs/{id}")
    suspend fun deleteJobById(@Path("id") id: Long)
}