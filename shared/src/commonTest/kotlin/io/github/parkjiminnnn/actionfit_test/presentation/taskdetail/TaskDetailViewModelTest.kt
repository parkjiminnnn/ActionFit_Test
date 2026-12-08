package io.github.parkjiminnnn.actionfit_test.presentation.taskdetail

import io.github.parkjiminnnn.actionfit_test.di.AppContainer
import io.github.parkjiminnnn.actionfit_test.domain.error.DomainError
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** 앱 내장 Mock 서버에 user1로 로그인한 상태에서 상세 동작을 확인한다. */
@OptIn(ExperimentalCoroutinesApi::class)
class TaskDetailViewModelTest {
    private val container = AppContainer.mock()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private suspend fun viewModel(taskId: String): TaskDetailViewModel {
        container.authRepository.login("user1@actionfit.test", "password1")
        return TaskDetailViewModel(taskId = taskId, taskRepository = container.taskRepository)
    }

    private suspend fun TaskDetailViewModel.loaded() = state.first { it is TaskDetailUiState.Loaded } as TaskDetailUiState.Loaded

    @Test
    fun 할_일을_불러온다() =
        runTest {
            assertEquals("기획서 검토", viewModel("t_1").loaded().task.title)
        }

    @Test
    fun 다른_사람의_할_일이나_없는_할_일은_NotFound() =
        runTest {
            assertEquals(TaskDetailUiState.NotFound, viewModel("t_4").state.first { it != TaskDetailUiState.Loading })
        }

    @Test
    fun 삭제하면_삭제_완료를_알린다() =
        runTest {
            val viewModel = viewModel("t_1")
            viewModel.loaded()

            viewModel.delete()
            viewModel.deleted.first()

            assertFailsWith<DomainError.NotFound> { container.taskRepository.getTask("t_1") }
        }

    @Test
    fun 다른_화면에서_수정하면_바로_반영한다() =
        runTest {
            val viewModel = viewModel("t_1")
            viewModel.loaded()

            container.taskRepository.changeStatus("t_1", TaskStatus.DONE)

            val updated = viewModel.state.first { (it as? TaskDetailUiState.Loaded)?.task?.status == TaskStatus.DONE }

            assertEquals("기획서 검토", (updated as TaskDetailUiState.Loaded).task.title)
        }
}
