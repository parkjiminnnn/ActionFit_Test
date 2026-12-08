package io.github.parkjiminnnn.actionfit_test.data.remote.mapper

import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.ErrorResponse
import io.github.parkjiminnnn.actionfit_test.domain.error.DomainError

/**
 * 실패 응답 → [DomainError].
 *
 * 에러 코드로 먼저 판단하고, 본문이 없거나 형식이 달라 코드를 알 수 없으면([this]가 null) HTTP 상태 코드로 판단한다.
 */
fun ErrorResponse?.toDomainError(status: Int): DomainError =
    when (this?.code) {
        ErrorResponse.VALIDATION_ERROR -> DomainError.Validation(fields?.toDomain().orEmpty())
        ErrorResponse.INVALID_CREDENTIALS -> DomainError.InvalidCredentials()
        ErrorResponse.UNAUTHORIZED -> DomainError.Unauthorized()
        ErrorResponse.FORBIDDEN -> DomainError.Forbidden()
        ErrorResponse.NOT_FOUND -> DomainError.NotFound()
        null ->
            when (status) {
                401 -> DomainError.Unauthorized()
                403 -> DomainError.Forbidden()
                404 -> DomainError.NotFound()
                else -> DomainError.Server()
            }
        else -> DomainError.Server(code = code)
    }
