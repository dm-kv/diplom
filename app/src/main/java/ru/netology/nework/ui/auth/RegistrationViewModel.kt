package ru.netology.nework.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import ru.netology.nework.repository.AuthRepository
import javax.inject.Inject
import android.net.Uri

@HiltViewModel
class RegistrationViewModel @Inject constructor(
    private val repository: AuthRepository,
) : ViewModel() {

    val success = MutableStateFlow(false)
    val error = MutableStateFlow<String?>(null)
    private var avatarUri: Uri? = null

    fun setAvatarUri(uri: Uri) {
        avatarUri = uri
    }

    fun register(
        name: String,
        login: String,
        pass: String,
        confirmPass: String,
    ) {
        viewModelScope.launch {
            if (name.isBlank()) {
                error.value = "Имя не может быть пустым"
                return@launch
            }
            if (login.isBlank()) {
                error.value = "Логин не может быть пустым"
                return@launch
            }
            if (pass.isBlank() || pass.length < 6) {
                error.value = "Пароль должен быть не короче 6 символов"
                return@launch
            }
            if (pass != confirmPass) {
                error.value = "Пароли не совпадают"
                return@launch
            }

            try {
                repository.register(login = login, pass = pass, name = name)
                success.value = true
            } catch (e: Exception) {
                error.value = if (e is HttpException) {
                    "Ошибка регистрации (${e.code()}): проверьте данные"
                } else {
                    "Сетевая ошибка. Попробуйте позже"
                }
            }
        }
    }

    fun resetError() {
        error.value = null
    }
}