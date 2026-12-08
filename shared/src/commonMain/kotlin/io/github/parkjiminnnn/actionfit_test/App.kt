package io.github.parkjiminnnn.actionfit_test

import androidx.compose.runtime.Composable
import io.github.parkjiminnnn.actionfit_test.di.AppContainer
import io.github.parkjiminnnn.actionfit_test.presentation.navigation.AppNavHost
import io.github.parkjiminnnn.actionfit_test.presentation.theme.AppTheme

/**
 * 앱 진입점. 플랫폼별 진입점(Android의 MainActivity)이 이 함수를 띄운다.
 *
 * @param container 앱 전체에서 하나만 있는 의존성 컨테이너. 화면 회전에도 유지되도록 플랫폼의 Application이 들고 있다.
 */
@Composable
fun App(container: AppContainer) {
    AppTheme {
        AppNavHost(container = container)
    }
}
