package io.github.parkjiminnnn.actionfit_test.data.mock

import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.FieldErrorResponse
import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.TaskResponse
import io.github.parkjiminnnn.actionfit_test.data.remote.mapper.apiValue
import io.github.parkjiminnnn.actionfit_test.domain.model.Task
import io.github.parkjiminnnn.actionfit_test.domain.validation.FieldError
import io.github.parkjiminnnn.actionfit_test.domain.validation.TaskField

/*
 * Mock 서버가 응답을 만들 때 쓰는 변환. 앱의 변환(DTO → 도메인)과 방향이 반대다.
 */

fun Task.toResponse(): TaskResponse =
    TaskResponse(
        id = id,
        userId = userId,
        title = title,
        description = description,
        status = status.apiValue,
        priority = priority.apiValue,
        dueDate = dueDate?.toString(),
        createdAt = createdAt.toString(),
        updatedAt = updatedAt.toString(),
    )

fun Map<TaskField, FieldError>.toResponse(): Map<String, FieldErrorResponse> =
    entries.associate { (field, error) -> field.apiValue to error.toResponse() }

private fun FieldError.toResponse(): FieldErrorResponse =
    when (this) {
        FieldError.Required -> FieldErrorResponse(code = FieldErrorResponse.REQUIRED, message = "필수 입력 항목입니다.")
        is FieldError.TooLong -> FieldErrorResponse(code = FieldErrorResponse.TOO_LONG, message = "${max}자 이하로 입력하세요.", max = max)
    }
