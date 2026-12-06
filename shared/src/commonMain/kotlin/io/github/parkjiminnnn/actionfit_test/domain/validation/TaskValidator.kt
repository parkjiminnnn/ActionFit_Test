package io.github.parkjiminnnn.actionfit_test.domain.validation

import io.github.parkjiminnnn.actionfit_test.domain.model.TaskDraft

enum class TaskField {
    TITLE,
    DESCRIPTION,
}

sealed interface FieldError {
    data object Required : FieldError

    data class TooLong(
        val max: Int,
    ) : FieldError
}

object TaskRules {
    const val TITLE_MAX_LENGTH = 50
    const val DESCRIPTION_MAX_LENGTH = 500
}

/**
 * 할 일 입력 규칙.
 *
 * 생성·수정 화면(즉시 에러 표시)과 앱 내장 Mock 서버(400 VALIDATION_ERROR)가 같은 규칙을 쓰도록 도메인에 둔다.
 * 길이는 앞뒤 공백을 제거한 뒤 센다.
 */
object TaskValidator {
    /** 규칙을 어긴 필드와 이유. 비어 있으면 통과. */
    fun validate(draft: TaskDraft): Map<TaskField, FieldError> =
        buildMap {
            validateTitle(draft.title)?.let { put(TaskField.TITLE, it) }
            validateDescription(draft.description)?.let { put(TaskField.DESCRIPTION, it) }
        }

    fun validateTitle(title: String): FieldError? {
        val trimmed = title.trim()
        return when {
            trimmed.isEmpty() -> FieldError.Required
            trimmed.length > TaskRules.TITLE_MAX_LENGTH -> FieldError.TooLong(TaskRules.TITLE_MAX_LENGTH)
            else -> null
        }
    }

    fun validateDescription(description: String): FieldError? =
        if (description.trim().length > TaskRules.DESCRIPTION_MAX_LENGTH) {
            FieldError.TooLong(TaskRules.DESCRIPTION_MAX_LENGTH)
        } else {
            null
        }
}
