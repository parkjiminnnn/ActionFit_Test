package io.github.parkjiminnnn.actionfit_test.presentation.taskform

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.parkjiminnnn.actionfit_test.domain.error.DomainError
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskForm
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskPriority
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskStatus
import io.github.parkjiminnnn.actionfit_test.domain.repository.TaskRepository
import io.github.parkjiminnnn.actionfit_test.domain.usecase.SaveTaskUseCase
import io.github.parkjiminnnn.actionfit_test.domain.validation.TaskValidator
import io.github.parkjiminnnn.actionfit_test.presentation.error.toMessageResource
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

/**
 * 할 일 생성·수정 화면의 상태와 동작.
 *
 * 검증 에러는 저장을 한 번 누르기 전까지는 보여주지 않는다. 입력을 시작하자마자 에러가 뜨지 않게 하기 위함이다.
 * 저장을 누른 뒤부터는 입력이 바뀔 때마다 다시 검사해, 고친 칸의 에러가 바로 사라지게 한다.
 *
 * @param taskId null이면 생성, 있으면 그 할 일을 불러와 수정한다.
 */
class TaskFormViewModel(
    private val taskId: String?,
    private val taskRepository: TaskRepository,
    private val saveTask: SaveTaskUseCase,
) : ViewModel() {
    private val _state =
        MutableStateFlow(
            TaskFormUiState(
                isEdit = taskId != null,
                content = if (taskId == null) TaskFormContent.Editing(TaskForm(title = "")) else TaskFormContent.Loading,
            ),
        )
    val state: StateFlow<TaskFormUiState> = _state.asStateFlow()

    /** 저장이 끝났다는 알림. 화면은 받으면 이전 화면으로 돌아간다. 회전 중에 보내도 잃지 않고 한 번만 받는다. */
    private val _saved = Channel<Unit>(Channel.BUFFERED)
    val saved: Flow<Unit> = _saved.receiveAsFlow()

    /** 저장을 한 번이라도 눌렀는지. 이후로는 입력이 바뀔 때마다 검증한다. */
    private var submitted = false

    init {
        if (taskId != null) load(taskId)
    }

    fun retry() {
        if (taskId != null) load(taskId)
    }

    fun onTitleChange(title: String) = updateForm { it.copy(title = title) }

    fun onDescriptionChange(description: String) = updateForm { it.copy(description = description) }

    fun onStatusSelect(status: TaskStatus) = updateForm { it.copy(status = status) }

    fun onPrioritySelect(priority: TaskPriority) = updateForm { it.copy(priority = priority) }

    fun onDueDateChange(dueDate: LocalDate?) = updateForm { it.copy(dueDate = dueDate) }

    /** 검증은 [SaveTaskUseCase]가 한다. 실패하면 요청을 보내지 않고 [DomainError.Validation]을 던진다. */
    fun save() {
        val editing = editing() ?: return
        if (editing.isSaving) return
        submitted = true
        updateEditing { it.copy(isSaving = true, saveError = null) }
        viewModelScope.launch {
            try {
                saveTask(taskId, editing.form)
                _saved.send(Unit)
            } catch (e: DomainError.Validation) {
                // 칸별 에러가 없으면(서버가 형식이 다른 검증 실패를 보낸 경우) 칸 아래 대신 스낵바로 알린다.
                val saveError = if (e.fields.isEmpty()) e.toMessageResource() else null
                updateEditing { it.copy(isSaving = false, fieldErrors = e.fields, saveError = saveError) }
            } catch (e: DomainError) {
                updateEditing { it.copy(isSaving = false, saveError = e.toMessageResource()) }
            }
        }
    }

    fun onSaveErrorShown() = updateEditing { it.copy(saveError = null) }

    private fun load(taskId: String) {
        _state.update { it.copy(content = TaskFormContent.Loading) }
        viewModelScope.launch {
            val content =
                try {
                    TaskFormContent.Editing(TaskForm.from(taskRepository.getTask(taskId)))
                } catch (e: DomainError.NotFound) {
                    TaskFormContent.NotFound
                } catch (e: DomainError) {
                    TaskFormContent.Error(e.toMessageResource())
                }
            _state.update { it.copy(content = content) }
        }
    }

    /** 저장 중에는 입력을 받지 않는다(화면도 입력 칸을 막는다). */
    private fun updateForm(transform: (TaskForm) -> TaskForm) =
        updateEditing { editing ->
            if (editing.isSaving) return@updateEditing editing
            val form = transform(editing.form)
            val fieldErrors = if (submitted) TaskValidator.validate(form.normalized()) else editing.fieldErrors
            editing.copy(form = form, fieldErrors = fieldErrors)
        }

    private fun editing(): TaskFormContent.Editing? = _state.value.content as? TaskFormContent.Editing

    private fun updateEditing(transform: (TaskFormContent.Editing) -> TaskFormContent.Editing) =
        _state.update { state ->
            val editing = state.content as? TaskFormContent.Editing ?: return@update state
            state.copy(content = transform(editing))
        }
}
