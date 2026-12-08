package io.github.parkjiminnnn.actionfit_test.data.repository

import io.github.parkjiminnnn.actionfit_test.data.remote.ApiClient
import io.github.parkjiminnnn.actionfit_test.data.remote.dto.request.StatusRequest
import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.PageResponse
import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.TaskResponse
import io.github.parkjiminnnn.actionfit_test.data.remote.jsonBody
import io.github.parkjiminnnn.actionfit_test.data.remote.mapper.apiValue
import io.github.parkjiminnnn.actionfit_test.data.remote.mapper.toDomain
import io.github.parkjiminnnn.actionfit_test.data.remote.mapper.toRequest
import io.github.parkjiminnnn.actionfit_test.domain.model.Page
import io.github.parkjiminnnn.actionfit_test.domain.model.Task
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskForm
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskQuery
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskStatus
import io.github.parkjiminnnn.actionfit_test.domain.repository.TaskRepository
import io.ktor.client.request.parameter
import io.ktor.client.request.url
import io.ktor.http.HttpMethod

class TaskRepositoryImpl(
    private val api: ApiClient,
) : TaskRepository {
    override suspend fun getTasks(query: TaskQuery): Page<Task> =
        api.request({ page: PageResponse<TaskResponse> -> page.toDomain(TaskResponse::toDomain) }) {
            url("tasks")
            // null이면 파라미터를 보내지 않는다(전체 상태).
            parameter("status", query.status?.apiValue)
            parameter("sort", query.sort.apiValue)
            parameter("order", query.order.apiValue)
            parameter("page", query.page)
            parameter("limit", query.limit)
        }

    override suspend fun getTask(id: String): Task = api.request(TaskResponse::toDomain) { url("tasks/$id") }

    override suspend fun createTask(form: TaskForm): Task =
        api.request(TaskResponse::toDomain) {
            method = HttpMethod.Post
            url("tasks")
            jsonBody(form.toRequest())
        }

    /** 마감일 삭제(`dueDate: null`)를 전달하기 위해 모든 필드를 보낸다. */
    override suspend fun updateTask(
        id: String,
        form: TaskForm,
    ): Task =
        api.request(TaskResponse::toDomain) {
            method = HttpMethod.Patch
            url("tasks/$id")
            jsonBody(form.toRequest())
        }

    override suspend fun changeStatus(
        id: String,
        status: TaskStatus,
    ): Task =
        api.request(TaskResponse::toDomain) {
            method = HttpMethod.Patch
            url("tasks/$id")
            jsonBody(StatusRequest(status = status.apiValue))
        }

    override suspend fun deleteTask(id: String) {
        api.requestNoContent {
            method = HttpMethod.Delete
            url("tasks/$id")
        }
    }
}
