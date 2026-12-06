package io.github.parkjiminnnn.actionfit_test.domain.usecase

import io.github.parkjiminnnn.actionfit_test.domain.error.DomainError
import io.github.parkjiminnnn.actionfit_test.domain.model.Task
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskDraft
import io.github.parkjiminnnn.actionfit_test.domain.repository.TaskRepository
import io.github.parkjiminnnn.actionfit_test.domain.validation.TaskValidator

/**
 * 할 일 생성·수정.
 *
 * 입력을 정리(앞뒤 공백 제거)하고 검증한 뒤 저장한다.
 * 검증에 실패하면 Repository를 호출하지 않고 [DomainError.Validation]을 던진다.
 */
class SaveTaskUseCase(
    private val repository: TaskRepository,
) {
    /** [taskId]가 null이면 생성, 있으면 수정. */
    suspend operator fun invoke(
        taskId: String?,
        draft: TaskDraft,
    ): Task {
        val normalized = draft.normalized()
        val errors = TaskValidator.validate(normalized)
        if (errors.isNotEmpty()) throw DomainError.Validation(errors)

        return if (taskId == null) {
            repository.createTask(normalized)
        } else {
            repository.updateTask(taskId, normalized)
        }
    }
}
