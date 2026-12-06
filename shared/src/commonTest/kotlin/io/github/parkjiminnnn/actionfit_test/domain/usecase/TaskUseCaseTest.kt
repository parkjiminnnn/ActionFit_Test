package io.github.parkjiminnnn.actionfit_test.domain.usecase

import io.github.parkjiminnnn.actionfit_test.domain.FakeTaskRepository
import io.github.parkjiminnnn.actionfit_test.domain.error.DomainError
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskDraft
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskStatus
import io.github.parkjiminnnn.actionfit_test.domain.sampleTask
import io.github.parkjiminnnn.actionfit_test.domain.validation.FieldError
import io.github.parkjiminnnn.actionfit_test.domain.validation.TaskField
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class TaskUseCaseTest {
    private val repository = FakeTaskRepository()
    private val saveTask = SaveTaskUseCase(repository)
    private val toggleStatus = ToggleTaskStatusUseCase(repository)

    @Test
    fun id가_없으면_정리된_입력으로_생성한다() =
        runTest {
            saveTask(taskId = null, draft = TaskDraft(title = "  디자인 QA  "))

            assertEquals(listOf(TaskDraft(title = "디자인 QA")), repository.created)
            assertTrue(repository.updated.isEmpty())
        }

    @Test
    fun id가_있으면_수정한다() =
        runTest {
            saveTask(taskId = "t_1", draft = TaskDraft(title = "기획서 검토"))

            assertEquals(listOf("t_1" to TaskDraft(title = "기획서 검토")), repository.updated)
            assertTrue(repository.created.isEmpty())
        }

    @Test
    fun 검증에_실패하면_저장하지_않고_Validation을_던진다() =
        runTest {
            val error =
                assertFailsWith<DomainError.Validation> {
                    saveTask(taskId = null, draft = TaskDraft(title = "   "))
                }

            assertEquals(mapOf(TaskField.TITLE to FieldError.Required), error.fields)
            assertTrue(repository.created.isEmpty())
        }

    @Test
    fun 상태_토글은_다음_상태로_변경을_요청한다() =
        runTest {
            val result = toggleStatus(sampleTask(id = "t_1", status = TaskStatus.DOING))

            assertEquals(listOf("t_1" to TaskStatus.DONE), repository.statusChanges)
            assertEquals(TaskStatus.DONE, result.status)
        }
}
