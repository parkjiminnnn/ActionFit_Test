package io.github.parkjiminnnn.actionfit_test.domain.repository

import io.github.parkjiminnnn.actionfit_test.domain.model.Page
import io.github.parkjiminnnn.actionfit_test.domain.model.Task
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskDraft
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskQuery
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskStatus

/**
 * 로그인한 유저 본인의 할 일만 다룬다.
 * 실패 시 [io.github.parkjiminnnn.actionfit_test.domain.error.DomainError]를 던진다.
 */
interface TaskRepository {
    suspend fun getTasks(query: TaskQuery): Page<Task>

    suspend fun getTask(id: String): Task

    suspend fun createTask(draft: TaskDraft): Task

    /** 모든 필드를 [draft] 값으로 바꾼다. */
    suspend fun updateTask(
        id: String,
        draft: TaskDraft,
    ): Task

    /** 상태만 바꾼다. 목록의 빠른 상태 변경용. */
    suspend fun changeStatus(
        id: String,
        status: TaskStatus,
    ): Task

    suspend fun deleteTask(id: String)
}
