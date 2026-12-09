package io.github.parkjiminnnn.actionfit_test.data.session

import io.github.parkjiminnnn.actionfit_test.domain.model.AuthSession
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import kotlin.coroutines.cancellation.CancellationException

/**
 * 로그인 세션을 암호화해 앱 DB에 저장하는 세션 저장소.
 *
 * 요청과 화면이 읽는 값은 메모리([session])에 두고, 저장·삭제할 때 DB에도 반영한다.
 * DB에는 세션 전체를 암호화한 바이트만 남으므로, DB 파일을 꺼내도 토큰을 읽을 수 없다.
 *
 * 앱 전체에서 하나만 만들어 공유해야 한다(수동 DI 컨테이너가 하나만 생성).
 *
 * @param scope DB 반영을 실행할 범위. 앱이 살아 있는 동안 유지되는 범위를 넣는다.
 * 호출한 화면의 범위에서 실행하면, 로그인·로그아웃 직후 그 화면이 닫히면서 DB 반영이 취소될 수 있다.
 */
class EncryptedSessionStorage(
    private val dao: SessionDao,
    private val cipher: SessionCipher,
    private val scope: CoroutineScope,
) : SessionStorage {
    private val _session = MutableStateFlow<AuthSession?>(null)
    override val session: StateFlow<AuthSession?> = _session.asStateFlow()

    /** DB 반영을 한 번에 하나씩 실행한다. */
    private val writeLock = Mutex()

    override suspend fun restore(): AuthSession? = scope.async { writeLock.withLock { load() } }.await()

    override suspend fun save(session: AuthSession) {
        _session.value = session
        persist()
    }

    override suspend fun clear() {
        _session.value = null
        persist()
    }

    /**
     * 지금 메모리의 세션을 DB에 반영하고 끝날 때까지 기다린다.
     *
     * 반영은 [scope]에서 하므로 호출한 쪽이 취소되어도 끝까지 실행된다.
     * 넘겨받은 값이 아니라 잠금을 잡은 순간의 메모리 값을 쓰므로, 저장·삭제가 겹쳐 실행 순서가 바뀌어도
     * 마지막 반영은 마지막 메모리 값을 쓴다. DB는 결국 메모리와 같아진다.
     */
    private suspend fun persist() {
        scope.launch { writeLock.withLock { writeCurrent() } }.join()
    }

    /**
     * DB의 세션을 읽어 메모리에 올린다. 저장·삭제와 겹치지 않도록 같은 잠금 안에서 부른다.
     *
     * 이미 메모리에 세션이 있으면(이번 실행에서 로그인했거나 이미 불러왔으면) 그대로 쓴다.
     * DB를 읽지 못하면 이번에는 로그아웃 상태로 시작하고 기록은 남겨 둔다. 다음 실행 때 다시 읽을 수 있다.
     * 복호화나 변환에 실패하면(Keystore 키가 지워짐, 기록 손상 등) 다시 읽어도 같으므로 기록을 지운다.
     */
    private suspend fun load(): AuthSession? {
        _session.value?.let { return it }
        val entity =
            try {
                dao.get()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            } ?: return null
        val session =
            try {
                Json.decodeFromString<StoredSession>(cipher.decrypt(entity.encrypted).decodeToString()).toDomain()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                clearUnreadable()
                return null
            }
        _session.value = session
        return session
    }

    private suspend fun clearUnreadable() {
        try {
            dao.clear()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // 지우지 못해도 다음 실행 때 다시 읽기에 실패해 같은 처리를 한다.
        }
    }

    /**
     * 디스크에 남기지 못해도 로그인·로그아웃은 막지 않는다. 이번 실행 동안은 메모리의 세션으로 그대로 동작하고,
     * 다음 실행 때 저장된 세션이 없거나(로그인 저장 실패) 지우지 못한 세션이 401로 다시 지워질 뿐이다.
     */
    private suspend fun writeCurrent() {
        try {
            val current = _session.value
            if (current == null) {
                dao.clear()
            } else {
                val json = Json.encodeToString(current.toStored())
                dao.save(SessionEntity(encrypted = cipher.encrypt(json.encodeToByteArray())))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // 위 설명대로 무시한다.
        }
    }
}
