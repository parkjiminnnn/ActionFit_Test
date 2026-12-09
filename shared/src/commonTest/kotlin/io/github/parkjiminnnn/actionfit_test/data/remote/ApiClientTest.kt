package io.github.parkjiminnnn.actionfit_test.data.remote

import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.UserResponse
import io.github.parkjiminnnn.actionfit_test.data.session.InMemorySessionStorage
import io.github.parkjiminnnn.actionfit_test.domain.error.DomainError
import io.github.parkjiminnnn.actionfit_test.domain.model.AuthSession
import io.github.parkjiminnnn.actionfit_test.domain.model.User
import io.github.parkjiminnnn.actionfit_test.domain.model.UserRole
import io.github.parkjiminnnn.actionfit_test.domain.validation.FieldError
import io.github.parkjiminnnn.actionfit_test.domain.validation.TaskField
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.client.request.url
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

class ApiClientTest {
    private val sessionStorage = InMemorySessionStorage()
    private val requests = mutableListOf<HttpRequestData>()

    private fun client(handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData) =
        ApiClient(
            engine =
                MockEngine { request ->
                    requests += request
                    handler(request)
                },
            baseUrl = "https://api.test/",
            sessionStorage = sessionStorage,
        )

    private fun MockRequestHandleScope.json(
        body: String,
        status: HttpStatusCode = HttpStatusCode.OK,
    ) = respond(body, status, headersOf(HttpHeaders.ContentType, "application/json"))

    private fun MockRequestHandleScope.error(
        status: HttpStatusCode,
        code: String,
        fields: String? = null,
    ) = json(
        """{ "success": false, "error": { "code": "$code", "message": "실패"${fields?.let { ", \"fields\": $it" }.orEmpty()} } }""",
        status,
    )

    private val userJson = """{ "success": true, "data": { "id": "u_001", "email": "user1@test.com", "name": "김철수", "role": "user" } }"""

    @Test
    fun 성공_응답의_data를_돌려준다() =
        runTest {
            val user = client { json(userJson) }.request<UserResponse> { url("auth/me") }

            assertEquals("u_001", user.id)
        }

    @Test
    fun 요청_경로는_baseUrl_뒤에_붙는다() =
        runTest {
            client { json(userJson) }.request<UserResponse> { url("auth/me") }

            assertEquals("https://api.test/auth/me", requests.single().url.toString())
        }

    @Test
    fun 로그인_전에는_토큰을_보내지_않는다() =
        runTest {
            client { json(userJson) }.request<UserResponse> { url("auth/me") }

            assertNull(requests.single().headers[HttpHeaders.Authorization])
        }

    @Test
    fun 로그인_후에는_요청마다_최신_토큰을_보낸다() =
        runTest {
            val client = client { json(userJson) }

            sessionStorage.save(session("token-1"))
            client.request<UserResponse> { url("auth/me") }
            sessionStorage.clear()
            client.request<UserResponse> { url("auth/me") }

            assertEquals("Bearer token-1", requests[0].headers[HttpHeaders.Authorization])
            assertNull(requests[1].headers[HttpHeaders.Authorization])
        }

    @Test
    fun 에러_코드를_DomainError로_바꾼다() =
        runTest {
            suspend fun failWith(
                status: HttpStatusCode,
                code: String,
            ) = assertFailsWith<DomainError> { client { error(status, code) }.request<UserResponse> { url("x") } }

            assertEquals(DomainError.InvalidCredentials::class, failWith(HttpStatusCode.Unauthorized, "INVALID_CREDENTIALS")::class)
            assertEquals(DomainError.Unauthorized::class, failWith(HttpStatusCode.Unauthorized, "UNAUTHORIZED")::class)
            assertEquals(DomainError.Forbidden::class, failWith(HttpStatusCode.Forbidden, "FORBIDDEN")::class)
            assertEquals(DomainError.NotFound::class, failWith(HttpStatusCode.NotFound, "NOT_FOUND")::class)
        }

