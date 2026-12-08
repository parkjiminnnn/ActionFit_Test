package io.github.parkjiminnnn.actionfit_test.data.session

import io.github.parkjiminnnn.actionfit_test.domain.model.AuthSession

/**
 * 로그인 세션(토큰, 만료 시각, 사용자) 보관소.
 *
 * 인터페이스로 두어, 메모리 보관을 나중에 암호화 저장소로 바꿔도 사용하는 쪽은 그대로 둔다.
 */
interface SessionStorage {
    /** 저장된 세션. 로그인 전이거나 로그아웃했으면 null. */
    fun get(): AuthSession?

    fun save(session: AuthSession)

    fun clear()
}
