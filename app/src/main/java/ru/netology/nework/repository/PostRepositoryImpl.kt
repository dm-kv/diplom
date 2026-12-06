package ru.netology.nework.repository

import ru.netology.nework.api.PostsApiService
import ru.netology.nework.data.dto.Post
import ru.netology.nework.data.dto.toPost
import ru.netology.nework.data.dto.toPostDto
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PostRepositoryImpl @Inject constructor(
    private val api: PostsApiService,
) : PostRepository {

    override suspend fun getLatest(): List<Post> =
        api.getLatest().map { it.toPost() }

    override suspend fun getBefore(id: Long): List<Post> =
        api.getBefore(id).map { it.toPost() }

    override suspend fun getAfter(id: Long): List<Post> =
        api.getAfter(id).map { it.toPost() }

    override suspend fun save(post: Post): Post =
        api.save(post.toPostDto()).toPost()

    override suspend fun likeById(id: Long): Post =
        api.likeById(id).toPost()

    override suspend fun deleteById(id: Long) {
        api.deleteById(id)
    }
}