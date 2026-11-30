package ru.netology.nework.ui.posts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.netology.nework.data.dto.Post
import ru.netology.nework.repository.PostRepositoryImpl
import javax.inject.Inject
import android.util.Log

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
    private val repository: PostRepositoryImpl,
) : ViewModel() {

    private val _state = MutableStateFlow<FeedState>(FeedState.Loading)
    val state: StateFlow<FeedState> = _state.asStateFlow()

    init {
        loadPosts()
    }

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
}