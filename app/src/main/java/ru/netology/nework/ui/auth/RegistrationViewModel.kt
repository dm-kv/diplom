package ru.netology.nework.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import ru.netology.nework.api.UsersApiService
import ru.netology.nework.data.auth.AuthStore
import javax.inject.Inject

@HiltViewModel
class RegistrationViewModel @Inject constructor(
    private val api: UsersApiService,
    private val auth: AuthStore,
) : ViewModel() {

    val success = MutableStateFlow(false)
    val error = MutableStateFlow<String?>(null)

    fun register(name: String, login: String, pass: String) {
        viewModelScope.launch {
            try {
                val mediaType = "text/plain".toMediaType()
                val token = api.register(
                    login = login.toRequestBody(mediaType),
                    pass = pass.toRequestBody(mediaType),
                    name = name.toRequestBody(mediaType),
                    file = null,
                )
                auth.token = token.token
                auth.id = token.id
                success.value = true
            } catch (e: Exception) {
                error.value = if (e is retrofit2.HttpException && e.code() == 403) {
                    "Пользователь с таким логином уже зарегистрирован"
                } else {
                    "Ошибка сети. Попробуйте ещё раз"
                }
            }
        }
    }
}