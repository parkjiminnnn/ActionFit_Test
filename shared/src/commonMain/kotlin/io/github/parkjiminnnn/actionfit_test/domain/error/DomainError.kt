package io.github.parkjiminnnn.actionfit_test.domain.error

import io.github.parkjiminnnn.actionfit_test.domain.validation.FieldError
import io.github.parkjiminnnn.actionfit_test.domain.validation.TaskField

/**
 * 도메인에서 다루는 모든 실패.
 *
 * Repository 구현(data 계층)이 HTTP 상태 코드와 API 에러 코드를 이 타입으로 바꿔서 던진다.
 * 화면에 보여줄 문구는 presentation 계층이 타입별로 정한다. [message]는 디버깅용이다.
 */
sealed class DomainError(
    message: String,
    cause: Throwable? = null,
) : Exception(message, cause) {
    /** 401 INVALID_CREDENTIALS: 로그인 정보 불일치. */
    class InvalidCredentials : DomainError("Invalid credentials")

    /** 401 UNAUTHORIZED: 토큰 없음 또는 만료. 로그인 화면으로 보내야 한다. */
    class Unauthorized : DomainError("Unauthorized")

    /** 403 FORBIDDEN: 권한 없음. */
    class Forbidden : DomainError("Forbidden")

    /** 404 NOT_FOUND: 리소스가 없거나 본인 소유가 아님. */
    class NotFound : DomainError("Not found")

    /** 400 VALIDATION_ERROR: 필드별 검증 실패. */
    class Validation(
        val fields: Map<TaskField, FieldError>,
    ) : DomainError("Validation failed: $fields")

    /** 응답을 받지 못함(연결 실패, 시간 초과). 재시도 대상. */
    class Network(
        cause: Throwable? = null,
    ) : DomainError("Network error", cause)

    /** 500 INTERNAL_ERROR 또는 알 수 없는 에러. [code]는 서버가 준 에러 코드. */
    class Server(
        val code: String? = null,
        cause: Throwable? = null,
    ) : DomainError("Server error: $code", cause)
}
