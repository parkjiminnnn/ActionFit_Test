package io.github.parkjiminnnn.actionfit_test.data.mock

import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.ApiResponse
import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.ErrorResponse
import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.FieldErrorResponse
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.Url
import io.ktor.http.headersOf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlin.time.Clock

/**
 * 앱에 내장된 Mock 서버.
 *
 * 실제 네트워크 대신 [engine]으로 요청을 받아, [store]의 데이터로 API 명세대로 응답한다.
 *
 * @param clock 토큰 만료 판단 등에 쓰는 현재 시각. 테스트에서 시간을 옮길 수 있게 받는다.
 * @param store 데이터를 보관하는 곳. 테스트는 기본값(메모리)을 써서 테스트마다 초기 데이터로 시작한다.
 */
class MockServer(
    clock: Clock = Clock.System,
    store: MockStore = InMemoryMockStore(),
) {
    private val json = Json { ignoreUnknownKeys = true }

    /** 요청이 동시에 들어와도 데이터가 꼬이지 않게 한 번에 하나씩 처리한다. */
    private val mutex = Mutex()

    private val auth = MockAuthApi(clock, store)
    private val tasks = MockTaskApi(clock, store)

    /** [io.github.parkjiminnnn.actionfit_test.data.remote.ApiClient]에 넣을 엔진. */
    val engine: HttpClientEngine = MockEngine { request -> handle(request) }

    private suspend fun MockRequestHandleScope.handle(request: HttpRequestData): HttpResponseData {
        val response =
            runCatching { mutex.withLock { route(request) } }
                .getOrElse { it.toErrorResponse() }
        return respond(
            content = response.body,
            status = response.status,
            headers = headersOf(HttpHeaders.ContentType, "application/json"),
        )
    }

    /** 경로로 담당 API를 찾는다. */
    private suspend fun route(request: HttpRequestData): MockResponse {
        val path = request.url.encodedPath.removePrefix(BASE_PATH)
        val method = request.method
        return when {
            method == HttpMethod.Post && path == "auth/login" -> ok(auth.login(request.decode()))
            method == HttpMethod.Get && path == "auth/me" -> ok(auth.me(request.headers))
            path == "tasks" -> routeTasks(request)
            path.startsWith("tasks/") -> routeTaskById(request, id = path.removePrefix("tasks/"))
            else -> throw notFound()
        }
    }

    /** `/tasks`: 목록, 생성. 로그인이 필요하다. */
    private suspend fun routeTasks(request: HttpRequestData): MockResponse {
        val user = auth.authenticate(request.headers)
        return when (request.method) {
            HttpMethod.Get -> ok(tasks.list(user, request.url.parameters))
            HttpMethod.Post -> ok(tasks.create(user, request.decode()), HttpStatusCode.Created)
            else -> throw notFound()
        }
    }

    /** `/tasks/:id`: 상세, 수정, 삭제. 로그인이 필요하다. */
    private suspend fun routeTaskById(
        request: HttpRequestData,
        id: String,
    ): MockResponse {
        val user = auth.authenticate(request.headers)
        return when (request.method) {
            HttpMethod.Get -> ok(tasks.get(user, id))
            HttpMethod.Patch -> ok(tasks.update(user, id, request.decode()))
            HttpMethod.Delete -> noContent { tasks.delete(user, id) }
            else -> throw notFound()
        }
    }

    /** 처리 중 난 예외를 실패 응답으로 바꾼다. */
    private fun Throwable.toErrorResponse(): MockResponse =
        when (this) {
            // 코루틴 취소는 응답으로 바꾸지 않고 그대로 다시 던진다.
            is CancellationException -> {
                throw this
            }

            // API가 의도한 실패(401, 404, 400 등)
            is MockApiException -> {
                error(status = status, code = code, message = message, fields = fields)
            }

            // 요청 본문이 JSON이 아니거나 필수 필드가 없음
            is SerializationException -> {
                error(
                    status = HttpStatusCode.BadRequest,
                    code = ErrorResponse.VALIDATION_ERROR,
                    message = "요청 형식이 올바르지 않습니다.",
                )
            }

            // 실서버처럼, 예상하지 못한 오류는 500으로 응답한다.
            else -> {
                error(
                    status = HttpStatusCode.InternalServerError,
                    code = ErrorResponse.INTERNAL_ERROR,
                    message = "서버 오류가 발생했습니다.",
                )
            }
        }

    private fun notFound() = MockApiException(HttpStatusCode.NotFound, ErrorResponse.NOT_FOUND, "존재하지 않는 API입니다.")

    private suspend inline fun <reified T> HttpRequestData.decode(): T = json.decodeFromString(body.toByteArray().decodeToString())

    /** 성공 응답 `{ "success": true, "data": ... }` */
    private inline fun <reified T> ok(
        data: T,
        status: HttpStatusCode = HttpStatusCode.OK,
    ) = MockResponse(status, json.encodeToString(ApiResponse(success = true, data = data)))

    /** 본문 없는 성공 응답(204). [action]을 실행한 뒤 응답한다. */
    private inline fun noContent(action: () -> Unit): MockResponse {
        action()
        return MockResponse(HttpStatusCode.NoContent, body = "")
    }

    /** 실패 응답 `{ "success": false, "error": { ... } }` */
    private fun error(
        status: HttpStatusCode,
        code: String,
        message: String,
        fields: Map<String, FieldErrorResponse>? = null,
    ): MockResponse {
        val error = ErrorResponse(code = code, message = message, fields = fields)
        return MockResponse(
            status,
            json.encodeToString(ApiResponse<JsonElement>(success = false, error = error)),
        )
    }

    /** 보낼 응답의 상태 코드와 본문. */
    private data class MockResponse(
        val status: HttpStatusCode,
        val body: String,
    )

    companion object {
        /** Mock 서버를 쓸 때 [io.github.parkjiminnnn.actionfit_test.data.remote.ApiClient]에 넣을 주소. 명세의 `{BASE_URL}/api/v1`. */
        const val BASE_URL = "https://mock.actionfit.test/api/v1/"

        private val BASE_PATH = Url(BASE_URL).encodedPath
    }
}
