package io.github.parkjiminnnn.actionfit_test.data.remote.dto.response

import kotlinx.serialization.Serializable

/** POST /auth/login 응답. */
@Serializable
data class LoginResponse(
    val accessToken: String,
    /** 토큰 유효 시간(초). */
    val expiresIn: Long,
    val user: UserResponse,
)
