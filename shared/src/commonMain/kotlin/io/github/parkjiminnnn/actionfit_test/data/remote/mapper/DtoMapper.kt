package io.github.parkjiminnnn.actionfit_test.data.remote.mapper

import io.github.parkjiminnnn.actionfit_test.data.remote.dto.request.TaskRequest
import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.FieldErrorResponse
import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.LoginResponse
import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.PageResponse
import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.TaskResponse
import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.UserResponse
import io.github.parkjiminnnn.actionfit_test.domain.model.AuthSession
import io.github.parkjiminnnn.actionfit_test.domain.model.Page
import io.github.parkjiminnnn.actionfit_test.domain.model.Task
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskForm
import io.github.parkjiminnnn.actionfit_test.domain.model.User
import io.github.parkjiminnnn.actionfit_test.domain.validation.FieldError
import io.github.parkjiminnnn.actionfit_test.domain.validation.TaskField
import kotlinx.datetime.LocalDate
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

/*
 * API 응답(DTO) → 도메인 모델, 도메인 입력 → API 요청.
 * 형식이 잘못된 값이면 IllegalArgumentException을 던진다.
 */

fun TaskResponse.toDomain(): Task =
    Task(
        id = id,
        userId = userId,
        title = title,
        description = description.orEmpty(),
        status = status.toTaskStatus(),
        priority = priority.toTaskPriority(),
        dueDate = dueDate?.let(LocalDate::parse),
        createdAt = Instant.parse(createdAt),
        updatedAt = Instant.parse(updatedAt),
    )

fun <T, R> PageResponse<T>.toDomain(transform: (T) -> R): Page<R> =
    Page(
        items = items.map(transform),
        page = page,
        total = total,
        hasNext = hasNext,
    )

fun UserResponse.toDomain(): User =
    User(
        id = id,
        email = email,
        name = name,
        role = role.toUserRole(),
    )

/** API는 남은 시간(초)을 주므로, 받은 시각([now])을 기준으로 만료 시각을 계산한다. */
fun LoginResponse.toDomain(now: Instant): AuthSession =
    AuthSession(
        accessToken = accessToken,
        expiresAt = now + expiresIn.seconds,
        user = user.toDomain(),
    )

fun TaskForm.toRequest(): TaskRequest =
    TaskRequest(
        title = title,
        description = description,
        status = status.apiValue,
        priority = priority.apiValue,
        dueDate = dueDate?.toString(),
    )

/** 모르는 필드나 코드는 건너뛴다. */
fun Map<String, FieldErrorResponse>.toDomain(): Map<TaskField, FieldError> =
    mapNotNull { (name, error) ->
        val field = name.toTaskFieldOrNull() ?: return@mapNotNull null
        val fieldError =
            when (error.code) {
                FieldErrorResponse.REQUIRED -> FieldError.Required
                FieldErrorResponse.TOO_LONG -> error.max?.let { FieldError.TooLong(it) }
                else -> null
            } ?: return@mapNotNull null
        field to fieldError
    }.toMap()
