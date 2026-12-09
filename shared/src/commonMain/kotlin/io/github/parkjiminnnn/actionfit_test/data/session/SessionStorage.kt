package io.github.parkjiminnnn.actionfit_test.data.session

import io.github.parkjiminnnn.actionfit_test.domain.model.AuthSession
import kotlinx.coroutines.flow.StateFlow

/**
 * 로그인 세션(토큰, 만료 시각, 사용자) 보관소.
 *
 * 인터페이스로 두어, 메모리 보관과 암호화 저장 중 무엇을 쓰든 사용하는 쪽은 그대로 둔다.
 */
interface SessionStorage {
    /** 저장된 세션. 로그인 전이거나 로그아웃했으면 null. 바뀔 때마다 새 값을 알린다. */
    val session: StateFlow<AuthSession?>

    /** 저장된 세션. 로그인 전이거나 로그아웃했으면 null. */
    fun get(): AuthSession? = session.value

    /**
     * 앱을 켤 때 디스크에 저장된 세션을 읽어 [session]에 올리고 돌려준다.
     * 저장된 세션이 없거나 읽을 수 없으면 null. 읽을 수 없는 기록(복호화 실패, 손상)은 지운다.
     * 만료 여부는 보지 않는다. 메모리 구현은 지금 세션을 그대로 돌려준다.
     */
    suspend fun restore(): AuthSession?

    /** 디스크에 저장하는 구현은 저장이 끝난 뒤 돌아온다. */
    suspend fun save(session: AuthSession)

    suspend fun clear()
}
