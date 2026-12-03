package ru.netology.nework.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import ru.netology.nework.repository.AuthRepository
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val repository: AuthRepository,
) : ViewModel() {

    val success = MutableStateFlow(false)
    val error = MutableStateFlow<String?>(null)

    fun authenticate(login: String, pass: String) {
        viewModelScope.launch {
            try {
                repository.authenticate(login = login, pass = pass)
                success.value = true
            } catch (e: Exception) {
                error.value = if (e is HttpException) {
                    "Ошибка входа (${e.code()}): проверьте логин и пароль"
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