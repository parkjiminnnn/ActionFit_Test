package io.github.parkjiminnnn.actionfit_test

import androidx.compose.runtime.Composable
import io.github.parkjiminnnn.actionfit_test.presentation.navigation.AppNavHost
import io.github.parkjiminnnn.actionfit_test.presentation.theme.AppTheme

/** 앱 진입점. 플랫폼별 진입점(Android의 MainActivity)이 이 함수를 띄운다. */
@Composable
fun App() {
    AppTheme {
        AppNavHost()
    }
}
