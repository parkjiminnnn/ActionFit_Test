package io.github.parkjiminnnn.actionfit_test.data.remote

import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

/** 요청 본문을 JSON으로 보낸다. `Content-Type`을 지정해야 ContentNegotiation이 [body]를 JSON으로 바꾼다. */
inline fun <reified B> HttpRequestBuilder.jsonBody(body: B) {
    contentType(ContentType.Application.Json)
    setBody(body)
}
