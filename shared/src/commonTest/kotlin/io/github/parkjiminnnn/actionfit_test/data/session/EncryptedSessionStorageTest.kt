package io.github.parkjiminnnn.actionfit_test.data.session

import io.github.parkjiminnnn.actionfit_test.domain.model.AuthSession
import io.github.parkjiminnnn.actionfit_test.domain.model.User
import io.github.parkjiminnnn.actionfit_test.domain.model.UserRole
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Instant

/** DB와 암호화는 가짜로 바꿔, 저장소가 무엇을 언제 남기는지만 확인한다. 실제 Keystore 암호화는 기기 테스트에서 확인한다. */
@OptIn(ExperimentalCoroutinesApi::class)
class EncryptedSessionStorageTest {
    private val dao = FakeSessionDao()

    private val session = session(token = "token-1")

    /** 앱에서는 앱이 살아 있는 동안의 범위를 넣는다. 테스트에서는 테스트가 끝날 때까지 유지되는 범위를 쓴다. */
    private fun TestScope.storage() = EncryptedSessionStorage(dao = dao, cipher = ReversingCipher(), scope = backgroundScope)

    @Test
    fun 저장하면_세션을_바로_보여주고_암호화해_DB에_남긴다() =
        runTest {
            val storage = storage()

            storage.save(session)

            assertEquals(session, storage.get())
            val stored = assertNotNull(dao.saved).encrypted
            assertFalse(stored.decodeToString().contains("token-1"), "DB에 평문 토큰이 남으면 안 된다")
            assertContains(ReversingCipher.decrypt(stored).decodeToString(), "token-1")
        }

    @Test
    fun 다시_저장하면_DB에는_새_세션만_남는다() =
        runTest {
            val storage = storage()

            storage.save(session)
            storage.save(session(token = "token-2"))

            val stored = ReversingCipher.decrypt(assertNotNull(dao.saved).encrypted).decodeToString()
            assertContains(stored, "token-2")
            assertFalse(stored.contains("token-1"))
        }

    @Test
    fun 지우면_세션과_DB_기록을_모두_지운다() =
        runTest {
            val storage = storage()
            storage.save(session)

            storage.clear()

            assertNull(storage.get())
            assertNull(dao.saved)
        }

    @Test
    fun 저장된_세션이_없어도_여러_번_지울_수_있다() =
        runTest {
            val storage = storage()

            storage.clear()
            storage.clear()

            assertNull(storage.get())
            assertNull(dao.saved)
        }

    @Test
    fun DB에_남기지_못해도_이번_실행_동안은_로그인_상태를_유지한다() =
        runTest {
            val storage = storage()
            dao.failOnSave = true

            storage.save(session)

            assertEquals(session, storage.get())
        }

    @Test
    fun 저장을_요청한_쪽이_취소돼도_DB_반영은_끝까지_한다() =
        runTest {
            val storage = storage()
            val gate = CompletableDeferred<Unit>().also { dao.saveGate = it }
            // 로그인 화면이 닫히면서 그 화면의 범위가 취소되는 상황
            val caller = launch { storage.save(session) }
            runCurrent()

            caller.cancel()
            gate.complete(Unit)
            runCurrent()

            assertNotNull(dao.saved)
        }

    @Test
    fun 저장이_끝나기_전에_지우면_DB에_세션이_남지_않는다() =
        runTest {
            val storage = storage()
            val gate = CompletableDeferred<Unit>().also { dao.saveGate = it }
            // 로그인 직후, DB 저장이 끝나기 전에 로그아웃하는 상황
            launch { storage.save(session) }
            runCurrent()
            launch { storage.clear() }
            runCurrent()

            gate.complete(Unit)
            runCurrent()

            assertNull(storage.get())
            assertNull(dao.saved)
        }

    @Test
    fun 다시_켜면_저장된_세션을_복호화해_불러온다() =
        runTest {
            storage().save(session)

            val restarted = storage()
            val restored = restarted.restore()

            assertEquals(session, restored)
            assertEquals(session, restarted.get())
        }

    @Test
    fun 저장된_세션이_없으면_로그아웃_상태로_시작한다() =
        runTest {
            val storage = storage()

            assertNull(storage.restore())
            assertNull(storage.get())
        }

    @Test
    fun 복호화할_수_없는_기록은_지우고_로그아웃_상태로_시작한다() =
        runTest {
            dao.saved = SessionEntity(encrypted = "손상된 기록".encodeToByteArray())
            val storage = storage()

            assertNull(storage.restore())
            assertNull(storage.get())
            assertNull(dao.saved)
        }

    @Test
    fun DB를_읽지_못하면_기록을_남긴_채_로그아웃_상태로_시작한다() =
        runTest {
            storage().save(session)
            dao.failOnGet = true
            val storage = storage()

            assertNull(storage.restore())
            assertNotNull(dao.saved)
        }

    private fun session(token: String) =
        AuthSession(
            accessToken = token,
            expiresAt = Instant.parse("2026-12-09T10:00:00Z"),
            user = User(id = "u_1", email = "user1@actionfit.test", name = "김철수", role = UserRole.USER),
        )
}

private class FakeSessionDao : SessionDao {
    var saved: SessionEntity? = null
    var failOnSave = false
    var failOnGet = false

    /** 값이 있으면 저장을 이 값이 완료될 때까지 멈춘다. 저장이 오래 걸리는 상황을 만든다. */
    var saveGate: CompletableDeferred<Unit>? = null

    override suspend fun save(entity: SessionEntity) {
        saveGate?.await()
        check(!failOnSave) { "디스크 쓰기 실패" }
        saved = entity
    }

    override suspend fun get(): SessionEntity? {
        check(!failOnGet) { "디스크 읽기 실패" }
        return saved
    }

    override suspend fun clear() {
        saved = null
    }
}

/** 바이트 순서를 뒤집는 가짜 암호화. 평문이 그대로 남지 않는지만 확인할 수 있으면 된다. */
private class ReversingCipher : SessionCipher {
    override fun encrypt(plain: ByteArray): ByteArray = plain.reversedArray()

    override fun decrypt(encrypted: ByteArray): ByteArray = Companion.decrypt(encrypted)

    companion object {
        fun decrypt(encrypted: ByteArray): ByteArray = encrypted.reversedArray()
    }
}
