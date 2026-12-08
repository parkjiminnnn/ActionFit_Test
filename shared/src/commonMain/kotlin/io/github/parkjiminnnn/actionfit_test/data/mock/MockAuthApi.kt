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
import kotlin.time.Instant

/**
 * Mock 서버의 인증 API.
 *
 * 로그인하면 토큰을 발급해 기억해 두고, 이후 요청의 `Authorization` 헤더로 요청자를 확인한다.
 *
 * @param clock 토큰 만료를 판단할 현재 시각. 테스트에서 시간을 옮길 수 있게 받는다.
 */
class MockAuthApi(
    private val clock: Clock,
) {
    private val users = MockSeedData.users

    /** 발급한 토큰 → 주인과 만료 시각. */
    private val tokens = mutableMapOf<String, IssuedToken>()
    private var issuedCount = 0

    /** POST /auth/login */
    fun login(request: LoginRequest): LoginResponse {
        val user =
            users.firstOrNull { it.email == request.email && it.password == request.password }
                ?: throw MockApiException(
                    HttpStatusCode.Unauthorized,
                    ErrorResponse.INVALID_CREDENTIALS,
                    "이메일 또는 비밀번호가 올바르지 않습니다.",
                )
        // 같은 계정으로 다시 로그인해도 토큰이 겹치지 않게 발급 순번을 붙인다.
        val token = "mock-token-${user.id}-${++issuedCount}"
        tokens[token] = IssuedToken(userId = user.id, expiresAt = clock.now() + TOKEN_LIFETIME)
        return LoginResponse(
            accessToken = token,
            expiresIn = TOKEN_LIFETIME.inWholeSeconds,
            user = user.toResponse(),
        )
    }

    /** GET /auth/me */
    fun me(headers: Headers): UserResponse = authenticate(headers).toResponse()

    /** 요청 헤더의 토큰으로 요청자를 찾는다. 토큰이 없거나, 모르는 토큰이거나, 만료되었으면 401. */
    fun authenticate(headers: Headers): MockUser {
        val token =
            headers[HttpHeaders.Authorization]
                ?.removePrefix("Bearer ")
                ?: throw unauthorized("로그인이 필요합니다.")
        val issued = tokens[token] ?: throw unauthorized("유효하지 않은 토큰입니다.")
        if (clock.now() >= issued.expiresAt) {
            tokens.remove(token)
            throw unauthorized("토큰이 만료되었습니다.")
        }
        return users.first { it.id == issued.userId }
    }

    private fun unauthorized(message: String) = MockApiException(HttpStatusCode.Unauthorized, ErrorResponse.UNAUTHORIZED, message)

    private data class IssuedToken(
        val userId: String,
        val expiresAt: Instant,
    )

    companion object {
        /** 명세의 `expiresIn: 3600`(초). */
        val TOKEN_LIFETIME = 1.hours
    }
}
