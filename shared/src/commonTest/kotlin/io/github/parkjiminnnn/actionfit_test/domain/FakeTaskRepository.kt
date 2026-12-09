package io.github.parkjiminnnn.actionfit_test.domain

import io.github.parkjiminnnn.actionfit_test.domain.model.TaskChange
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import io.github.parkjiminnnn.actionfit_test.domain.model.Page
import io.github.parkjiminnnn.actionfit_test.domain.model.Task
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskForm
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskPriority
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskQuery
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskStatus
import io.github.parkjiminnnn.actionfit_test.domain.repository.TaskRepository
import kotlin.time.Instant

/** UseCase 테스트용. 어떤 메서드가 어떤 값으로 호출됐는지 기록한다. */
class FakeTaskRepository : TaskRepository {
    val created = mutableListOf<TaskForm>()
    val updated = mutableListOf<Pair<String, TaskForm>>()
    val statusChanges = mutableListOf<Pair<String, TaskStatus>>()

    override suspend fun getTasks(query: TaskQuery): Page<Task> = error("not used")

    override suspend fun getTask(id: String): Task = error("not used")

    override suspend fun createTask(form: TaskForm): Task {
        created += form
        return form.toTask(id = "t_new")
    }

    override suspend fun updateTask(
        id: String,
        form: TaskForm,
    ): Task {
        updated += id to form
        return form.toTask(id = id)
    }

    override suspend fun changeStatus(
        id: String,
        status: TaskStatus,
    ): Task {
        statusChanges += id to status
        return sampleTask(id = id, status = status)
    }

    override suspend fun deleteTask(id: String) = error("not used")

    override val changes: Flow<TaskChange> = emptyFlow()
}

private val FIXED_TIME = Instant.parse("2026-12-01T09:00:00Z")

fun sampleTask(
    id: String = "t_1",
    status: TaskStatus = TaskStatus.TODO,
): Task =
    Task(
        id = id,
        userId = "u_1",
        title = "기획서 검토",
        description = "",
        status = status,
        priority = TaskPriority.MEDIUM,
        dueDate = null,
        createdAt = FIXED_TIME,
        updatedAt = FIXED_TIME,
    )

private fun TaskForm.toTask(id: String): Task =
    Task(
        id = id,
        userId = "u_1",
        title = title,
        description = description,
        status = status,
        priority = priority,
        dueDate = dueDate,
        createdAt = FIXED_TIME,
        updatedAt = FIXED_TIME,
    )
