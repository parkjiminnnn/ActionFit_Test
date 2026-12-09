package io.github.parkjiminnnn.actionfit_test.presentation.taskform

import io.github.parkjiminnnn.actionfit_test.di.AppContainer
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskQuery
import io.github.parkjiminnnn.actionfit_test.domain.usecase.SaveTaskUseCase
import io.github.parkjiminnnn.actionfit_test.domain.validation.FieldError
import io.github.parkjiminnnn.actionfit_test.domain.validation.TaskField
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
import kotlin.test.assertTrue

/** 앱 내장 Mock 서버에 user1로 로그인한 상태에서 생성·수정 동작을 확인한다. */
@OptIn(ExperimentalCoroutinesApi::class)
class TaskFormViewModelTest {
    private val container = AppContainer.mock()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private suspend fun viewModel(taskId: String? = null): TaskFormViewModel {
        container.authRepository.login("user1@actionfit.test", "password1")
        return TaskFormViewModel(
            taskId = taskId,
            taskRepository = container.taskRepository,
            saveTask = SaveTaskUseCase(container.taskRepository),
        )
    }

    private suspend fun TaskFormViewModel.editing() =
        state.first { it.content is TaskFormContent.Editing }.content as TaskFormContent.Editing

    @Test
    fun 수정이면_기존_할_일을_불러온다() =
        runTest {
            val viewModel = viewModel("t_1")

            assertTrue(viewModel.state.value.isEdit)
            assertEquals("기획서 검토", viewModel.editing().form.title)
        }

    @Test
    fun 없는_할_일을_수정하려_하면_NotFound() =
        runTest {
            assertEquals(TaskFormContent.NotFound, viewModel("t_4").state.first { it.content != TaskFormContent.Loading }.content)
        }

    @Test
    fun 저장을_누르기_전에는_검증_에러를_보여주지_않는다() =
        runTest {
            val viewModel = viewModel()

            viewModel.onTitleChange("a".repeat(51))

            assertTrue(viewModel.editing().fieldErrors.isEmpty())
        }

    @Test
    fun 저장을_누른_뒤에는_입력할_때마다_다시_검증한다() =
        runTest {
            val viewModel = viewModel()

            viewModel.save()
            assertEquals(mapOf(TaskField.TITLE to FieldError.Required), viewModel.editing().fieldErrors)

            viewModel.onTitleChange("장보기")
            assertTrue(viewModel.editing().fieldErrors.isEmpty())
        }

    @Test
    fun 생성하면_저장_완료를_알리고_목록에_추가된다() =
        runTest {
            val viewModel = viewModel()

            viewModel.onTitleChange("  장보기  ")
            viewModel.save()
            viewModel.saved.first()

            assertTrue(container.taskRepository.getTasks(TaskQuery()).items.any { it.title == "장보기" })
        }

    @Test
    fun 수정하면_저장_완료를_알리고_서버에_반영된다() =
        runTest {
            val viewModel = viewModel("t_1")
            viewModel.editing()

            viewModel.onTitleChange("기획서 최종 검토")
            viewModel.save()
            viewModel.saved.first()

            assertEquals("기획서 최종 검토", container.taskRepository.getTask("t_1").title)
        }
}
