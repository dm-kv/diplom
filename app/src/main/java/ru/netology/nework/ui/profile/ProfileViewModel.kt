package ru.netology.nework.ui.profile

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import ru.netology.nework.api.UsersApiService
import ru.netology.nework.data.auth.AuthStore
import ru.netology.nework.data.dto.JobDto
import ru.netology.nework.data.dto.Post
import ru.netology.nework.data.dto.UserDto
import ru.netology.nework.data.dto.toPost
import ru.netology.nework.repository.PostRepository
import javax.inject.Inject

sealed interface ProfileState {
    data object Loading : ProfileState
    data class Success(val user: UserDto) : ProfileState
    data class Error(val message: String) : ProfileState
}

sealed interface ProfileContentState {
    data object Loading : ProfileContentState
    data class Wall(val posts: List<Post>) : ProfileContentState
    data class Jobs(val jobs: List<JobDto>) : ProfileContentState
    data object Error : ProfileContentState
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val usersApi: UsersApiService,
    private val postsRepository: PostRepository,
    private val authStore: AuthStore,
) : ViewModel() {

    private val _state = MutableStateFlow<ProfileState>(ProfileState.Loading)
    val state: StateFlow<ProfileState> = _state.asStateFlow()

    private val _content = MutableStateFlow<ProfileContentState>(ProfileContentState.Loading)
    val content: StateFlow<ProfileContentState> = _content.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            val id = authStore.auth.first().id
            if (id == null) {
                _state.value = ProfileState.Error("Не авторизован")
                return@launch
            }
            _state.value = ProfileState.Loading
            runCatching { usersApi.getUser(id) }
                .onSuccess { _state.value = ProfileState.Success(it) }
                .onFailure {
                    Log.e("Profile", "load failed", it)
                    _state.value = ProfileState.Error(it.message ?: "Ошибка загрузки")
                }
        }
    }

    fun loadWall() {
        viewModelScope.launch {
            _content.value = ProfileContentState.Loading
            try {
                _content.value = ProfileContentState.Wall(usersApi.getMyWall().map { it.toPost() })
            } catch (e: Exception) {
                Log.e("Profile", "wall load failed", e)
                _content.value = ProfileContentState.Error
            }
        }
    }

    fun loadJobs() {
        viewModelScope.launch {
            _content.value = ProfileContentState.Loading
            try {
                _content.value = ProfileContentState.Jobs(usersApi.getMyJobs())
            } catch (e: Exception) {
                Log.e("Profile", "jobs load failed", e)
                _content.value = ProfileContentState.Error
            }
        }
    }

    fun likeById(post: Post) {
        val current = (_content.value as? ProfileContentState.Wall) ?: return
        _content.value = ProfileContentState.Wall(
            current.posts.map {
                if (it.id == post.id) it.copy(likedByMe = true, likes = it.likes + 1) else it
            }
        )
        viewModelScope.launch {
            try {
                val updated = postsRepository.likeById(post.id)
                val fresh = (_content.value as? ProfileContentState.Wall) ?: return@launch
                _content.value = ProfileContentState.Wall(
                    fresh.posts.map { if (it.id == updated.id) updated else it }
                )
            } catch (e: Exception) {
                Log.e("Profile", "like failed", e)
                _content.value = current
            }
        }
    }

    fun dislikeById(post: Post) {
        val current = (_content.value as? ProfileContentState.Wall) ?: return
        _content.value = ProfileContentState.Wall(
            current.posts.map {
                if (it.id == post.id) it.copy(likedByMe = false, likes = (it.likes - 1).coerceAtLeast(0)) else it
            }
        )
        viewModelScope.launch {
            try {
                val updated = postsRepository.dislikeById(post.id)
                val fresh = (_content.value as? ProfileContentState.Wall) ?: return@launch
                _content.value = ProfileContentState.Wall(
                    fresh.posts.map { if (it.id == updated.id) updated else it }
                )
            } catch (e: Exception) {
                Log.e("Profile", "dislike failed", e)
                _content.value = current
            }
        }
    }

    fun removeById(post: Post) {
        val current = (_content.value as? ProfileContentState.Wall) ?: return
        val original = current.posts
        _content.value = ProfileContentState.Wall(original.filter { it.id != post.id })

        viewModelScope.launch {
            try {
                postsRepository.deleteById(post.id)
            } catch (e: Exception) {
                Log.e("Profile", "remove failed", e)
                _content.value = ProfileContentState.Wall(original)
            }
        }
    }

    fun removeJob(job: JobDto) {
        viewModelScope.launch {
            val current = (_content.value as? ProfileContentState.Jobs) ?: return@launch
            _content.value = ProfileContentState.Jobs(current.jobs.filter { it.id != job.id })
            try {
                usersApi.deleteJobById(job.id)
            } catch (e: Exception) {
                Log.e("Profile", "remove job failed", e)
                _content.value = current
            }
        }
    }
}