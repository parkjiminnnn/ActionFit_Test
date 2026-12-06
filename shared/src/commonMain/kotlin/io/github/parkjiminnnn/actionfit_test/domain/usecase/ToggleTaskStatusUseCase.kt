package io.github.parkjiminnnn.actionfit_test.domain.usecase

import io.github.parkjiminnnn.actionfit_test.domain.model.Task
import io.github.parkjiminnnn.actionfit_test.domain.repository.TaskRepository

/** 목록에서 할 일 상태를 다음 단계로 바꾼다. (TODO → DOING → DONE → TODO) */
class ToggleTaskStatusUseCase(
    private val repository: TaskRepository,
) {
    suspend operator fun invoke(task: Task): Task = repository.changeStatus(task.id, task.status.next())
}
