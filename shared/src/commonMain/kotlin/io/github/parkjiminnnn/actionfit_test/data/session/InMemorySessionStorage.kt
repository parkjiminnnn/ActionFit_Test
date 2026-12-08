package io.github.parkjiminnnn.actionfit_test.data.session

import io.github.parkjiminnnn.actionfit_test.domain.model.AuthSession
import kotlin.concurrent.Volatile

/**
 * 메모리에만 보관하는 세션 저장소. 앱 프로세스가 끝나면 사라진다.
 *
 * 앱 전체에서 하나만 만들어 공유해야 한다(수동 DI 컨테이너가 하나만 생성).
 */
class InMemorySessionStorage : SessionStorage {
    /** 요청은 여러 스레드에서 보낼 수 있으므로 최신 값이 바로 보이게 한다. */
    @Volatile
    private var session: AuthSession? = null

    override fun get(): AuthSession? = session

    override fun save(session: AuthSession) {
        this.session = session
    }

    override fun clear() {
        session = null
    }
}
