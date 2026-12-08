package io.github.parkjiminnnn.actionfit_test.data.mock

import io.github.parkjiminnnn.actionfit_test.data.remote.dto.request.LoginRequest
import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.ApiResponse
import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.ErrorResponse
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
 * 실제 네트워크 대신 [engine]으로 요청을 받아, 메모리의 데이터로 API 명세대로 응답한다.
 * 데이터는 앱 프로세스가 끝나면 사라진다.
 *
 * @param clock 토큰 만료 판단 등에 쓰는 현재 시각. 테스트에서 시간을 옮길 수 있게 받는다.
 */
class MockServer(
    clock: Clock = Clock.System,
) {
    private val json = Json { ignoreUnknownKeys = true }

    /** 요청이 동시에 들어와도 데이터가 꼬이지 않게 한 번에 하나씩 처리한다. */
    private val mutex = Mutex()

    private val auth = MockAuthApi(clock)

    /** [io.github.parkjiminnnn.actionfit_test.data.remote.ApiClient]에 넣을 엔진. */
    val engine: HttpClientEngine = MockEngine { request -> handle(request) }

    private suspend fun MockRequestHandleScope.handle(request: HttpRequestData): HttpResponseData {
        val (status, body) =
            try {
                mutex.withLock { route(request) }
            } catch (e: MockApiException) {
                e.status to error(e.code, e.message)
            } catch (e: SerializationException) {
                HttpStatusCode.BadRequest to error(ErrorResponse.VALIDATION_ERROR, "요청 형식이 올바르지 않습니다.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // 실서버처럼, 처리 중 예상하지 못한 오류는 500으로 응답한다.
                HttpStatusCode.InternalServerError to error(ErrorResponse.INTERNAL_ERROR, "서버 오류가 발생했습니다.")
            }
        return respond(body, status, headersOf(HttpHeaders.ContentType, "application/json"))
    }

    /** 경로와 메서드로 API를 찾아 실행하고, 상태 코드와 응답 본문을 돌려준다. */
    private suspend fun route(request: HttpRequestData): Pair<HttpStatusCode, String> {
        val path = request.url.encodedPath.removePrefix(BASE_PATH)
        return when (request.method to path) {
            HttpMethod.Post to "auth/login" -> HttpStatusCode.OK to ok(auth.login(request.decode<LoginRequest>()))
            HttpMethod.Get to "auth/me" -> HttpStatusCode.OK to ok(auth.me(request.headers))
            else -> throw MockApiException(HttpStatusCode.NotFound, ErrorResponse.NOT_FOUND, "존재하지 않는 API입니다.")
        }
    }

    private suspend inline fun <reified T> HttpRequestData.decode(): T = json.decodeFromString(body.toByteArray().decodeToString())

    private inline fun <reified T> ok(data: T): String = json.encodeToString(ApiResponse(success = true, data = data))

    private fun error(
        code: String,
        message: String,
    ): String = json.encodeToString(ApiResponse<JsonElement>(success = false, error = ErrorResponse(code = code, message = message)))

    companion object {
        /** Mock 서버를 쓸 때 [io.github.parkjiminnnn.actionfit_test.data.remote.ApiClient]에 넣을 주소. 명세의 `{BASE_URL}/api/v1`. */
        const val BASE_URL = "https://mock.actionfit.test/api/v1/"

        private val BASE_PATH = Url(BASE_URL).encodedPath
    }
}
