package io.github.parkjiminnnn.actionfit_test.data.remote.dto.response

import kotlinx.serialization.Serializable

@Serializable
data class ErrorResponse(
    /** companion의 에러 코드 중 하나. */
    val code: String,
    val message: String,
    /** 400 VALIDATION_ERROR일 때만 있다. 키는 필드 이름(`title`, `description`). */
    val fields: Map<String, FieldErrorResponse>? = null,
) {
    /** [code] 값. */
    companion object {
        const val VALIDATION_ERROR = "VALIDATION_ERROR"
        const val INVALID_CREDENTIALS = "INVALID_CREDENTIALS"
        const val UNAUTHORIZED = "UNAUTHORIZED"
        const val FORBIDDEN = "FORBIDDEN"
        const val NOT_FOUND = "NOT_FOUND"
        const val INTERNAL_ERROR = "INTERNAL_ERROR"
    }
}
