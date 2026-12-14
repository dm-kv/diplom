package ru.netology.nework.ui.jobs

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.netology.nework.api.UsersApiService
import ru.netology.nework.data.dto.JobDto
import javax.inject.Inject

@HiltViewModel
class JobCreateViewModel @Inject constructor(
    private val usersApi: UsersApiService,
) : ViewModel() {

    private val _job = MutableStateFlow<JobDto?>(null)
    val job: StateFlow<JobDto?> = _job.asStateFlow()

    private val _saved = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val saved: SharedFlow<Unit> = _saved

    fun loadJob(jobId: Long) {
        viewModelScope.launch {
            try {
                _job.value = usersApi.getMyJobs().firstOrNull { it.id == jobId }
            } catch (e: Exception) {
                Log.e("JobCreate", "load job failed", e)
            }
        }
    }

    fun save(name: String, position: String, link: String, start: String?, finish: String?) {
        if (name.isBlank() || position.isBlank() || start.isNullOrBlank()) return

        val editingId = _job.value?.id ?: 0L
        val dto = JobDto(
            id = 0L,
            name = name,
            position = position,
            link = link.ifBlank { null },
            start = start,
            finish = finish,
        )

        viewModelScope.launch {
            try {
                if (editingId != 0L) {
                    usersApi.deleteJobById(editingId)
                }
                usersApi.saveJob(dto)
                _saved.tryEmit(Unit)
            } catch (e: Exception) {
                Log.e("JobCreate", "save failed", e)
            }
        }
    }
}