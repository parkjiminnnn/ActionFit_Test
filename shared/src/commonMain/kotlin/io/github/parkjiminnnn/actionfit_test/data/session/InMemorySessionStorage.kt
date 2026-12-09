package io.github.parkjiminnnn.actionfit_test.data.session

import io.github.parkjiminnnn.actionfit_test.domain.model.AuthSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 메모리에만 보관하는 세션 저장소. 앱 프로세스가 끝나면 사라진다.
 *
 * 앱 전체에서 하나만 만들어 공유해야 한다(수동 DI 컨테이너가 하나만 생성).
 * [MutableStateFlow]는 여러 스레드에서 읽고 써도 최신 값이 바로 보인다.
 */
class InMemorySessionStorage : SessionStorage {
    private val _session = MutableStateFlow<AuthSession?>(null)
    override val session: StateFlow<AuthSession?> = _session.asStateFlow()

    override suspend fun restore(): AuthSession? = _session.value

    override suspend fun save(session: AuthSession) {
        _session.value = session
    }

    override suspend fun clear() {
        _session.value = null
    }
}
