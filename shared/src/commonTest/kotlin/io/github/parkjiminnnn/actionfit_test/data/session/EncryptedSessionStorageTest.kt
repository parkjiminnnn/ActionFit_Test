package io.github.parkjiminnnn.actionfit_test.data.session

import io.github.parkjiminnnn.actionfit_test.domain.model.AuthSession
import io.github.parkjiminnnn.actionfit_test.domain.model.User
import io.github.parkjiminnnn.actionfit_test.domain.model.UserRole
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Instant

/** DB와 암호화는 가짜로 바꿔, 저장소가 무엇을 언제 남기는지만 확인한다. 실제 Keystore 암호화는 기기 테스트에서 확인한다. */
class EncryptedSessionStorageTest {
    private val dao = FakeSessionDao()
    private val storage = EncryptedSessionStorage(dao = dao, cipher = ReversingCipher())

    private val session =
        AuthSession(
            accessToken = "token-1",
            expiresAt = Instant.parse("2026-12-09T10:00:00Z"),
            user = User(id = "u_1", email = "user1@actionfit.test", name = "김철수", role = UserRole.USER),
        )

    @Test
    fun 저장하면_세션을_바로_보여주고_암호화해_DB에_남긴다() =
        runTest {
            storage.save(session)

            assertEquals(session, storage.get())
            val stored = assertNotNull(dao.saved).encrypted
            assertFalse(stored.decodeToString().contains("token-1"), "DB에 평문 토큰이 남으면 안 된다")
            assertContains(ReversingCipher.decrypt(stored).decodeToString(), "token-1")
        }

    @Test
    fun 지우면_세션과_DB_기록을_모두_지운다() =
        runTest {
            storage.save(session)

            storage.clear()

            assertNull(storage.get())
            assertNull(dao.saved)
        }

    @Test
    fun DB에_남기지_못해도_이번_실행_동안은_로그인_상태를_유지한다() =
        runTest {
            dao.failOnSave = true

            storage.save(session)

            assertEquals(session, storage.get())
        }
}

private class FakeSessionDao : SessionDao {
    var saved: SessionEntity? = null
    var failOnSave = false

    override suspend fun save(entity: SessionEntity) {
        check(!failOnSave) { "디스크 쓰기 실패" }
        saved = entity
    }

    override suspend fun clear() {
        saved = null
    }
}

/** 바이트 순서를 뒤집는 가짜 암호화. 평문이 그대로 남지 않는지만 확인할 수 있으면 된다. */
private class ReversingCipher : SessionCipher {
    override fun encrypt(plain: ByteArray): ByteArray = plain.reversedArray()

    companion object {
        fun decrypt(encrypted: ByteArray): ByteArray = encrypted.reversedArray()
    }
}
