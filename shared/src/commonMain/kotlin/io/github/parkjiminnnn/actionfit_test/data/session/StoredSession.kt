package io.github.parkjiminnnn.actionfit_test.data.session

import io.github.parkjiminnnn.actionfit_test.domain.model.AuthSession
import io.github.parkjiminnnn.actionfit_test.domain.model.User
import io.github.parkjiminnnn.actionfit_test.domain.model.UserRole
import kotlinx.serialization.Serializable
import kotlin.time.Instant

/** 디스크에 남기는 세션 형식. 이 값을 JSON으로 바꿔 통째로 암호화한다(토큰뿐 아니라 이메일 등 사용자 정보도 가린다). */
@Serializable
internal data class StoredSession(
    val accessToken: String,
    val expiresAtEpochMillis: Long,
    val userId: String,
    val email: String,
    val name: String,
    val role: String,
)

internal fun AuthSession.toStored(): StoredSession =
    StoredSession(
        accessToken = accessToken,
        expiresAtEpochMillis = expiresAt.toEpochMilliseconds(),
        userId = user.id,
        email = user.email,
        name = user.name,
        role = user.role.name,
    )

internal fun StoredSession.toDomain(): AuthSession =
    AuthSession(
        accessToken = accessToken,
        expiresAt = Instant.fromEpochMilliseconds(expiresAtEpochMillis),
        user = User(id = userId, email = email, name = name, role = UserRole.valueOf(role)),
    )
