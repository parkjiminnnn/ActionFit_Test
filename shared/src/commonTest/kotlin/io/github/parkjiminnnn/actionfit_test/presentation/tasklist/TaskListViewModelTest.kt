package io.github.parkjiminnnn.actionfit_test.presentation.tasklist

import io.github.parkjiminnnn.actionfit_test.di.AppContainer
import io.github.parkjiminnnn.actionfit_test.domain.model.SortOrder
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskForm
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskQuery
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskSort
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskStatus
import io.github.parkjiminnnn.actionfit_test.domain.usecase.ToggleTaskStatusUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** 앱 내장 Mock 서버에 user1(할 일 31개)로 로그인한 상태에서 목록 동작을 확인한다. */
@OptIn(ExperimentalCoroutinesApi::class)
class TaskListViewModelTest {
    private val container = AppContainer.mock()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private suspend fun TestScope.loggedInViewModel(): TaskListViewModel {
        container.authRepository.login("user1@actionfit.test", "password1")
        return TaskListViewModel(
            taskRepository = container.taskRepository,
            authRepository = container.authRepository,
            toggleTaskStatus = ToggleTaskStatusUseCase(container.taskRepository),
        )
    }

    private suspend fun TaskListViewModel.loaded(predicate: (TaskListContent.Loaded) -> Boolean = { true }): TaskListContent.Loaded =
        state.first { (it.content as? TaskListContent.Loaded)?.let(predicate) == true }.content as TaskListContent.Loaded

    @Test
    fun 첫_페이지를_받고_끝에_닿으면_다음_페이지를_이어_붙인다() =
        runTest {
            val viewModel = loggedInViewModel()

            assertEquals(20, viewModel.loaded().tasks.size)
            viewModel.loadMore()
            val all = viewModel.loaded { it.loadMore == LoadMoreState.End }

            assertEquals(31, all.tasks.size)
        }

    @Test
    fun 상태_필터를_바꾸면_그_상태만_다시_받는다() =
        runTest {
            val viewModel = loggedInViewModel()
            viewModel.loaded()

            viewModel.onStatusFilterSelect(TaskStatus.DONE)
            val done = viewModel.loaded { list -> list.tasks.all { it.status == TaskStatus.DONE } }

            assertTrue(done.tasks.isNotEmpty())
        }

    @Test
    fun 상태_칩을_누르면_같은_자리에서_다음_상태로_바뀐다() =
        runTest {
            val viewModel = loggedInViewModel()
            val first = viewModel.loaded().tasks.first()

            viewModel.onTaskStatusClick(first)
            val updated = viewModel.loaded { it.tasks.first().status == first.status.next() }

            assertEquals(first.id, updated.tasks.first().id)
        }

    @Test
    fun 필터에_맞지_않게_바뀐_할_일은_목록에서_빠진다() =
        runTest {
            val viewModel = loggedInViewModel()
            viewModel.onStatusFilterSelect(TaskStatus.TODO)
            val todo = viewModel.loaded { list -> list.tasks.all { it.status == TaskStatus.TODO } }.tasks.first()

            viewModel.onTaskStatusClick(todo)
            val after = viewModel.loaded { list -> list.tasks.none { it.id == todo.id } }

            assertTrue(after.tasks.all { it.status == TaskStatus.TODO })
        }

    @Test
    fun 정렬_기준인_값이_그대로면_같은_자리에서_바뀐다() =
        runTest {
            val viewModel = loggedInViewModel().sortedByDueDate()
            val first = viewModel.loaded().tasks.first()

            viewModel.onTaskStatusClick(first)
            val updated = viewModel.loaded { it.tasks.first().status == first.status.next() }

            assertEquals(first.id, updated.tasks.first().id)
        }

    @Test
    fun 정렬_기준인_값을_바꾸면_첫_페이지부터_다시_받아_서버_순서를_따른다() =
        runTest {
            val viewModel = loggedInViewModel().sortedByDueDate()
            val first = viewModel.loaded().tasks.first()

            // 마감일을 가장 늦게 바꾸면 서버 순서에서는 첫 페이지 밖으로 밀려난다.
            container.taskRepository.updateTask(first.id, TaskForm.from(first).copy(dueDate = LocalDate(2027, 12, 31)))
            val after = viewModel.loaded { list -> list.tasks.none { it.id == first.id } }

            val serverFirstPage = container.taskRepository.getTasks(TaskQuery(sort = TaskSort.DUE_DATE, order = SortOrder.ASC))
            assertEquals(serverFirstPage.items.map { it.id }, after.tasks.map { it.id })
        }

    @Test
    fun 빈_목록에서_필터에_맞게_수정된_할_일이_생기면_다시_받는다() =
        runTest {
            val viewModel = loggedInViewModel()
            viewModel.loaded()
            // 할 일 상태를 모두 진행 중으로 바꿔 "할 일" 필터를 빈 목록으로 만든다.
            val todos = container.taskRepository.getTasks(TaskQuery(status = TaskStatus.TODO, limit = 50)).items
            todos.forEach { container.taskRepository.changeStatus(it.id, TaskStatus.DOING) }
            viewModel.onStatusFilterSelect(TaskStatus.TODO)
            viewModel.state.first { it.content == TaskListContent.Empty }

            container.taskRepository.changeStatus(todos.first().id, TaskStatus.TODO)
            val after = viewModel.loaded()

            assertEquals(listOf(todos.first().id), after.tasks.map { it.id })
        }

    private suspend fun TaskListViewModel.sortedByDueDate(): TaskListViewModel {
        onSortSelect(TaskSort.DUE_DATE)
        onOrderSelect(SortOrder.ASC)
        state.first { it.filter.sort == TaskSort.DUE_DATE && it.filter.order == SortOrder.ASC && it.content is TaskListContent.Loaded }
        return this
    }

    @Test
    fun 다른_화면에서_추가하거나_삭제하면_목록에_반영된다() =
        runTest {
            val viewModel = loggedInViewModel()
            viewModel.loaded()

            val created = container.taskRepository.createTask(TaskForm(title = "새 할 일"))
            viewModel.loaded { it.tasks.first().id == created.id }
            container.taskRepository.deleteTask(created.id)
            val after = viewModel.loaded { list -> list.tasks.none { it.id == created.id } }

            assertEquals(20, after.tasks.size)
        }
}
