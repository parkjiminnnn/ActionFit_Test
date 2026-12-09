package io.github.parkjiminnnn.actionfit_test

import android.app.Application
import io.github.parkjiminnnn.actionfit_test.di.AppContainer
import io.github.parkjiminnnn.actionfit_test.di.encryptedSessionStorage

class ActionFitApplication : Application() {
    /**
     * 앱 프로세스 동안 하나만 존재한다. 화면 회전으로 Activity가 다시 만들어져도
     * 로그인 세션과 Mock 서버 데이터가 유지된다.
     * 로그인 세션은 Keystore로 암호화해 앱 DB에도 저장한다.
     */
    val container: AppContainer by lazy {
        val sessionStorage = encryptedSessionStorage(this)
        if (BuildConfig.USE_MOCK) {
            AppContainer.mock(sessionStorage)
        } else {
            AppContainer.real(BuildConfig.BASE_URL, sessionStorage)
        }
    }
}
