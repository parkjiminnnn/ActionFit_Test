package io.github.parkjiminnnn.actionfit_test.data.repository

import io.github.parkjiminnnn.actionfit_test.data.mock.MockServer
import io.github.parkjiminnnn.actionfit_test.data.remote.ApiClient
import io.github.parkjiminnnn.actionfit_test.data.session.InMemorySessionStorage
import io.github.parkjiminnnn.actionfit_test.domain.error.DomainError
import io.github.parkjiminnnn.actionfit_test.domain.model.AuthSession
import io.github.parkjiminnnn.actionfit_test.domain.model.User
import io.github.parkjiminnnn.actionfit_test.domain.model.UserRole
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.flow.first
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

class AuthRepositoryImplTest {
    private val now = Instant.parse("2026-12-08T00:00:00Z")
    private val clock =
        object : Clock {
            override fun now(): Instant = now
        }
    private val sessionStorage = InMemorySessionStorage()
    private val repository =
        AuthRepositoryImpl(
            api = ApiClient(MockServer.BASE_URL, sessionStorage, MockServer(clock).engine),
            sessionStorage = sessionStorage,
            clock = clock,
        )

    @Test
    fun 로그인하면_세션을_보관하고_돌려준다() =
        runTest {
            val session = repository.login("admin@actionfit.test", "admin1234")

            assertEquals(now + 1.hours, session.expiresAt)
            assertEquals(UserRole.ADMIN, session.user.role)
            assertEquals(session, sessionStorage.get())
        }

    @Test
    fun 로그인에_실패하면_세션을_보관하지_않는다() =
        runTest {
            assertFailsWith<DomainError.InvalidCredentials> { repository.login("user1@actionfit.test", "wrong") }

            assertNull(sessionStorage.get())
        }

    @Test
    fun 로그인하면_이후_요청에_토큰이_붙는다() =
        runTest {
            repository.login("user1@actionfit.test", "password1")

            assertEquals("김철수", repository.currentUser().name)
        }

    @Test
    fun 로그아웃하면_세션을_지우고_이후_요청은_Unauthorized() =
        runTest {
            repository.login("user1@actionfit.test", "password1")

            repository.logout()

            assertNull(sessionStorage.get())
            assertFailsWith<DomainError.Unauthorized> { repository.currentUser() }
        }

    @Test
    fun 로그인_여부는_로그인과_로그아웃을_따라간다() =
        runTest {
            assertFalse(repository.isLoggedIn.first())

            repository.login("user1@actionfit.test", "password1")
            assertTrue(repository.isLoggedIn.first())

            repository.logout()
            assertFalse(repository.isLoggedIn.first())
        }

    @Test
    fun 저장된_세션이_유효하면_로그인_상태로_시작한다() =
        runTest {
            sessionStorage.save(session(expiresAt = now + 1.hours))

            assertTrue(repository.restoreSession())
            assertTrue(repository.isLoggedIn.first())
        }

    @Test
    fun 저장된_세션이_없으면_로그아웃_상태로_시작한다() =
        runTest {
            assertFalse(repository.restoreSession())
            assertFalse(repository.isLoggedIn.first())
        }

    @Test
    fun 저장된_세션이_만료됐으면_지우고_로그아웃_상태로_시작한다() =
        runTest {
            sessionStorage.save(session(expiresAt = now))

            assertFalse(repository.restoreSession())
            assertNull(sessionStorage.get())
        }

    private fun session(expiresAt: Instant) =
        AuthSession(
            accessToken = "token",
            expiresAt = expiresAt,
            user = User(id = "u_1", email = "user1@actionfit.test", name = "김철수", role = UserRole.USER),
        )
}
