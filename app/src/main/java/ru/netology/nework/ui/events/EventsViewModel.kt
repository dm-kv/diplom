package ru.netology.nework.ui.events

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.netology.nework.data.dto.Event
import ru.netology.nework.repository.EventRepository
import javax.inject.Inject

data class EventsFeedModel(
    val events: List<Event> = emptyList(),
    val empty: Boolean = false,
)

sealed interface EventsFeedState {
    data object Loading : EventsFeedState
    data class Success(val data: EventsFeedModel) : EventsFeedState
    data object Error : EventsFeedState
}

@HiltViewModel
class EventsViewModel @Inject constructor(
    private val repository: EventRepository,
) : ViewModel() {

    private val _state = MutableStateFlow<EventsFeedState>(EventsFeedState.Loading)
    val state: StateFlow<EventsFeedState> = _state.asStateFlow()

    fun loadEvents() {
        viewModelScope.launch {
            _state.value = EventsFeedState.Loading
            try {
                val events = repository.getLatest()
                _state.value = EventsFeedState.Success(EventsFeedModel(events, events.isEmpty()))
            } catch (e: Exception) {
                Log.e("Events", "load failed", e)
                _state.value = EventsFeedState.Error
            }
        }
    }

    fun likeById(event: Event) {
        viewModelScope.launch {
            val current = (_state.value as? EventsFeedState.Success)?.data ?: return@launch
            _state.value = EventsFeedState.Success(
                current.copy(
                    events = current.events.map {
                        if (it.id == event.id) it.copy(likedByMe = true, likes = it.likes + 1) else it
                    }
                )
            )
            try {
                val updated = repository.likeById(event.id)
                val fresh = (_state.value as? EventsFeedState.Success)?.data ?: return@launch
                _state.value = EventsFeedState.Success(
                    fresh.copy(
                        events = fresh.events.map { if (it.id == updated.id) updated else it }
                    )
                )
            } catch (e: Exception) {
                Log.e("Events", "like failed", e)
                _state.value = EventsFeedState.Success(
                    current.copy(events = current.events.map { if (it.id == event.id) event else it })
                )
            }
        }
    }

    fun dislikeById(event: Event) {
        viewModelScope.launch {
            val current = (_state.value as? EventsFeedState.Success)?.data ?: return@launch
            _state.value = EventsFeedState.Success(
                current.copy(
                    events = current.events.map {
                        if (it.id == event.id) it.copy(likedByMe = false, likes = (it.likes - 1).coerceAtLeast(0)) else it
                    }
                )
            )
            try {
                val updated = repository.dislikeById(event.id)
                val fresh = (_state.value as? EventsFeedState.Success)?.data ?: return@launch
                _state.value = EventsFeedState.Success(
                    fresh.copy(
                        events = fresh.events.map { if (it.id == updated.id) updated else it }
                    )
                )
            } catch (e: Exception) {
                Log.e("Events", "dislike failed", e)
                _state.value = EventsFeedState.Success(
                    current.copy(events = current.events.map { if (it.id == event.id) event else it })
                )
            }
        }
    }

    fun removeById(event: Event) {
        val current = (_state.value as? EventsFeedState.Success)?.data ?: return
        val original = current.events
        _state.value = EventsFeedState.Success(
            current.copy(events = original.filter { it.id != event.id })
        )

        viewModelScope.launch {
            try {
                repository.deleteById(event.id)
            } catch (e: Exception) {
                Log.e("Events", "remove failed", e)
                _state.value = EventsFeedState.Success(
                    current.copy(events = original)
                )
            }
        }
    }
}