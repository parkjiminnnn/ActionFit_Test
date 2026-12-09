package io.github.parkjiminnnn.actionfit_test

import android.app.Application
import io.github.parkjiminnnn.actionfit_test.di.AppContainer
import io.github.parkjiminnnn.actionfit_test.di.encryptedSessionStorage
import io.github.parkjiminnnn.actionfit_test.di.roomMockStore

class ActionFitApplication : Application() {
    /**
     * 앱 프로세스 동안 하나만 존재한다. 화면 회전으로 Activity가 다시 만들어져도
     * 로그인 세션과 Mock 서버 데이터가 유지된다.
     * 로그인 세션은 Keystore로 암호화해 앱 DB에도 저장한다. Mock 모드에서는 Mock 서버 데이터도 Mock 서버 DB에 저장해 앱을 다시 켜도 남게 한다.
     */
    val container: AppContainer by lazy {
        val sessionStorage = encryptedSessionStorage(this)
        if (BuildConfig.USE_MOCK) {
            AppContainer.mock(sessionStorage, mockStore = roomMockStore(this))
        } else {
            AppContainer.real(BuildConfig.BASE_URL, sessionStorage)
        }
    }
}
