package io.github.parkjiminnnn.actionfit_test.data.remote

import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.ApiResponse
import io.github.parkjiminnnn.actionfit_test.data.remote.mapper.toDomainError
import io.github.parkjiminnnn.actionfit_test.data.session.SessionStorage
import io.github.parkjiminnnn.actionfit_test.domain.error.DomainError
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.request
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.serializer

/**
 * 서버와 통신하는 HTTP 클라이언트.
 *
 * - 모든 요청에 [baseUrl]을 붙이고, 로그인되어 있으면 `Authorization: Bearer <토큰>`을 붙인다.
 * - 공통 응답(`{ success, data, error }`)을 풀어 `data`만 돌려준다.
 * - 실패는 모두 [DomainError]로 바꿔 던진다.
 *
 * @param engine 실제 네트워크(OkHttp) 또는 앱 내장 Mock 서버(MockEngine).
 * @param baseUrl `/`로 끝나야 한다. 요청 경로(`tasks`)가 그 뒤에 붙는다.
 */
class ApiClient(
    engine: HttpClientEngine,
    baseUrl: String,
    sessionStorage: SessionStorage,
) {
    /** 서버가 앱이 모르는 필드를 추가해도 읽을 수 있게 한다. */
    @PublishedApi
    internal val json = Json { ignoreUnknownKeys = true }

    private val httpClient =
        HttpClient(engine) {
            install(ContentNegotiation) { json(json) }
            // 요청마다 실행되므로, 로그인·로그아웃 직후 요청부터 바로 반영된다.
            defaultRequest {
                url(baseUrl)
                sessionStorage.get()?.let { bearerAuth(it.accessToken) }
            }
        }

    /** 요청을 보내고 응답의 `data`를 [T]로 돌려준다. */
    suspend inline fun <reified T> request(noinline block: HttpRequestBuilder.() -> Unit): T {
        val (status, body) = execute(block)
        val response =
            try {
                json.decodeFromString(ApiResponse.serializer(serializer<T>()), body)
            } catch (e: SerializationException) {
                // 본문이 명세와 다른 형식
                throw DomainError.Server(cause = e)
            }
        if (!response.success) throw response.error.toDomainError(status)
        return response.data ?: throw DomainError.Server()
    }

    /**
     * 요청을 보내고 성공이면 상태 코드와 본문을 돌려준다.
     * 응답을 받지 못하면 [DomainError.Network], 실패 응답이면 그에 맞는 [DomainError]를 던진다.
     */
    @PublishedApi
    internal suspend fun execute(block: HttpRequestBuilder.() -> Unit): Pair<Int, String> {
        val (status, body) =
            try {
                val response = httpClient.request(block)
                response.status to response.bodyAsText()
            } catch (e: IOException) {
                throw DomainError.Network(e)
            }
        if (!status.isSuccess()) throw parseError(body).toDomainError(status.value)
        return status.value to body
    }

    /** 실패 응답 본문에서 에러를 꺼낸다. JSON이 아니면(예: 게이트웨이의 HTML 에러 페이지) null. */
    private fun parseError(body: String) =
        try {
            json.decodeFromString(ApiResponse.serializer(JsonElement.serializer()), body).error
        } catch (e: SerializationException) {
            null
        }
}
