package io.github.parkjiminnnn.actionfit_test.presentation.login

import actionfit_test.shared.generated.resources.Res
import actionfit_test.shared.generated.resources.login_email
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.parkjiminnnn.actionfit_test.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/** 이메일 입력 칸. 키보드의 "다음" 키로 비밀번호 칸으로 넘어간다. */
@Composable
internal fun EmailField(
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(stringResource(Res.string.login_email)) },
        enabled = enabled,
        singleLine = true,
        keyboardOptions =
            KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
                autoCorrectEnabled = false,
            ),
        modifier = modifier.fillMaxWidth(),
    )
}

@Preview
@Composable
private fun EmailFieldPreview() {
    AppTheme {
        Surface {
            EmailField(
                value = "user@test.com",
                onValueChange = {},
                enabled = true,
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
