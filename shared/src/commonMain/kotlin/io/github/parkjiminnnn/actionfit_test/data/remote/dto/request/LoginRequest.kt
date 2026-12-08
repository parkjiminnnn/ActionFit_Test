package io.github.parkjiminnnn.actionfit_test.data.remote.dto.request

import kotlinx.serialization.Serializable

/** POST /auth/login 요청. */
@Serializable
data class LoginRequest(
    val email: String,
    val password: String,
)
