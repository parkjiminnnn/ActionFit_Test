package io.github.parkjiminnnn.actionfit_test.presentation.login

import actionfit_test.shared.generated.resources.Res
import actionfit_test.shared.generated.resources.app_name
import actionfit_test.shared.generated.resources.error_invalid_credentials
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.parkjiminnnn.actionfit_test.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/**
 * 로그인 화면.
 *
 * 상태와 콜백만 받는다. 로그인 요청과 성공 후 이동은 호출하는 쪽이 정한다.
 */
@Composable
fun LoginScreen(
    state: LoginUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLoginClick: () -> Unit,
) {
    Scaffold { padding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 48.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(Res.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 16.dp),
            )

            EmailField(
                value = state.email,
                onValueChange = onEmailChange,
                enabled = !state.isLoading,
            )

            PasswordField(
                value = state.password,
                onValueChange = onPasswordChange,
                enabled = !state.isLoading,
                onDone = { if (state.canSubmit) onLoginClick() },
            )

            state.error?.let { error ->
                Text(
                    text = stringResource(error),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    // 실패 문구가 나타나면 스크린 리더가 바로 읽어 준다.
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }

            LoginButton(
                isLoading = state.isLoading,
                enabled = state.canSubmit,
                onClick = onLoginClick,
            )
        }
    }
}

@Preview
@Composable
private fun LoginScreenPreview() {
    AppTheme {
        LoginScreen(
            state = LoginUiState(),
            onEmailChange = {},
            onPasswordChange = {},
            onLoginClick = {},
        )
    }
}

@Preview
@Composable
private fun LoginScreenLoadingPreview() {
    AppTheme {
        LoginScreen(
            state = LoginUiState(email = "user@test.com", password = "password", isLoading = true),
            onEmailChange = {},
            onPasswordChange = {},
            onLoginClick = {},
        )
    }
}

@Preview
@Composable
private fun LoginScreenErrorPreview() {
    AppTheme {
        LoginScreen(
            state =
                LoginUiState(
                    email = "user@test.com",
                    password = "wrong",
                    error = Res.string.error_invalid_credentials,
                ),
            onEmailChange = {},
            onPasswordChange = {},
            onLoginClick = {},
        )
    }
}
