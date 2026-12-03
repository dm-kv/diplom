package ru.netology.nework.repository

import ru.netology.nework.api.PostsApiService
import ru.netology.nework.data.dto.Post
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PostRepositoryImpl @Inject constructor(
    private val api: PostsApiService,
) : PostRepository {

    override suspend fun getLatest(): List<Post> =
        api.getLatest()

    override suspend fun getBefore(id: Long): List<Post> =
        api.getBefore(id)

    override suspend fun getAfter(id: Long): List<Post> =
        api.getAfter(id)

    override suspend fun save(post: Post): Post =
        api.save(post)

    override suspend fun likeById(id: Long): Post =
        api.likeById(id)

    override suspend fun deleteById(id: Long) =
        api.deleteById(id)
}