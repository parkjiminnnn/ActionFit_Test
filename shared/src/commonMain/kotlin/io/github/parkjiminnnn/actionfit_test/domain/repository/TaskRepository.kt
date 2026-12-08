package io.github.parkjiminnnn.actionfit_test.domain.repository

import io.github.parkjiminnnn.actionfit_test.domain.model.Page
import io.github.parkjiminnnn.actionfit_test.domain.model.Task
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskForm
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskQuery
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskStatus
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskChange
import kotlinx.coroutines.flow.Flow

/**
 * 로그인한 유저 본인의 할 일만 다룬다.
 * 실패 시 [io.github.parkjiminnnn.actionfit_test.domain.error.DomainError]를 던진다.
 */
interface TaskRepository {
    suspend fun getTasks(query: TaskQuery): Page<Task>

    suspend fun getTask(id: String): Task

    suspend fun createTask(form: TaskForm): Task

    /** 모든 필드를 [form] 값으로 바꾼다. */
    suspend fun updateTask(
        id: String,
        form: TaskForm,
    ): Task

    /** 상태만 바꾼다. 목록의 빠른 상태 변경용. */
    suspend fun changeStatus(
        id: String,
        status: TaskStatus,
    ): Task

    suspend fun deleteTask(id: String)

    /** 생성·수정·상태 변경·삭제가 성공할 때마다 바뀐 내용을 알린다. 실패한 요청은 알리지 않는다. */
    val changes: Flow<TaskChange>
}
