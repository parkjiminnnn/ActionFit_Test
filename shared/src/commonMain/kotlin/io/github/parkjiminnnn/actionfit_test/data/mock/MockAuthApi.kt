package io.github.parkjiminnnn.actionfit_test.data.mock

import io.github.parkjiminnnn.actionfit_test.data.remote.dto.request.LoginRequest
import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.ErrorResponse
import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.LoginResponse
import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.UserResponse
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.uuid.Uuid

/**
 * Mock 서버의 인증 API.
 *
 * 로그인하면 토큰을 발급해 [store]에 저장하고, 이후 요청의 `Authorization` 헤더로 요청자를 확인한다.
 *
 * @param clock 토큰 만료를 판단할 현재 시각. 테스트에서 시간을 옮길 수 있게 받는다.
 */
class MockAuthApi(
    private val clock: Clock,
    private val store: MockStore,
) {
    /** POST /auth/login */
    suspend fun login(request: LoginRequest): LoginResponse {
        val user =
            store.findUserByEmail(request.email)?.takeIf { it.password == request.password }
                ?: throw MockApiException(
                    HttpStatusCode.Unauthorized,
                    ErrorResponse.INVALID_CREDENTIALS,
                    "이메일 또는 비밀번호가 올바르지 않습니다.",
                )
        // 토큰은 앱을 다시 켜도 남으므로, 순번 대신 무작위 값으로 만들어 이전에 발급한 토큰과 겹치지 않게 한다.
        val token = MockToken(value = "mock-token-${user.id}-${Uuid.random()}", userId = user.id, expiresAt = clock.now() + TOKEN_LIFETIME)
        store.saveToken(token)
        return LoginResponse(
            accessToken = token.value,
            expiresIn = TOKEN_LIFETIME.inWholeSeconds,
            user = user.toResponse(),
        )
    }

    /** GET /auth/me */
    suspend fun me(headers: Headers): UserResponse = authenticate(headers).toResponse()

    /** 요청 헤더의 토큰으로 요청자를 찾는다. 토큰이 없거나, 모르는 토큰이거나, 만료되었으면 401. */
    suspend fun authenticate(headers: Headers): MockUser {
        val value =
            headers[HttpHeaders.Authorization]
                ?.removePrefix("Bearer ")
                ?: throw unauthorized("로그인이 필요합니다.")
        val token = store.findToken(value) ?: throw unauthorized("유효하지 않은 토큰입니다.")
        if (clock.now() >= token.expiresAt) {
            store.deleteToken(value)
            throw unauthorized("토큰이 만료되었습니다.")
        }
        return store.findUser(token.userId) ?: throw unauthorized("유효하지 않은 토큰입니다.")
    }

    private fun unauthorized(message: String) = MockApiException(HttpStatusCode.Unauthorized, ErrorResponse.UNAUTHORIZED, message)

    companion object {
        /** 명세의 `expiresIn: 3600`(초). */
        val TOKEN_LIFETIME = 1.hours
    }
}