    @Test
    fun 토큰이_만료되면_보관한_세션을_지운다() =
        runTest {
            sessionStorage.save(session("expired"))

            assertFailsWith<DomainError.Unauthorized> {
                client { error(HttpStatusCode.Unauthorized, "UNAUTHORIZED") }.request<UserResponse> { url("x") }
            }

            assertNull(sessionStorage.get())
        }

    @Test
    fun 토큰_만료가_아닌_실패는_세션을_지우지_않는다() =
        runTest {
            sessionStorage.save(session("valid"))

            assertFailsWith<DomainError.NotFound> {
                client { error(HttpStatusCode.NotFound, "NOT_FOUND") }.request<UserResponse> { url("x") }
            }

            assertEquals("valid", sessionStorage.get()?.accessToken)
        }

    @Test
    fun 검증_실패는_필드별_에러로_바꾼다() =
        runTest {
            val fields = """{ "title": { "code": "REQUIRED", "message": "제목을 입력하세요" } }"""

            val error =
                assertFailsWith<DomainError.Validation> {
                    client { error(HttpStatusCode.BadRequest, "VALIDATION_ERROR", fields) }.request<UserResponse> { url("x") }
                }

            assertEquals(mapOf(TaskField.TITLE to FieldError.Required), error.fields)
        }

    @Test
    fun 필드별_에러가_과제_부록_A처럼_문자열이어도_검증_실패로_바꾼다() =
        runTest {
            val fields = """{ "title": "제목을 입력하세요" }"""

            val error =
                assertFailsWith<DomainError.Validation> {
                    client { error(HttpStatusCode.BadRequest, "VALIDATION_ERROR", fields) }.request<UserResponse> { url("x") }
                }

            assertTrue(error.fields.isEmpty())
        }

    @Test
    fun 모르는_에러_코드는_Server로_바꾸고_코드를_남긴다() =
        runTest {
            val error =
                assertFailsWith<DomainError.Server> {
                    client { error(HttpStatusCode.InternalServerError, "INTERNAL_ERROR") }.request<UserResponse> { url("x") }
                }

            assertEquals("INTERNAL_ERROR", error.code)
        }

    @Test
    fun 실패_본문이_JSON이_아니면_상태_코드로_판단한다() =
        runTest {
            assertFailsWith<DomainError.NotFound> {
                client { respond("<html>Not Found</html>", HttpStatusCode.NotFound) }.request<UserResponse> { url("x") }
            }
            assertFailsWith<DomainError.Server> {
                client { respond("<html>Bad Gateway</html>", HttpStatusCode.BadGateway) }.request<UserResponse> { url("x") }
            }
        }

    @Test
    fun 응답을_받지_못하면_Network() =
        runTest {
            assertFailsWith<DomainError.Network> {
                client { throw IOException("연결 실패") }.request<UserResponse> { url("x") }
            }
        }

    @Test
    fun 응답이_제한_시간을_넘으면_Network() =
        runTest {
            val client =
                ApiClient(
                    baseUrl = "https://api.test/",
                    sessionStorage = sessionStorage,
                    engine = MockEngine { awaitCancellation() },
                    requestTimeoutMillis = 100,
                )

            assertFailsWith<DomainError.Network> { client.request<UserResponse> { url("x") } }
        }

    @Test
    fun 성공_본문의_형식이_다르면_Server() =
        runTest {
            assertFailsWith<DomainError.Server> {
                client { json("""{ "success": true, "data": { "id": 1 } }""") }.request<UserResponse> { url("x") }
            }
        }

    @Test
    fun 요청이_취소되면_DomainError로_바꾸지_않는다() =
        runTest {
            val started = CompletableDeferred<Unit>()
            val job =
                launch {
                    client {
                        started.complete(Unit)
                        awaitCancellation()
                    }.request<UserResponse> { url("x") }
                }
            var cause: Throwable? = null
            job.invokeOnCompletion { cause = it }

            started.await()
            job.cancelAndJoin()

            assertTrue(cause is CancellationException, "취소가 아닌 예외로 끝남: $cause")
        }

    private fun session(token: String) =
        AuthSession(
            accessToken = token,
            expiresAt = Instant.parse("2026-12-09T00:00:00Z"),
            user = User(id = "u_001", email = "user1@test.com", name = "김철수", role = UserRole.USER),
        )
}
