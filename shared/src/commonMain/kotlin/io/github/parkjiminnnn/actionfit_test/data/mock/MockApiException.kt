package io.github.parkjiminnnn.actionfit_test.data.mock

import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.FieldErrorResponse
import io.ktor.http.HttpStatusCode

/** Mock 서버가 실패 응답을 보낼 때 던진다. [MockServer]가 받아 `{ success: false, error }` 응답으로 바꾼다. */
class MockApiException(
    val status: HttpStatusCode,
    val code: String,
    override val message: String,
    /** 400 VALIDATION_ERROR일 때 필드별 에러. */
    val fields: Map<String, FieldErrorResponse>? = null,
) : Exception(message)
