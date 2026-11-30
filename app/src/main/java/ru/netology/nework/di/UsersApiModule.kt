package ru.netology.nework.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import ru.netology.nework.api.UsersApiService
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UsersApiModule {

    @Provides
    @Singleton
    fun provideUsersApi(retrofit: Retrofit): UsersApiService =
        retrofit.create(UsersApiService::class.java)
}