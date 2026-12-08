package io.github.parkjiminnnn.actionfit_test.data.mock

import io.github.parkjiminnnn.actionfit_test.data.remote.ApiClient
import io.github.parkjiminnnn.actionfit_test.data.remote.dto.request.LoginRequest
import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.LoginResponse
import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.UserResponse
import io.github.parkjiminnnn.actionfit_test.data.remote.mapper.toDomain
import io.github.parkjiminnnn.actionfit_test.data.session.InMemorySessionStorage
import io.github.parkjiminnnn.actionfit_test.domain.error.DomainError
import io.ktor.client.request.setBody
import io.ktor.client.request.url
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

/** 실제 [ApiClient]로 Mock 서버에 요청해, 앱이 받는 결과를 확인한다. */
class MockAuthApiTest {
    private val clock = TestClock(Instant.parse("2026-12-08T00:00:00Z"))
    private val sessionStorage = InMemorySessionStorage()
    private val api = ApiClient(MockServer(clock).engine, MockServer.BASE_URL, sessionStorage)

    private suspend fun login(
        email: String,
        password: String,
    ): LoginResponse =
        api.request {
            method = HttpMethod.Post
            url("auth/login")
            contentType(ContentType.Application.Json)
            setBody(LoginRequest(email, password))
        }

    private suspend fun me(): UserResponse = api.request { url("auth/me") }

    /** 로그인하고 받은 세션을 앱처럼 저장한다. */
    private suspend fun loginAndSave() {
        sessionStorage.save(login("user1@actionfit.test", "password1").toDomain(clock.now()))
    }

    @Test
    fun 로그인하면_토큰과_사용자를_준다() =
        runTest {
            val response = login("user1@actionfit.test", "password1")

            assertEquals(3600, response.expiresIn)
            assertEquals("u_1", response.user.id)
            assertEquals("user", response.user.role)
        }

    @Test
    fun 비밀번호가_틀리면_InvalidCredentials() =
        runTest {
            assertFailsWith<DomainError.InvalidCredentials> { login("user1@actionfit.test", "wrong") }
        }

    @Test
    fun 없는_이메일이면_InvalidCredentials() =
        runTest {
            assertFailsWith<DomainError.InvalidCredentials> { login("nobody@actionfit.test", "password1") }
        }

    @Test
    fun 다시_로그인하면_다른_토큰을_준다() =
        runTest {
            val first = login("user1@actionfit.test", "password1")
            val second = login("user1@actionfit.test", "password1")

            assertEquals(false, first.accessToken == second.accessToken)
        }

    @Test
    fun 로그인한_토큰으로_내_정보를_조회한다() =
        runTest {
            loginAndSave()

            assertEquals("김철수", me().name)
        }

    @Test
    fun 토큰이_없으면_Unauthorized() =
        runTest {
            assertFailsWith<DomainError.Unauthorized> { me() }
        }

    @Test
    fun 만료된_토큰이면_Unauthorized() =
        runTest {
            loginAndSave()
            clock.now += 3600.seconds

            assertFailsWith<DomainError.Unauthorized> { me() }
        }

    @Test
    fun 만료_직전까지는_통과한다() =
        runTest {
            loginAndSave()
            clock.now += 3599.seconds

            assertEquals("u_1", me().id)
        }

    @Test
    fun 없는_API는_NotFound() =
        runTest {
            assertFailsWith<DomainError.NotFound> { api.request<UserResponse> { url("unknown") } }
        }

    @Test
    fun 요청_형식이_틀리면_Validation() =
        runTest {
            assertFailsWith<DomainError.Validation> {
                api.request<LoginResponse> {
                    method = HttpMethod.Post
                    url("auth/login")
                    contentType(ContentType.Application.Json)
                    setBody("""{ "email": "user1@actionfit.test" }""")
                }
            }
        }

    private class TestClock(
        var now: Instant,
    ) : Clock {
        override fun now(): Instant = now
    }
}
