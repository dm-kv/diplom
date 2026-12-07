package ru.netology.nework.ui.profile

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import retrofit2.HttpException
import ru.netology.nework.api.PostsApiService
import ru.netology.nework.data.MediaHelper
import ru.netology.nework.data.auth.AuthStore
import ru.netology.nework.repository.AuthRepository
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val authRepository: AuthRepository,
    private val postsApi: PostsApiService,
    private val authStore: AuthStore,
) : ViewModel() {

    private val _state = MutableStateFlow<ProfileState>(ProfileState.Loading)
    val state: StateFlow<ProfileState> = _state

    private val _saved = MutableSharedFlow<Unit>()
    val saved: SharedFlow<Unit> = _saved

    private val _error = MutableSharedFlow<String?>()
    val error: SharedFlow<String?> = _error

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
            runCatching { postsApi.getUser(id) }
                .onSuccess { _state.value = ProfileState.Success(it) }
                .onFailure {
                    _state.value = ProfileState.Error(it.message ?: "Ошибка загрузки")
                }
        }
    }

    fun save(name: String, job: String) {
        viewModelScope.launch {
            if (name.isBlank()) {
                _error.emit("Имя не может быть пустым")
                return@launch
            }
            val updated = apiCall {
                authRepository.updateProfile(
                    name = name,
                    job = job.takeIf { it.isNotBlank() },
                    avatar = null,
                )
            } ?: return@launch
            _saved.emit(Unit)
            load()
        }
    }

    fun updateAvatar(uri: Uri) {
        viewModelScope.launch {
            val current = (_state.value as? ProfileState.Success)?.user
            val part = MediaHelper.imageToPart(context, uri, "file")
            if (part == null) {
                _error.emit("Аватар должен быть в формате JPEG или PNG, не больше 2048×2048 и 15 МБ")
                return@launch
            }
            apiCall {
                authRepository.updateProfile(
                    name = current?.name.orEmpty(),
                    job = current?.job,
                    avatar = part,
                )
            } ?: return@launch
            load()
        }
    }

    fun resetError() {
        viewModelScope.launch { _error.emit(null) }
    }

    private suspend fun <T> apiCall(block: suspend () -> T): T? = try {
        block()
    } catch (e: HttpException) {
        _error.emit("Ошибка сервера (${e.code()}). Проверьте данные")
        null
    } catch (e: Exception) {
        _error.emit("Сетевая ошибка. Попробуйте позже")
        null
    }
}