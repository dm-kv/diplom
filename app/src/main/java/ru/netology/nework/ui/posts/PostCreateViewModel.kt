package ru.netology.nework.ui.posts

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
import ru.netology.nework.data.MediaHelper
import ru.netology.nework.data.dto.Attachment
import ru.netology.nework.data.dto.AttachmentDto
import ru.netology.nework.data.dto.Post
import ru.netology.nework.repository.PostRepository

sealed interface PostCreateState {
    data object Idle : PostCreateState
    data object Loading : PostCreateState
    data object Success : PostCreateState
    data object Error : PostCreateState
}

@HiltViewModel
class PostCreateViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: PostRepository,
) : ViewModel() {

    val content = MutableStateFlow("")
    val link = MutableStateFlow("")
    val attachment = MutableStateFlow<Uri?>(null)

    var editingId: Long? = null
        private set

    private var editingAuthorId: Long = 0L
    private var editingAuthor: String = ""
    private var editingPublished: String = ""
    private var editingAttachmentUrl: String? = null

    private val _state = MutableStateFlow<PostCreateState>(PostCreateState.Idle)
    val state: StateFlow<PostCreateState> = _state.asStateFlow()

    fun loadForEdit(
        postId: Long,
        authorId: Long,
        author: String,
        published: String,
        contentValue: String,
        linkValue: String?,
        attachmentUrl: String?,
    ) {
        editingId = postId
        editingAuthorId = authorId
        editingAuthor = author
        editingPublished = published
        editingAttachmentUrl = attachmentUrl
        content.value = contentValue
        link.value = linkValue ?: ""
    }

    fun save() {
        val contentValue = content.value
        if (contentValue.isBlank()) return

        viewModelScope.launch {
            _state.value = PostCreateState.Loading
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

                val post = Post(
                    id = if (editing) editingId!! else 0L,
                    authorId = if (editing) editingAuthorId else 0L,
                    author = if (editing) editingAuthor else "",
                    authorJob = null,
                    authorAvatar = null,
                    published = if (editing) editingPublished else "",
                    content = contentValue,
                    likedByMe = false,
                    likes = 0,
                    link = link.value.takeIf { it.isNotBlank() },
                    attachment = attachmentDto?.let { Attachment(url = it.url, type = it.type) },
                )
                repository.save(post)
                _state.value = PostCreateState.Success
            } catch (e: Exception) {
                Log.e("PostCreate", "save failed", e)
                _state.value = PostCreateState.Error
            }
        }
    }
}