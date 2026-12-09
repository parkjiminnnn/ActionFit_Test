package io.github.parkjiminnnn.actionfit_test.di

import io.github.parkjiminnnn.actionfit_test.data.mock.InMemoryMockStore
import io.github.parkjiminnnn.actionfit_test.data.mock.MockServer
import io.github.parkjiminnnn.actionfit_test.data.mock.MockStore
import io.github.parkjiminnnn.actionfit_test.data.remote.ApiClient
import io.github.parkjiminnnn.actionfit_test.data.repository.AuthRepositoryImpl
import io.github.parkjiminnnn.actionfit_test.data.repository.TaskRepositoryImpl
import io.github.parkjiminnnn.actionfit_test.data.session.InMemorySessionStorage
import io.github.parkjiminnnn.actionfit_test.data.session.SessionStorage
import io.github.parkjiminnnn.actionfit_test.domain.repository.AuthRepository
import io.github.parkjiminnnn.actionfit_test.domain.repository.TaskRepository
import io.ktor.client.engine.HttpClientEngine

/**
 * 수동 DI 컨테이너. 앱 전체에서 하나씩만 있어야 하는 객체를 만들어 들고 있다.
 *
 * Application이 하나만 만든다. Activity에서 만들면 화면 회전 때마다 새로 만들어져
 * 로그인 세션과 Mock 서버 데이터가 사라지기 때문이다.
 */
class AppContainer internal constructor(
    baseUrl: String,
    engine: HttpClientEngine? = null,
    sessionStorage: SessionStorage = InMemorySessionStorage(),
) {
    private val apiClient = ApiClient(baseUrl, sessionStorage, engine)

    val authRepository: AuthRepository = AuthRepositoryImpl(apiClient, sessionStorage)
    val taskRepository: TaskRepository = TaskRepositoryImpl(apiClient)

    companion object {
        /**
         * 앱 내장 Mock 서버와 통신한다. 네트워크를 쓰지 않는다.
         *
         * @param sessionStorage 앱은 암호화 저장소를 넣는다. 테스트는 기본값(메모리)을 쓴다.
         * @param mockStore Mock 서버의 데이터 저장소. 앱은 Room 저장소를 넣어 앱을 다시 켜도 데이터가 남게 한다. 테스트는 기본값(메모리)을 쓴다.
         */
        fun mock(
            sessionStorage: SessionStorage = InMemorySessionStorage(),
            mockStore: MockStore = InMemoryMockStore(),
        ): AppContainer = AppContainer(MockServer.BASE_URL, MockServer(store = mockStore).engine, sessionStorage)

        /** 실서버와 통신한다. [baseUrl]은 `/`로 끝나야 한다. 예: `https://api.example.com/api/v1/` */
        fun real(
            baseUrl: String,
            sessionStorage: SessionStorage = InMemorySessionStorage(),
        ): AppContainer = AppContainer(baseUrl, sessionStorage = sessionStorage)
    }
}
