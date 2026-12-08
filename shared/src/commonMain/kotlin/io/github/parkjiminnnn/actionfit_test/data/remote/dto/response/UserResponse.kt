package io.github.parkjiminnnn.actionfit_test.data.remote.dto.response

import kotlinx.serialization.Serializable

@Serializable
data class UserResponse(
    val id: String,
    val email: String,
    val name: String,
    /** `user` 또는 `admin` */
    val role: String,
)
