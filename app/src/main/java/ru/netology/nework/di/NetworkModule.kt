package ru.netology.nework.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import ru.netology.nework.api.PostsApiService
import ru.netology.nework.data.auth.AuthStore
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import ru.netology.nework.BuildConfig
import ru.netology.nework.data.auth.AuthInterceptor

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(auth: AuthStore): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(auth))
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY
            else HttpLoggingInterceptor.Level.NONE
        })
        .connectTimeout(15, TimeUnit.SECONDS)
        .build()

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl("http://94.228.125.136:8080/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    @Provides
    @Singleton
    fun providePostsApi(retrofit: Retrofit): PostsApiService =
        retrofit.create(PostsApiService::class.java)
}