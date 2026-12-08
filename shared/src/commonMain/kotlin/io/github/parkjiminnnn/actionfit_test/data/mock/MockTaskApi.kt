package io.github.parkjiminnnn.actionfit_test.data.mock

import io.github.parkjiminnnn.actionfit_test.data.remote.dto.request.TaskRequest
import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.ErrorResponse
import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.PageResponse
import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.TaskResponse
import io.github.parkjiminnnn.actionfit_test.data.remote.mapper.toSortOrder
import io.github.parkjiminnnn.actionfit_test.data.remote.mapper.toTaskPriority
import io.github.parkjiminnnn.actionfit_test.data.remote.mapper.toTaskSort
import io.github.parkjiminnnn.actionfit_test.data.remote.mapper.toTaskStatus
import io.github.parkjiminnnn.actionfit_test.domain.model.SortOrder
import io.github.parkjiminnnn.actionfit_test.domain.model.Task
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskForm
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskQuery
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskSort
import io.github.parkjiminnnn.actionfit_test.domain.validation.TaskValidator
import io.ktor.http.HttpStatusCode
import io.ktor.http.Parameters
import kotlinx.datetime.LocalDate
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlin.time.Clock

/**
 * Mock 서버의 할 일 API.
 *
 * 모든 동작은 요청자([MockUser]) 본인의 할 일만 다룬다. 다른 사람의 할 일은 없는 것과 같이 404로 응답한다.
 *
 * @param clock 생성·수정 시각을 기록할 현재 시각. 테스트에서 시간을 정할 수 있게 받는다.
 */
