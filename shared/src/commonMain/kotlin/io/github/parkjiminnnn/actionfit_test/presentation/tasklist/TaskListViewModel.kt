package io.github.parkjiminnnn.actionfit_test.presentation.tasklist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.parkjiminnnn.actionfit_test.domain.error.DomainError
import io.github.parkjiminnnn.actionfit_test.domain.model.Page
import io.github.parkjiminnnn.actionfit_test.domain.model.SortOrder
import io.github.parkjiminnnn.actionfit_test.domain.model.Task
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskChange
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskQuery
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskSort
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskStatus
import io.github.parkjiminnnn.actionfit_test.domain.repository.AuthRepository
import io.github.parkjiminnnn.actionfit_test.domain.repository.TaskRepository
import io.github.parkjiminnnn.actionfit_test.domain.usecase.ToggleTaskStatusUseCase
import io.github.parkjiminnnn.actionfit_test.presentation.error.toMessageResource
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * 할 일 목록 화면의 상태와 동작.
 *
 * - 조회 조건이 바뀌면 첫 페이지부터 다시 받는다.
 * - 다른 화면에서 할 일을 바꾸면([TaskRepository.changes]) 목록에 바로 반영한다.
 */
class TaskListViewModel(
    private val taskRepository: TaskRepository,
    private val authRepository: AuthRepository,
    private val toggleTaskStatus: ToggleTaskStatusUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(TaskListUiState())
    val state: StateFlow<TaskListUiState> = _state.asStateFlow()

    /** 마지막으로 받은 페이지의 조회 조건. 다음 페이지는 여기서 한 페이지 올려 요청한다. */
    private var lastQuery = TaskQuery()

    /** 진행 중인 목록 요청. 조건이 바뀌면 이전 요청의 결과가 새 결과를 덮어쓰지 않도록 취소한다. */
    private var loadJob: Job? = null

    init {
        loadFirstPage()
        viewModelScope.launch { taskRepository.changes.collect(::applyChange) }
    }

    fun onStatusFilterSelect(status: TaskStatus?) = updateFilter { it.copy(status = status) }

    fun onSortSelect(sort: TaskSort) = updateFilter { it.copy(sort = sort) }

    fun onOrderSelect(order: SortOrder) = updateFilter { it.copy(order = order) }

    fun retry() = loadFirstPage()

    /** 목록 끝에 닿았을 때. 다음 페이지가 있고 요청 중이 아닐 때만 요청한다. */
    fun loadMore() {
        val content = _state.value.content as? TaskListContent.Loaded ?: return
        if (content.loadMore == LoadMoreState.HasMore) loadNextPage()
    }

    /** 다음 페이지 실패 후 재시도 버튼. 실패는 자동으로 다시 요청하지 않는다. */
    fun retryLoadMore() {
        val content = _state.value.content as? TaskListContent.Loaded ?: return
        if (content.loadMore is LoadMoreState.Error) loadNextPage()
    }

    /** 상태 칩을 눌러 다음 상태로 바꾼다. 결과는 변경 알림으로 목록에 반영된다. */
    fun onTaskStatusClick(task: Task) {
        viewModelScope.launch {
            try {
                toggleTaskStatus(task)
            } catch (e: DomainError) {
                _state.update { it.copy(message = e.toMessageResource()) }
            }
        }
    }

    fun onMessageShown() = _state.update { it.copy(message = null) }

    /** 화면 이동은 로그인 여부를 보고 한 곳에서 정하므로, 여기서는 토큰만 지운다. */
    fun logout() {
        viewModelScope.launch { authRepository.logout() }
    }

    private fun updateFilter(transform: (TaskFilter) -> TaskFilter) {
        val filter = transform(_state.value.filter)
        if (filter == _state.value.filter) return
        _state.update { it.copy(filter = filter) }
        loadFirstPage()
    }

    /** 첫 페이지부터 받는다. 받는 동안 화면 전체를 로딩으로, 실패하면 화면 전체를 에러로 보여준다. */
    private fun loadFirstPage() {
        _state.update { it.copy(content = TaskListContent.Loading) }
        requestFirstPage(
            onError = { e -> _state.update { it.copy(content = TaskListContent.Error(e.toMessageResource())) } },
        )
    }

    /**
     * 다른 화면에서 할 일이 바뀐 뒤 첫 페이지부터 조용히 다시 받는다.
     * 받는 동안 지금 목록을 그대로 보여주고, 실패하면 목록은 두고 스낵바로만 알린다.
     */
    private fun reloadFirstPage() {
        val loadMoreBefore = (_state.value.content as? TaskListContent.Loaded)?.loadMore
        // 받는 동안 맨 아래를 로딩으로 두어 다음 페이지 요청이 겹치지 않게 한다. 진행 중인 요청은 [loadJob] 하나만 기억하므로,
        // 겹치면 이 요청을 잊어버려 조건을 바꿔도 취소되지 않고 이전 조건의 목록이 나중에 화면을 덮어쓴다.
        // 다 받으면 새 첫 페이지의 상태로 바뀌므로, 목록 끝에 있었다면 화면이 그때 다음 페이지를 요청한다.
        updateLoaded { it.copy(loadMore = LoadMoreState.Loading) }
        requestFirstPage(
            onError = { e ->
                _state.update { it.copy(message = e.toMessageResource()) }
                restoreLoadMore(loadMoreBefore)
            },
        )
    }

    /** 진행 중인 목록 요청을 취소하고 지금 조건의 첫 페이지를 요청한다. 받으면 목록을 바꾸고, 실패하면 [onError]에 맡긴다. */
    private fun requestFirstPage(onError: (DomainError) -> Unit) {
        loadJob?.cancel()
        val query = _state.value.filter.toQuery()
        loadJob =
            viewModelScope.launch {
                try {
                    val page = taskRepository.getTasks(query)
                    lastQuery = query
                    _state.update { it.copy(content = page.toContent()) }
                } catch (e: DomainError) {
                    onError(e)
                }
            }
    }

    /**
     * 조용히 다시 받기가 실패했을 때 맨 아래를 다시 받기 전 상태로 돌린다.
     * 받던 다음 페이지(Loading)를 다시 받기가 취소했다면, 로딩에 멈추지 않도록 다시 요청할 수 있게(HasMore) 한다.
     */
    private fun restoreLoadMore(before: LoadMoreState?) {
        val restored = if (before == LoadMoreState.Loading) LoadMoreState.HasMore else before ?: return
        updateLoaded { it.copy(loadMore = restored) }
    }

    private fun loadNextPage() {
        val query = lastQuery.nextPage()
        updateLoaded { it.copy(loadMore = LoadMoreState.Loading) }
        loadJob =
            viewModelScope.launch {
                try {
                    val page = taskRepository.getTasks(query)
                    lastQuery = query
                    updateLoaded {
                        // 앞 페이지를 받은 뒤 할 일이 추가·삭제되면 페이지 경계가 밀려 같은 할 일이 다시 올 수 있다.
                        it.copy(tasks = (it.tasks + page.items).distinctBy(Task::id), loadMore = page.loadMoreState())
                    }
                } catch (e: DomainError) {
                    updateLoaded { it.copy(loadMore = LoadMoreState.Error(e.toMessageResource())) }
                }
            }
    }

    /** 다른 화면에서 바뀐 할 일을 목록에 반영한다. */
    private fun applyChange(change: TaskChange) {
        when (val content = _state.value.content) {
            is TaskListContent.Loaded -> applyChangeToList(content.tasks, change)
            TaskListContent.Empty -> if (entersList(change)) reloadFirstPage()
            // 로딩·에러 중이면 진행 중인 요청이나 재시도 결과를 따른다.
            TaskListContent.Loading, is TaskListContent.Error -> Unit
        }
    }

    /**
     * 받은 목록에 반영한다. 같은 자리에 그대로 있는 수정만 바로 바꾸고, 나머지는 첫 페이지부터 다시 받는다.
     *
     * 추가·삭제되거나, 필터에서 빠지거나, 정렬 위치가 바뀌면 서버의 페이지 경계가 밀린다. 받은 목록만 고치면
     * 다음 페이지에서 할 일 하나를 건너뛰게 되고, 새로 들어갈 자리도 서버만 안다.
     */
    private fun applyChangeToList(
        tasks: List<Task>,
        change: TaskChange,
    ) {
        if (change is TaskChange.Updated && keepsPosition(tasks, change.task)) {
            replaceTask(change.task)
        } else {
            reloadFirstPage()
        }
    }

    /** 빈 목록에 들어올 할 일인지. 추가됐거나 수정되어 지금 상태 필터에 맞게 된 할 일이다. */
    private fun entersList(change: TaskChange): Boolean =
        when (change) {
            is TaskChange.Created -> matchesFilter(change.task)
            is TaskChange.Updated -> matchesFilter(change.task)
            is TaskChange.Deleted -> false
        }

    private fun replaceTask(task: Task) = updateLoaded { loaded -> loaded.copy(tasks = loaded.tasks.map { if (it.id == task.id) task else it }) }

    /**
     * 수정된 할 일이 받은 목록의 같은 자리에 그대로 있는지.
     *
     * 목록에 있고, 상태 필터에 여전히 맞고, 지금 정렬 기준인 값이 바뀌지 않았어야 한다.
     * 정렬 기준이 같은 할 일끼리는 서버가 생성일·id로 순서를 정하므로, 정렬 기준 값만 같으면 자리가 바뀌지 않는다.
     */
    private fun keepsPosition(
        tasks: List<Task>,
        updated: Task,
    ): Boolean {
        val before = tasks.find { it.id == updated.id } ?: return false
        if (!matchesFilter(updated)) return false
        return when (_state.value.filter.sort) {
            TaskSort.CREATED_AT -> true
            TaskSort.DUE_DATE -> before.dueDate == updated.dueDate
            TaskSort.PRIORITY -> before.priority == updated.priority
        }
    }

    /** 지금 상태 필터에 맞는지. 전체(null)면 항상 맞는다. */
    private fun matchesFilter(task: Task): Boolean = _state.value.filter.status.let { it == null || task.status == it }

    private fun updateLoaded(transform: (TaskListContent.Loaded) -> TaskListContent.Loaded) =
        _state.update { state ->
            val content = state.content as? TaskListContent.Loaded ?: return@update state
            state.copy(content = transform(content))
        }

    private fun TaskFilter.toQuery() = TaskQuery(status = status, sort = sort, order = order)

    private fun Page<Task>.toContent(): TaskListContent =
        if (items.isEmpty()) TaskListContent.Empty else TaskListContent.Loaded(items, loadMoreState())

    private fun Page<Task>.loadMoreState(): LoadMoreState = if (hasNext) LoadMoreState.HasMore else LoadMoreState.End
}
