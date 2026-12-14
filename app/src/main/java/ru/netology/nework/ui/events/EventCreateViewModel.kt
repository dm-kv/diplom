package ru.netology.nework.ui.events

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.netology.nework.api.UsersApiService
import ru.netology.nework.data.MediaHelper
import ru.netology.nework.data.dto.Attachment
import ru.netology.nework.data.dto.AttachmentDto
import ru.netology.nework.data.dto.Event
import ru.netology.nework.data.dto.UserDto
import ru.netology.nework.repository.EventRepository
import java.time.Instant

sealed interface EventCreateState {
    data object Idle : EventCreateState
    data object Loading : EventCreateState
    data object Success : EventCreateState
    data object Error : EventCreateState
}

@HiltViewModel
class EventCreateViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: EventRepository,
    private val usersApi: UsersApiService,
) : ViewModel() {

    val content = MutableStateFlow("")
    val link = MutableStateFlow("")
    val type = MutableStateFlow("ONLINE")
    val datetime = MutableStateFlow<Instant?>(null)
    val attachment = MutableStateFlow<Uri?>(null)
    val users = MutableStateFlow<List<UserDto>>(emptyList())
    val selectedSpeakerIds = MutableStateFlow<List<Long>>(emptyList())

    init {
        loadUsers()
    }

    var editingId: Long? = null
        private set

    private var editingAuthorId: Long = 0L
    private var editingAuthor: String = ""
    private var editingPublished: String = ""
    private var editingAttachmentUrl: String? = null

    private val _state = MutableStateFlow<EventCreateState>(EventCreateState.Idle)
    val state: StateFlow<EventCreateState> = _state.asStateFlow()

    private fun loadUsers() {
        viewModelScope.launch {
            try {
                users.value = usersApi.getUsers()
            } catch (e: Exception) {
                Log.e("EventCreate", "users load failed", e)
            }
        }
    }

    fun setSpeakers(ids: List<Long>) {
        selectedSpeakerIds.value = ids
    }

    fun loadForEdit(
        eventId: Long,
        authorId: Long,
        author: String,
        published: String,
        contentValue: String,
        linkValue: String?,
        datetimeValue: String,
        typeValue: String,
        attachmentUrl: String?,
        speakerIds: List<Long>,
    ) {
        editingId = eventId
        editingAuthorId = authorId
        editingAuthor = author
        editingPublished = published
        editingAttachmentUrl = attachmentUrl
        content.value = contentValue
        link.value = linkValue ?: ""
        datetime.value = runCatching { Instant.parse(datetimeValue) }.getOrNull()
        type.value = typeValue
        selectedSpeakerIds.value = speakerIds
    }

    fun save() {
        val contentValue = content.value
        val datetimeValue = datetime.value
        if (contentValue.isBlank()) return
        if (datetimeValue == null) return

        viewModelScope.launch {
            _state.value = EventCreateState.Loading
            try {
                val attachmentDto = when {
                    attachment.value != null -> {
                        val part = MediaHelper.attachmentToPart(context, attachment.value!!, "file")
                            ?: throw IllegalStateException("Файл не читается или превышает 15 МБ")
                        val uploaded = repository.uploadMedia(part)
                        AttachmentDto(url = uploaded.url, type = "IMAGE")
                    }
                    editingAttachmentUrl != null ->
                        AttachmentDto(url = editingAttachmentUrl!!, type = "IMAGE")
                    else -> null
                }

                val editing = editingId != null
                val event = Event(
                    id = if (editing) editingId!! else 0L,
                    authorId = if (editing) editingAuthorId else 0L,
                    author = if (editing) editingAuthor else "",
                    authorJob = null,
                    authorAvatar = null,
                    published = if (editing) editingPublished else Instant.now().toString(),
                    content = contentValue,
                    datetime = datetimeValue.toString(),
                    type = type.value,
                    likedByMe = false,
                    likes = 0,
                    participatedByMe = false,
                    participants = 0,
                    link = link.value.takeIf { it.isNotBlank() },
                    speakerIds = selectedSpeakerIds.value,   // <-- добавить вот эту строку
                    attachment = attachmentDto?.let { Attachment(url = it.url, type = it.type) },
                )
                repository.save(event)
                _state.value = EventCreateState.Success
            } catch (e: Exception) {
                Log.e("EventCreate", "save failed", e)
                _state.value = EventCreateState.Error
            }
        }
    }
}