package io.github.parkjiminnnn.actionfit_test.presentation.taskform

import actionfit_test.shared.generated.resources.Res
import actionfit_test.shared.generated.resources.form_char_count
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.parkjiminnnn.actionfit_test.domain.validation.FieldError
import io.github.parkjiminnnn.actionfit_test.presentation.error.toMessage
import io.github.parkjiminnnn.actionfit_test.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/**
 * 글자 수 제한이 있는 입력 칸. 아래에 에러 문구와 글자 수(`12/50`)를 보여준다.
 *
 * 입력 결과가 [maxLength]를 넘으면 그 입력을 통째로 무시한다.
 * 그래서 한도를 넘는 글을 붙여넣으면 일부만 잘려 들어가지 않고 붙여넣기 자체가 되지 않는다.
 */
@Composable
internal fun LimitedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    maxLength: Int,
    error: FieldError?,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    singleLine: Boolean = false,
    minLines: Int = 1,
    imeAction: ImeAction = ImeAction.Default,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { if (it.length <= maxLength) onValueChange(it) },
        label = { Text(label) },
        enabled = enabled,
        isError = error != null,
        singleLine = singleLine,
        minLines = minLines,
        keyboardOptions = KeyboardOptions(imeAction = imeAction),
        supportingText = {
            Row {
                Text(text = error?.toMessage().orEmpty(), modifier = Modifier.weight(1f))
                Text(stringResource(Res.string.form_char_count, value.length, maxLength))
            }
        },
        modifier = modifier.fillMaxWidth(),
    )
}

@Preview
@Composable
private fun LimitedTextFieldPreview() {
    AppTheme {
        Surface {
            LimitedTextField(
                value = "디자인 QA",
                onValueChange = {},
                label = "제목",
                maxLength = 50,
                error = null,
                enabled = true,
                singleLine = true,
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Preview
@Composable
private fun LimitedTextFieldErrorPreview() {
    AppTheme {
        Surface {
            LimitedTextField(
                value = "",
                onValueChange = {},
                label = "제목",
                maxLength = 50,
                error = FieldError.Required,
                enabled = true,
                singleLine = true,
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
