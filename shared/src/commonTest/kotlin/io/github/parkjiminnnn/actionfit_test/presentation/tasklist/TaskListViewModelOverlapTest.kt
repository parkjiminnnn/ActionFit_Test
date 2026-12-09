package io.github.parkjiminnnn.actionfit_test.presentation.tasklist

import io.github.parkjiminnnn.actionfit_test.di.AppContainer
import io.github.parkjiminnnn.actionfit_test.domain.error.DomainError
import io.github.parkjiminnnn.actionfit_test.domain.model.Page
import io.github.parkjiminnnn.actionfit_test.domain.model.Task
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskChange
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskForm
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskQuery
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskStatus
import io.github.parkjiminnnn.actionfit_test.domain.repository.TaskRepository
import io.github.parkjiminnnn.actionfit_test.domain.sampleTask
import io.github.parkjiminnnn.actionfit_test.domain.usecase.ToggleTaskStatusUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

/**
 * 목록 요청이 겹칠 때의 동작. 응답 순서를 테스트가 정해야 하므로, 요청마다 응답을 직접 보내는 Repository를 쓴다.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class TaskListViewModelOverlapTest {
    private val repository = GatedTaskRepository()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(): TaskListViewModel {
        val viewModel =
            TaskListViewModel(
                taskRepository = repository,
                authRepository = AppContainer.mock().authRepository,
                toggleTaskStatus = ToggleTaskStatusUseCase(repository),
            )
        // 첫 페이지: 할 일 20개, 다음 페이지 있음
        repository.respond(0, page(List(20) { sampleTask(id = "t_$it") }, hasNext = true))
        return viewModel
    }

    private val TaskListViewModel.loaded get() = state.value.content as TaskListContent.Loaded

    @Test
    fun 조용히_다시_받는_중에는_다음_페이지를_요청하지_않는다() =
        runTest {
            val viewModel = viewModel()

            repository.changes.emit(TaskChange.Created(sampleTask(id = "t_new")))
            viewModel.loadMore()

            assertEquals(LoadMoreState.Loading, viewModel.loaded.loadMore)
            assertEquals(listOf(1, 1), repository.requests.map { it.query.page })
        }

    @Test
    fun 다시_받는_중에_조건을_바꾸면_이전_조건의_결과는_버린다() =
        runTest {
            val viewModel = viewModel()

            repository.changes.emit(TaskChange.Created(sampleTask(id = "t_new")))
            viewModel.loadMore()
            viewModel.onStatusFilterSelect(TaskStatus.DONE)
            // 새 조건의 응답이 먼저 오고, 이전 조건의 다시 받기 응답이 늦게 온다.
            repository.respond(2, page(listOf(sampleTask(id = "t_done", status = TaskStatus.DONE)), hasNext = false))
            repository.respond(1, page(listOf(sampleTask(id = "t_stale")), hasNext = false))

            assertEquals(listOf("t_done"), viewModel.loaded.tasks.map(Task::id))
        }

    @Test
    fun 다음_페이지를_받던_중_다시_받기가_실패해도_다음_페이지를_다시_요청할_수_있다() =
        runTest {
            val viewModel = viewModel()

            viewModel.loadMore()
            repository.changes.emit(TaskChange.Created(sampleTask(id = "t_new")))
            repository.fail(2, DomainError.Network())

            assertEquals(LoadMoreState.HasMore, viewModel.loaded.loadMore)
            assertNotNull(viewModel.state.value.message)
            viewModel.loadMore()
            assertEquals(2, repository.requests.last().query.page)
        }

    private fun page(
        items: List<Task>,
        hasNext: Boolean,
    ) = Page(items = items, page = 1, total = items.size, hasNext = hasNext)
}

/** 목록 요청을 받아 두기만 하고, 테스트가 [respond]·[fail]을 부를 때 응답한다. */
private class GatedTaskRepository : TaskRepository {
    class Request(
        val query: TaskQuery,
        val response: CompletableDeferred<Page<Task>> = CompletableDeferred(),
    )

    val requests = mutableListOf<Request>()
    override val changes = MutableSharedFlow<TaskChange>(extraBufferCapacity = 16)

    fun respond(
        index: Int,
        page: Page<Task>,
    ) = requests[index].response.complete(page)

    fun fail(
        index: Int,
        error: DomainError,
    ) = requests[index].response.completeExceptionally(error)

    override suspend fun getTasks(query: TaskQuery): Page<Task> = Request(query).also { requests += it }.response.await()

    override suspend fun getTask(id: String): Task = error("not used")

    override suspend fun createTask(form: TaskForm): Task = error("not used")

    override suspend fun updateTask(
        id: String,
        form: TaskForm,
    ): Task = error("not used")

    override suspend fun changeStatus(
        id: String,
        status: TaskStatus,
    ): Task = error("not used")

    override suspend fun deleteTask(id: String) = error("not used")
}
