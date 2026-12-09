package io.github.parkjiminnnn.actionfit_test.data.session

import io.github.parkjiminnnn.actionfit_test.domain.model.AuthSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlin.coroutines.cancellation.CancellationException

/**
 * 로그인 세션을 암호화해 앱 DB에 저장하는 세션 저장소.
 *
 * 요청과 화면이 읽는 값은 메모리([session])에 두고, 저장·삭제할 때 DB에도 반영한다.
 * DB에는 세션 전체를 암호화한 바이트만 남으므로, DB 파일을 꺼내도 토큰을 읽을 수 없다.
 *
 * 앱 전체에서 하나만 만들어 공유해야 한다(수동 DI 컨테이너가 하나만 생성).
 */
class EncryptedSessionStorage(
    private val dao: SessionDao,
    private val cipher: SessionCipher,
) : SessionStorage {
    private val _session = MutableStateFlow<AuthSession?>(null)
    override val session: StateFlow<AuthSession?> = _session.asStateFlow()

    override suspend fun save(session: AuthSession) {
        _session.value = session
        persist {
            val json = Json.encodeToString(session.toStored())
            dao.save(SessionEntity(encrypted = cipher.encrypt(json.encodeToByteArray())))
        }
    }

    override suspend fun clear() {
        _session.value = null
        persist { dao.clear() }
    }

    /**
     * 암호화와 DB 쓰기는 메인 스레드를 막지 않도록 IO 스레드에서 한다.
     *
     * 디스크에 남기지 못해도 로그인·로그아웃은 막지 않는다. 이번 실행 동안은 메모리의 세션으로 그대로 동작하고,
     * 다음 실행 때 저장된 세션이 없거나(로그인 저장 실패) 지우지 못한 세션이 401로 다시 지워질 뿐이다.
     */
    private suspend fun persist(block: suspend () -> Unit) {
        try {
            withContext(Dispatchers.IO) { block() }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // 위 설명대로 무시한다.
        }
    }
}
