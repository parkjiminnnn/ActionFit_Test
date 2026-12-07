package io.github.parkjiminnnn.actionfit_test.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

/** 앱 테마. 라이트 모드만 지원한다(기기가 다크 모드여도 라이트로 표시). */
@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        content = content,
    )
}
