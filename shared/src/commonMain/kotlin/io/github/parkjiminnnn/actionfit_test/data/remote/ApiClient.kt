package io.github.parkjiminnnn.actionfit_test.data.remote

import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.ApiResponse
import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.ErrorResponse
import io.github.parkjiminnnn.actionfit_test.data.remote.mapper.toDomainError
import io.github.parkjiminnnn.actionfit_test.data.session.SessionStorage
import io.github.parkjiminnnn.actionfit_test.domain.error.DomainError
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.request
import io.ktor.client.statement.bodyAsText
import io.ktor.serialization.kotlinx.json.json
import kotlinx.io.IOException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * 서버와 통신하는 HTTP 클라이언트.
 *
 * - 모든 요청에 [baseUrl]을 붙이고, 로그인되어 있으면 `Authorization: Bearer <토큰>`을 붙인다.
 * - 공통 응답(`{ success, data, error }`)을 풀어 `data`만 돌려준다.
 * - 실패는 모두 [DomainError]로 바꿔 던진다.
 *
 * @param baseUrl `/`로 끝나야 한다. 요청 경로(`tasks`)가 그 뒤에 붙는다.
 * @param engine 앱 내장 Mock 서버(MockEngine)를 쓸 때 넣는다.
 *   null이면 Ktor가 의존성에 있는 플랫폼 엔진(Android는 OkHttp)을 골라 실제 네트워크로 통신한다.
 * @param requestTimeoutMillis 요청 하나를 기다리는 최대 시간. 넘으면 [DomainError.Network]. 테스트에서 짧게 줄일 수 있게 받는다.
 */
class ApiClient(
    baseUrl: String,
    private val sessionStorage: SessionStorage,
    engine: HttpClientEngine? = null,
    requestTimeoutMillis: Long = REQUEST_TIMEOUT_MILLIS,
) {
    /** 서버가 앱이 모르는 필드를 추가해도 읽을 수 있게 한다. */
    @PublishedApi
    internal val json = Json { ignoreUnknownKeys = true }

    private val config: HttpClientConfig<*>.() -> Unit = {
        // 2xx가 아니면 ResponseException을 던진다(Retrofit의 HttpException과 같은 역할).
        expectSuccess = true
        install(ContentNegotiation) { json(json) }
        // 서버가 응답하지 않으면 기다리지 않고 Network 에러로 끝낸다. 저장 중에는 뒤로 가기를 막으므로 화면에 갇히지 않게 한다.
        install(HttpTimeout) { this.requestTimeoutMillis = requestTimeoutMillis }
        // 요청마다 실행되므로, 로그인·로그아웃 직후 요청부터 바로 반영된다.
        defaultRequest {
            url(baseUrl)
            sessionStorage.get()?.let { bearerAuth(it.accessToken) }
        }
    }

    @PublishedApi
    internal val httpClient = if (engine != null) HttpClient(engine, config) else HttpClient(config)

    /** 요청을 보내고 응답의 `data`를 [T]로 돌려준다. */
    suspend inline fun <reified T> request(noinline block: HttpRequestBuilder.() -> Unit): T = request<T, T>({ it }, block)

    /**
     * 요청을 보내고 응답의 `data`를 [transform]으로 바꿔 돌려준다. 예: `request(TaskResponse::toDomain) { ... }`
     *
     * 바꾸는 중 실패도(예: 앱이 모르는 상태 값) [DomainError]로 바뀌도록 [safeApiCall] 안에서 바꾼다.
     */
    suspend inline fun <reified T, R> request(
        crossinline transform: (T) -> R,
        noinline block: HttpRequestBuilder.() -> Unit,
    ): R =
        safeApiCall {
            val body = httpClient.request(block).bodyAsText()
            val data = json.decodeFromString<ApiResponse<T>>(body).data ?: throw DomainError.Server()
            transform(data)
        }

    /** 본문이 없는 응답(204 No Content)을 받는 요청. 성공 여부만 확인한다. */
    suspend fun requestNoContent(block: HttpRequestBuilder.() -> Unit) {
        safeApiCall { httpClient.request(block) }
    }

    /** [call]에서 나는 네트워크·HTTP·응답 형식 예외를 [DomainError]로 바꿔 던진다. */
    @PublishedApi
    internal suspend fun <T> safeApiCall(call: suspend () -> T): T = runCatching { call() }.getOrElse { throw it.toDomainError() }

    /**
     * 바꿀 예외만 [DomainError]로 바꾸고, 나머지는 그대로 돌려준다.
     * [runCatching]은 코루틴 취소(`CancellationException`)까지 잡으므로, 취소는 바꾸지 않고 그대로 다시 던져야 한다.
     */
    private suspend fun Throwable.toDomainError(): Throwable =
        when (this) {
            // 4xx, 5xx. Ktor 3는 응답 본문을 메모리에 보관하므로 예외 후에도 본문을 읽을 수 있다.
            is ResponseException -> {
                parseError(response.bodyAsText()).toDomainError(response.status.value).also {
                    // 토큰이 만료되었거나 서버가 더 이상 인정하지 않으면 보관한 토큰도 지운다. 화면은 로그인 여부를 보고 로그인 화면으로 이동한다.
                    if (it is DomainError.Unauthorized) sessionStorage.clear()
                }
            }

            is IOException -> DomainError.Network(this)
            // 성공 응답인데 본문이 명세와 다른 형식(SerializationException),
            // 또는 도메인으로 바꿀 수 없는 값(모르는 enum 값, 날짜 형식 오류). 둘 다 IllegalArgumentException의 하위 타입이다.
            is IllegalArgumentException -> DomainError.Server(cause = this)
            // DomainError, 코루틴 취소, 프로그래밍 버그
            else -> this
        }

    /**
     * 실패 응답 본문에서 에러를 꺼낸다.
     *
     * - `fields` 형식이 명세와 달라 전체를 읽지 못하면(예: 과제 부록 A의 문자열 메시지) `code`와 `message`만 다시 읽는다.
     *   그러면 `fields`는 null이 되고, 에러 코드로는 그대로 판단할 수 있다.
     * - JSON이 아니면(예: 게이트웨이의 HTML 에러 페이지) null을 돌려주고, 그러면 상태 코드로 판단한다.
     */
    private fun parseError(body: String): ErrorResponse? =
        runCatching { json.decodeFromString<ApiResponse<JsonElement>>(body).error }
            .recoverCatching { parseCodeOnly(body) }
            .getOrNull()

    private fun parseCodeOnly(body: String): ErrorResponse? {
        val error = json.parseToJsonElement(body).jsonObject["error"]?.jsonObject ?: return null
        return ErrorResponse(
            code = error.getValue("code").jsonPrimitive.content,
            message = error["message"]?.jsonPrimitive?.content.orEmpty(),
        )
    }

    companion object {
        /** 실서버 응답을 기다리는 기본 최대 시간. */
        const val REQUEST_TIMEOUT_MILLIS = 15_000L
    }
}
