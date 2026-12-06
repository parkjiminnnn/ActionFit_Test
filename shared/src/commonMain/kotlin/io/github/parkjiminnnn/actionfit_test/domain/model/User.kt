package io.github.parkjiminnnn.actionfit_test.domain.model

data class User(
    val id: String,
    val email: String,
    val name: String,
    val role: UserRole,
)

enum class UserRole {
    USER,
    ADMIN,
}
