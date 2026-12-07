package io.github.parkjiminnnn.actionfit_test.presentation.login

import actionfit_test.shared.generated.resources.Res
import actionfit_test.shared.generated.resources.common_loading
import actionfit_test.shared.generated.resources.login_submit
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.parkjiminnnn.actionfit_test.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/** 로그인 버튼. 요청 중에는 글자 대신 진행 표시를 보여준다. */
@Composable
internal fun LoginButton(
    isLoading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth(),
    ) {
        if (isLoading) {
            val loading = stringResource(Res.string.common_loading)
            CircularProgressIndicator(
                strokeWidth = 2.dp,
                modifier = Modifier.size(20.dp).semantics { contentDescription = loading },
            )
        } else {
            Text(stringResource(Res.string.login_submit))
        }
    }
}

@Preview
@Composable
private fun LoginButtonPreview() {
    AppTheme {
        Surface {
            LoginButton(
                isLoading = false,
                enabled = true,
                onClick = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Preview
@Composable
private fun LoginButtonLoadingPreview() {
    AppTheme {
        Surface {
            LoginButton(
                isLoading = true,
                enabled = false,
                onClick = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
