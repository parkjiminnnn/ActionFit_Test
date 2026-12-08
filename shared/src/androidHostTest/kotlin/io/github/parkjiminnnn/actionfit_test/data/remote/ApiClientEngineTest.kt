package io.github.parkjiminnnn.actionfit_test.data.remote

import io.github.parkjiminnnn.actionfit_test.data.session.InMemorySessionStorage
import io.ktor.client.engine.okhttp.OkHttpEngine
import kotlin.test.Test
import kotlin.test.assertIs

/** 실서버 모드에서 엔진을 넣지 않으면, Ktor가 Android 의존성에 있는 OkHttp 엔진을 고르는지 확인한다. */
class ApiClientEngineTest {
    @Test
    fun 엔진을_넣지_않으면_OkHttp_엔진을_쓴다() {
        val api = ApiClient("https://api.test/", InMemorySessionStorage())

        assertIs<OkHttpEngine>(api.httpClient.engine)
    }
}
