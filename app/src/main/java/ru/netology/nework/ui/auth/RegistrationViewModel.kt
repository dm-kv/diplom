package ru.netology.nework.ui.auth

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import ru.netology.nework.data.MediaHelper
import ru.netology.nework.repository.AuthRepository
import javax.inject.Inject

@HiltViewModel
class RegistrationViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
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
            if (pass.isBlank() || pass.length < 7) {
                error.value = "Пароль должен быть не короче 7 символов"
                return@launch
            }
            if (pass != confirmPass) {
                error.value = "Пароли не совпадают"
                return@launch
            }

            val avatarPart = avatarUri?.let { uri ->
                val part = MediaHelper.imageToPart(context, uri, "file")
                if (part == null) {
                    error.value = "Аватар должен быть в формате JPEG или PNG, не больше 2048×2048 и 15 МБ"
                    return@launch
                }
                part
            }

            try {
                repository.register(login = login, pass = pass, name = name, avatar = avatarPart)
                success.value = true
            } catch (e: HttpException) {
                error.value = if (e.code() == 400) {
                    "Пользователь с таким логином уже зарегистрирован"
                } else {
                    "Ошибка регистрации (${e.code()}): проверьте данные"
                }
            } catch (e: Exception) {
                error.value = "Сетевая ошибка. Попробуйте позже"
            }
        }
    }

    fun resetError() {
        error.value = null
    }
}