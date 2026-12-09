package io.github.parkjiminnnn.actionfit_test.data.mock

import kotlin.time.Instant

/** Mock 서버가 발급한 토큰. */
data class MockToken(
    val value: String,
    val userId: String,
    val expiresAt: Instant,
)
