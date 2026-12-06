package ru.netology.nework.ui.profile

import ru.netology.nework.data.dto.UserDto

sealed interface ProfileState {
    data object Loading : ProfileState
    data class Success(val user: UserDto) : ProfileState
    data class Error(val message: String) : ProfileState
}