package io.github.parkjiminnnn.actionfit_test.data.mock

import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.UserResponse
import io.github.parkjiminnnn.actionfit_test.data.remote.mapper.apiValue
import io.github.parkjiminnnn.actionfit_test.domain.model.UserRole

/** Mock 서버에 저장된 계정. 응답에는 비밀번호를 빼고 내보낸다. */
data class MockUser(
    val id: String,
    val email: String,
    val password: String,
    val name: String,
    val role: UserRole,
) {
    fun toResponse(): UserResponse = UserResponse(id = id, email = email, name = name, role = role.apiValue)
}
