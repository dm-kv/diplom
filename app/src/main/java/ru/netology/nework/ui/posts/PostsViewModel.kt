package ru.netology.nework.ui.posts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.netology.nework.data.dto.Post
import javax.inject.Inject
import android.util.Log
import dagger.hilt.android.lifecycle.HiltViewModel
import ru.netology.nework.repository.PostRepository

data class FeedModel(
    val posts: List<Post> = emptyList(),
    val empty: Boolean = false,
)

sealed interface FeedState {
    data object Loading : FeedState
    data class Success(val data: FeedModel) : FeedState
    data object Error : FeedState
}

@HiltViewModel
class PostsViewModel @Inject constructor(
    private val repository: PostRepository,
) : ViewModel() {

    private val _state = MutableStateFlow<FeedState>(FeedState.Loading)
    val state: StateFlow<FeedState> = _state.asStateFlow()

    fun loadPosts() {
        viewModelScope.launch {
            _state.value = FeedState.Loading
            try {
                val posts = repository.getLatest()
                _state.value = FeedState.Success(FeedModel(posts, posts.isEmpty()))
            } catch (e: Exception) {
                Log.e("Posts", "load failed", e)
                _state.value = FeedState.Error
            }
        }
    }

    fun likeById(post: Post) {
        viewModelScope.launch {
            val current = (_state.value as? FeedState.Success)?.data ?: return@launch
            _state.value = FeedState.Success(
                current.copy(
                    posts = current.posts.map {
                        if (it.id == post.id) it.copy(likedByMe = true, likes = it.likes + 1) else it
                    }
                )
            )
            try {
                val updated = repository.likeById(post.id)
                val fresh = (_state.value as? FeedState.Success)?.data ?: return@launch
                _state.value = FeedState.Success(
                    fresh.copy(
                        posts = fresh.posts.map { if (it.id == updated.id) updated else it }
                    )
                )
            } catch (e: Exception) {
                Log.e("Posts", "like failed", e)
                _state.value = FeedState.Success(
                    current.copy(
                        posts = current.posts.map { if (it.id == post.id) post else it }
                    )
                )
            }
        }
    }

    fun dislikeById(post: Post) {
        viewModelScope.launch {
            val current = (_state.value as? FeedState.Success)?.data ?: return@launch
            _state.value = FeedState.Success(
                current.copy(
                    posts = current.posts.map {
                        if (it.id == post.id) it.copy(likedByMe = false, likes = (it.likes - 1).coerceAtLeast(0)) else it
                    }
                )
            )
            try {
                val updated = repository.dislikeById(post.id)
                val fresh = (_state.value as? FeedState.Success)?.data ?: return@launch
                _state.value = FeedState.Success(
                    fresh.copy(
                        posts = fresh.posts.map { if (it.id == updated.id) updated else it }
                    )
                )
            } catch (e: Exception) {
                Log.e("Posts", "dislike failed", e)
                _state.value = FeedState.Success(
                    current.copy(
                        posts = current.posts.map { if (it.id == post.id) post else it }
                    )
                )
            }
        }
    }
    fun removeById(post: Post) {
        val current = (_state.value as? FeedState.Success)?.data ?: return
        val original = current.posts
        _state.value = FeedState.Success(
            current.copy(posts = original.filter { it.id != post.id })
        )

        viewModelScope.launch {
            try {
                repository.deleteById(post.id)
            } catch (e: Exception) {
                Log.e("Posts", "remove failed", e)
                _state.value = FeedState.Success(
                    current.copy(posts = original)
                )
            }
        }
    }
}