class MockTaskApi(
    private val clock: Clock,
) {
    private val tasks = MockSeedData.tasks.toMutableList()
    private var nextId = tasks.maxOf { it.id.removePrefix("t_").toInt() } + 1

    /** GET /tasks */
    fun list(
        user: MockUser,
        params: Parameters,
    ): PageResponse<TaskResponse> {
        val status = params["status"]?.let { parse("status", it) { value -> value.toTaskStatus() } }
        val sort = params["sort"]?.let { parse("sort", it) { value -> value.toTaskSort() } } ?: TaskSort.CREATED_AT
        val order = params["order"]?.let { parse("order", it) { value -> value.toSortOrder() } } ?: SortOrder.DESC
        val page = params["page"]?.let { parse("page", it) { value -> value.toInt().also { n -> require(n >= 1) } } } ?: 1
        // 최대값을 넘으면 에러 대신 최대값으로 맞춘다.
        val limit =
            params["limit"]?.let { parse("limit", it) { value -> value.toInt().also { n -> require(n >= 1) } } }
                ?.coerceAtMost(TaskQuery.MAX_LIMIT)
                ?: TaskQuery.DEFAULT_LIMIT

        val matched =
            tasks
                .filter { it.userId == user.id && (status == null || it.status == status) }
                .sortedWith(comparator(sort, order))
        return PageResponse(
            items = matched.drop((page - 1) * limit).take(limit).map { it.toResponse() },
            page = page,
            limit = limit,
            total = matched.size,
            hasNext = page * limit < matched.size,
        )
    }

    /** GET /tasks/:id */
    fun get(
        user: MockUser,
        id: String,
    ): TaskResponse = find(user, id).toResponse()

    /** POST /tasks */
    fun create(
        user: MockUser,
        request: TaskRequest,
    ): TaskResponse {
        val form =
            TaskForm(
                title = request.title,
                description = request.description,
                status = parse("status", request.status) { it.toTaskStatus() },
                priority = parse("priority", request.priority) { it.toTaskPriority() },
                dueDate = request.dueDate?.let { parse("dueDate", it) { value -> LocalDate.parse(value) } },
            ).validated()
        val now = clock.now()
        val task =
            Task(
                id = "t_${nextId++}",
                userId = user.id,
                title = form.title,
                description = form.description,
                status = form.status,
                priority = form.priority,
                dueDate = form.dueDate,
                createdAt = now,
                updatedAt = now,
            )
        tasks += task
        return task.toResponse()
    }

    /**
     * PATCH /tasks/:id
     *
     * 명세대로 보낸 필드만 바꾼다. `dueDate`를 `null`로 보내면 마감일을 지우고, 아예 보내지 않으면 그대로 둔다.
     */
    fun update(
        user: MockUser,
        id: String,
        body: JsonObject,
    ): TaskResponse {
        val task = find(user, id)
        val current = TaskForm.from(task)
        val form =
            TaskForm(
                title = body.string("title") ?: current.title,
                description = body.string("description") ?: current.description,
                status = body.string("status")?.let { parse("status", it) { value -> value.toTaskStatus() } } ?: current.status,
                priority = body.string("priority")?.let { parse("priority", it) { value -> value.toTaskPriority() } } ?: current.priority,
                dueDate =
                    if ("dueDate" in body) {
                        body.string("dueDate", nullable = true)?.let { parse("dueDate", it) { value -> LocalDate.parse(value) } }
                    } else {
                        current.dueDate
                    },
            ).validated()
        val updated =
            task.copy(
                title = form.title,
                description = form.description,
                status = form.status,
                priority = form.priority,
                dueDate = form.dueDate,
                updatedAt = clock.now(),
            )
        tasks[tasks.indexOf(task)] = updated
        return updated.toResponse()
    }

    /** DELETE /tasks/:id */
    fun delete(
        user: MockUser,
        id: String,
    ) {
        tasks.remove(find(user, id))
    }

    /** 본인 소유가 아니면 없는 것과 같이 404. 다른 사람의 할 일이 있다는 사실도 알려주지 않기 위함이다. */
    private fun find(
        user: MockUser,
        id: String,
    ): Task =
        tasks.firstOrNull { it.id == id && it.userId == user.id }
            ?: throw MockApiException(HttpStatusCode.NotFound, ErrorResponse.NOT_FOUND, "할 일을 찾을 수 없습니다.")

    /** 앱과 같은 규칙(도메인 검증기)으로 다시 검사한다. 앞뒤 공백은 제거해 저장한다. */
    private fun TaskForm.validated(): TaskForm {
        val normalized = normalized()
        val errors = TaskValidator.validate(normalized)
        if (errors.isNotEmpty()) {
            throw MockApiException(HttpStatusCode.BadRequest, ErrorResponse.VALIDATION_ERROR, "입력값을 확인하세요.", errors.toResponse())
        }
        return normalized
    }

    /**
     * 정렬 기준값이 같으면 최신 생성순, 그것도 같으면 id순으로 정해 페이지가 바뀌어도 순서가 흔들리지 않게 한다.
     * 마감일이 없는 할 일은 정렬 방향과 관계없이 맨 뒤에 둔다.
     */
    private fun comparator(
        sort: TaskSort,
        order: SortOrder,
    ): Comparator<Task> {
        val primary: Comparator<Task> =
            when (sort) {
                TaskSort.DUE_DATE -> {
                    val byDate = compareBy<Task> { it.dueDate }
                    nullsLastBy({ it.dueDate }, if (order == SortOrder.ASC) byDate else byDate.reversed())
                }
                TaskSort.PRIORITY -> compareBy<Task> { it.priority.weight }.directed(order)
                TaskSort.CREATED_AT -> compareBy<Task> { it.createdAt }.directed(order)
            }
        return primary.thenByDescending { it.createdAt }.thenBy { it.id }
    }

    private fun Comparator<Task>.directed(order: SortOrder) = if (order == SortOrder.ASC) this else reversed()

    /** [selector]가 null인 항목은 맨 뒤로 보내고, 나머지는 [comparator]로 비교한다. */
    private fun nullsLastBy(
        selector: (Task) -> Any?,
        comparator: Comparator<Task>,
    ): Comparator<Task> =
        Comparator { a, b ->
            when {
                selector(a) == null && selector(b) == null -> 0
                selector(a) == null -> 1
                selector(b) == null -> -1
                else -> comparator.compare(a, b)
            }
        }

    /** 요청 값을 바꾸다 실패하면(모르는 enum 값, 날짜 형식 오류 등) 400으로 응답한다. */
    private fun <T> parse(
        name: String,
        value: String,
        transform: (String) -> T,
    ): T =
        try {
            transform(value)
        } catch (_: IllegalArgumentException) {
            throw MockApiException(HttpStatusCode.BadRequest, ErrorResponse.VALIDATION_ERROR, "$name 값이 올바르지 않습니다: $value")
        }

    /**
     * 본문에서 문자열 필드를 꺼낸다. 없으면 null.
     * [nullable]이 아니면 `null`이나 문자열이 아닌 값은 400이다.
     */
    private fun JsonObject.string(
        key: String,
        nullable: Boolean = false,
    ): String? {
        val value = this[key] ?: return null
        if (value is JsonNull && nullable) return null
        if (value !is JsonPrimitive || !value.isString) {
            throw MockApiException(HttpStatusCode.BadRequest, ErrorResponse.VALIDATION_ERROR, "$key 값이 올바르지 않습니다.")
        }
        return value.content
    }
}
