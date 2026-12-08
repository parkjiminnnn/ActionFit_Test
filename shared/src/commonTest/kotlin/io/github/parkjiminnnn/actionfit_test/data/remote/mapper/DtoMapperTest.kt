package io.github.parkjiminnnn.actionfit_test.data.remote.mapper

import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.ApiResponse
import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.FieldErrorResponse
import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.LoginResponse
import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.PageResponse
import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.TaskResponse
import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.UserResponse
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskForm
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskPriority
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskStatus
import io.github.parkjiminnnn.actionfit_test.domain.model.UserRole
import io.github.parkjiminnnn.actionfit_test.domain.validation.FieldError
import io.github.parkjiminnnn.actionfit_test.domain.validation.TaskField
import kotlinx.datetime.LocalDate
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

class DtoMapperTest {
    private val taskResponse =
        TaskResponse(
            id = "t_001",
            userId = "u_001",
            title = "기획서 검토",
            description = "1차 리뷰",
            status = "doing",
            priority = "high",
            dueDate = "2026-12-10",
            createdAt = "2026-12-01T09:00:00Z",
            updatedAt = "2026-12-02T10:30:00Z",
        )

    @Test
    fun 할_일_응답을_도메인으로_바꾼다() {
        val task = taskResponse.toDomain()

        assertEquals("t_001", task.id)
        assertEquals("u_001", task.userId)
        assertEquals(TaskStatus.DOING, task.status)
        assertEquals(TaskPriority.HIGH, task.priority)
        assertEquals(LocalDate(2026, 12, 10), task.dueDate)
        assertEquals(Instant.parse("2026-12-01T09:00:00Z"), task.createdAt)
        assertEquals(Instant.parse("2026-12-02T10:30:00Z"), task.updatedAt)
    }

    @Test
    fun 마감일과_설명이_없으면_null과_빈_문자열() {
        val task = taskResponse.copy(description = null, dueDate = null).toDomain()

        assertNull(task.dueDate)
        assertEquals("", task.description)
    }

    @Test
    fun 모르는_상태_값이면_예외() {
        assertFailsWith<IllegalArgumentException> { taskResponse.copy(status = "archived").toDomain() }
    }

    @Test
    fun 페이지_응답을_도메인으로_바꾼다() {
        val page = PageResponse(items = listOf(taskResponse), page = 2, limit = 20, total = 21, hasNext = false).toDomain { it.toDomain() }

        assertEquals(listOf("t_001"), page.items.map { it.id })
        assertEquals(2, page.page)
        assertEquals(21, page.total)
        assertEquals(false, page.hasNext)
    }

    @Test
    fun 로그인_응답의_만료_시각은_받은_시각_기준() {
        val now = Instant.parse("2026-12-08T00:00:00Z")
        val response =
            LoginResponse(
                accessToken = "token",
                expiresIn = 3600,
                user = UserResponse(id = "u_001", email = "user1@test.com", name = "김철수", role = "admin"),
            )

        val session = response.toDomain(now)

        assertEquals(Instant.parse("2026-12-08T01:00:00Z"), session.expiresAt)
        assertEquals(UserRole.ADMIN, session.user.role)
    }

    @Test
    fun 입력을_요청으로_바꾼다() {
        val form =
            TaskForm(
                title = "기획서 검토",
                description = "1차 리뷰",
                status = TaskStatus.DONE,
                priority = TaskPriority.LOW,
                dueDate = LocalDate(2026, 12, 10),
            )

        val request = form.toRequest()

        assertEquals("done", request.status)
        assertEquals("low", request.priority)
        assertEquals("2026-12-10", request.dueDate)
    }

    @Test
    fun 마감일이_없으면_요청_JSON에_null로_담긴다() {
        val json = Json.encodeToString(TaskForm(title = "제목").toRequest())

        assertTrue("\"dueDate\":null" in json, json)
    }

    @Test
    fun 필드_에러를_도메인으로_바꾼다() {
        val fields =
            mapOf(
                "title" to FieldErrorResponse(code = "REQUIRED", message = "제목을 입력하세요"),
                "description" to FieldErrorResponse(code = "TOO_LONG", message = "500자 이하", max = 500),
            )

        assertEquals(
            mapOf(TaskField.TITLE to FieldError.Required, TaskField.DESCRIPTION to FieldError.TooLong(500)),
            fields.toDomain(),
        )
    }

    @Test
    fun 모르는_필드나_코드는_건너뛴다() {
        val fields =
            mapOf(
                "tags" to FieldErrorResponse(code = "REQUIRED", message = ""),
                "title" to FieldErrorResponse(code = "PROFANITY", message = ""),
            )

        assertTrue(fields.toDomain().isEmpty())
    }

    @Test
    fun 명세_형식의_실패_응답을_읽는다() {
        val body =
            """
            {
              "success": false,
              "error": {
                "code": "VALIDATION_ERROR",
                "message": "입력값을 확인하세요",
                "fields": { "title": { "code": "TOO_LONG", "message": "50자 이하", "max": 50 } }
              }
            }
            """.trimIndent()

        val response = Json.decodeFromString<ApiResponse<TaskResponse>>(body)

        assertEquals(false, response.success)
        assertNull(response.data)
        assertEquals(mapOf(TaskField.TITLE to FieldError.TooLong(50)), response.error?.fields?.toDomain())
    }
}
