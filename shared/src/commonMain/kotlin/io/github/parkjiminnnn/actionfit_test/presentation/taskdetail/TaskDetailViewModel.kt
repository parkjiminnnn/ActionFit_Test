package io.github.parkjiminnnn.actionfit_test.presentation.taskdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.parkjiminnnn.actionfit_test.domain.error.DomainError
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskChange
import io.github.parkjiminnnn.actionfit_test.domain.repository.TaskRepository
import io.github.parkjiminnnn.actionfit_test.presentation.error.toMessageResource
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * 할 일 상세 화면의 상태와 동작.
 *
 * 수정 화면에서 저장하면 변경 알림([TaskRepository.changes])으로 다시 요청하지 않고 바로 반영한다.
 */
class TaskDetailViewModel(
    private val taskId: String,
    private val taskRepository: TaskRepository,
) : ViewModel() {
    private val _state = MutableStateFlow<TaskDetailUiState>(TaskDetailUiState.Loading)
    val state: StateFlow<TaskDetailUiState> = _state.asStateFlow()

    /**
     * 삭제가 끝났다는 알림. 화면은 받으면 이전 화면으로 돌아간다.
     * 화면이 잠시 없을 때(회전 중) 보낸 알림도 잃지 않고, 한 번만 받도록 Channel을 쓴다.
     */
    private val _deleted = Channel<Unit>(Channel.BUFFERED)
    val deleted: Flow<Unit> = _deleted.receiveAsFlow()

    init {
        load()
        viewModelScope.launch {
            taskRepository.changes.collect { change ->
                if (change is TaskChange.Updated && change.task.id == taskId) {
                    _state.update { (it as? TaskDetailUiState.Loaded)?.copy(task = change.task) ?: it }
                }
            }
        }
    }

    fun retry() = load()

    fun delete() {
        val loaded = _state.value as? TaskDetailUiState.Loaded ?: return
        if (loaded.isDeleting) return
        _state.value = loaded.copy(isDeleting = true, deleteError = null)
        viewModelScope.launch {
            try {
                taskRepository.deleteTask(taskId)
                _deleted.send(Unit)
            } catch (e: DomainError.NotFound) {
                // 이미 삭제된 할 일이면 지우려던 목적은 이룬 것이므로 성공과 같이 돌아간다.
                _deleted.send(Unit)
            } catch (e: DomainError) {
                _state.value = loaded.copy(isDeleting = false, deleteError = e.toMessageResource())
            }
        }
    }

    fun onDeleteErrorShown() = _state.update { (it as? TaskDetailUiState.Loaded)?.copy(deleteError = null) ?: it }

    private fun load() {
        _state.value = TaskDetailUiState.Loading
        viewModelScope.launch {
            _state.value =
                try {
                    TaskDetailUiState.Loaded(taskRepository.getTask(taskId))
                } catch (e: DomainError.NotFound) {
                    TaskDetailUiState.NotFound
                } catch (e: DomainError) {
                    TaskDetailUiState.Error(e.toMessageResource())
                }
        }
    }
}
