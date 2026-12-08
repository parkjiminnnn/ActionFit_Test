package io.github.parkjiminnnn.actionfit_test.data.remote

import io.github.parkjiminnnn.actionfit_test.data.session.InMemorySessionStorage
import io.ktor.client.engine.okhttp.OkHttpEngine
import kotlin.test.Test
import kotlin.test.assertIs

/**
 * 실제 안드로이드 런타임에서도 엔진을 넣지 않으면 OkHttp 엔진을 고르는지 확인한다.
 * Ktor는 APK 안의 `META-INF/services` 등록을 읽어 엔진을 찾으므로, JVM 호스트 테스트와 따로 확인한다.
 */
class ApiClientEngineDeviceTest {
    @Test
    fun 엔진을_넣지_않으면_기기에서도_OkHttp_엔진을_쓴다() {
        val api = ApiClient("https://api.test/", InMemorySessionStorage())

        assertIs<OkHttpEngine>(api.httpClient.engine)
    }
}
