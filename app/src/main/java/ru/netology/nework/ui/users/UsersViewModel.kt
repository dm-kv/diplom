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
import ru.netology.nework.data.dto.UserDto
import javax.inject.Inject

sealed interface UsersState {
    data object Loading : UsersState
    data class Success(val users: List<UserDto>) : UsersState
    data object Error : UsersState
}

@HiltViewModel
class UsersViewModel @Inject constructor(
    private val usersApi: UsersApiService,
) : ViewModel() {

    private val _state = MutableStateFlow<UsersState>(UsersState.Loading)
    val state: StateFlow<UsersState> = _state.asStateFlow()

    fun loadUsers() {
        viewModelScope.launch {
            _state.value = UsersState.Loading
            try {
                _state.value = UsersState.Success(usersApi.getUsers())
            } catch (e: Exception) {
                Log.e("Users", "load failed", e)
                _state.value = UsersState.Error
            }
        }
    }
}