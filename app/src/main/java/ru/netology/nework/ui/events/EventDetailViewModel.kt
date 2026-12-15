package ru.netology.nework.ui.events

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.netology.nework.api.UsersApiService
import ru.netology.nework.data.dto.Event
import ru.netology.nework.repository.EventRepository
import javax.inject.Inject

@HiltViewModel
class EventDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: EventRepository,
    private val usersApi: UsersApiService,
) : ViewModel() {

    private val eventId: Long = savedStateHandle.get<Long>("eventId") ?: 0L

    private val _event = MutableStateFlow<Event?>(null)
    val event: StateFlow<Event?> = _event.asStateFlow()

    private val _speakerNames = MutableStateFlow<List<String>>(emptyList())
    val speakerNames: StateFlow<List<String>> = _speakerNames.asStateFlow()

    private val _loading = MutableStateFlow(true)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _error = MutableStateFlow(false)
    val error: StateFlow<Boolean> = _error.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                val loaded = repository.getEventById(eventId)
                _event.value = loaded

                // Имена спикеров грузим отдельно — в Event их нет
                val names = loaded.speakerIds.mapNotNull { id ->
                    runCatching { usersApi.getUser(id).name }
                        .onFailure { Log.e("EventDetail", "user $id load failed", it) }
                        .getOrNull()
                }
                _speakerNames.value = names
            } catch (e: Exception) {
                Log.e("EventDetail", "load failed", e)
                _error.value = true
            } finally {
                _loading.value = false
            }
        }
    }
}