package io.github.parkjiminnnn.actionfit_test.domain.model

import kotlin.time.Instant

/**
 * 로그인 결과.
 *
 * API는 만료를 `expiresIn`(초)으로 주지만, 도메인은 비교하기 쉬운 절대 시각([expiresAt])으로 보관한다.
 */
data class AuthSession(
    val accessToken: String,
    val expiresAt: Instant,
    val user: User,
) {
    fun isExpired(now: Instant): Boolean = now >= expiresAt
}
