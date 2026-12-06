package ru.netology.nework.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import ru.netology.nework.api.PostsApiService
import ru.netology.nework.data.auth.AuthStore

import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val api: PostsApiService,
    private val authStore: AuthStore,
) : ViewModel() {

    private val _state = MutableStateFlow<ProfileState>(ProfileState.Loading)
    val state: StateFlow<ProfileState> = _state

    private val _saved = MutableSharedFlow<Unit>()
    val saved: SharedFlow<Unit> = _saved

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
            runCatching { api.getUser(id) }
                .onSuccess { _state.value = ProfileState.Success(it) }
                .onFailure { _state.value = ProfileState.Error(it.message ?: "Ошибка загрузки") }
        }
    }

    fun save(name: String, job: String) {
        viewModelScope.launch {
            val id = authStore.auth.first().id ?: return@launch
            runCatching {
                api.updateUser(
                    id,
                    name.toRequestBody("text/plain".toMediaType()),
                    job.takeIf { it.isNotBlank() }?.toRequestBody("text/plain".toMediaType()),
                )
            }.onSuccess {
                _state.value = ProfileState.Success(it)
                _saved.emit(Unit)
            }
        }
    }
}