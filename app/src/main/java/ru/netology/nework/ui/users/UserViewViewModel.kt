package ru.netology.nework.ui.users

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.netology.nework.api.UsersApiService
import ru.netology.nework.data.dto.JobDto
import ru.netology.nework.data.dto.Post
import ru.netology.nework.data.dto.toPost
import ru.netology.nework.repository.PostRepository
import javax.inject.Inject

sealed interface UserViewState {
    data object Loading : UserViewState
    data class Wall(val posts: List<Post>) : UserViewState
    data class Jobs(val jobs: List<JobDto>) : UserViewState
    data object Error : UserViewState
}

@HiltViewModel
class UserViewViewModel @Inject constructor(
    private val usersApi: UsersApiService,
    private val postsRepository: PostRepository,
) : ViewModel() {

    private val _state = MutableStateFlow<UserViewState>(UserViewState.Loading)
    val state: StateFlow<UserViewState> = _state.asStateFlow()

    fun loadWall(userId: Long) {
        viewModelScope.launch {
            _state.value = UserViewState.Loading
            try {
                val posts = usersApi.getUserWall(userId).map { it.toPost() }
                _state.value = UserViewState.Wall(posts)
            } catch (e: Exception) {
                Log.e("UserView", "wall load failed", e)
                _state.value = UserViewState.Error
            }
        }
    }

    fun loadJobs(userId: Long) {
        viewModelScope.launch {
            _state.value = UserViewState.Loading
            try {
                _state.value = UserViewState.Jobs(usersApi.getUserJobs(userId))
            } catch (e: Exception) {
                Log.e("UserView", "jobs load failed", e)
                _state.value = UserViewState.Error
            }
        }
    }

    fun likeById(post: Post) {
        val current = (_state.value as? UserViewState.Wall) ?: return
        _state.value = UserViewState.Wall(
            current.posts.map {
                if (it.id == post.id) it.copy(likedByMe = true, likes = it.likes + 1) else it
            }
        )
        viewModelScope.launch {
            try {
                val updated = postsRepository.likeById(post.id)
                val fresh = (_state.value as? UserViewState.Wall) ?: return@launch
                _state.value = UserViewState.Wall(
                    fresh.posts.map { if (it.id == updated.id) updated else it }
                )
            } catch (e: Exception) {
                Log.e("UserView", "like failed", e)
                _state.value = current
            }
        }
    }

    fun dislikeById(post: Post) {
        val current = (_state.value as? UserViewState.Wall) ?: return
        _state.value = UserViewState.Wall(
            current.posts.map {
                if (it.id == post.id) it.copy(likedByMe = false, likes = (it.likes - 1).coerceAtLeast(0)) else it
            }
        )
        viewModelScope.launch {
            try {
                val updated = postsRepository.dislikeById(post.id)
                val fresh = (_state.value as? UserViewState.Wall) ?: return@launch
                _state.value = UserViewState.Wall(
                    fresh.posts.map { if (it.id == updated.id) updated else it }
                )
            } catch (e: Exception) {
                Log.e("UserView", "dislike failed", e)
                _state.value = current
            }
        }
    }

    fun removeById(post: Post) {
        val current = (_state.value as? UserViewState.Wall) ?: return
        val original = current.posts
        _state.value = UserViewState.Wall(original.filter { it.id != post.id })

        viewModelScope.launch {
            try {
                postsRepository.deleteById(post.id)
            } catch (e: Exception) {
                Log.e("UserView", "remove failed", e)
                _state.value = UserViewState.Wall(original)
            }
        }
    }
}