package io.github.parkjiminnnn.actionfit_test.presentation.taskform

import actionfit_test.shared.generated.resources.Res
import actionfit_test.shared.generated.resources.form_title
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.parkjiminnnn.actionfit_test.domain.validation.FieldError
import io.github.parkjiminnnn.actionfit_test.domain.validation.TaskRules
import io.github.parkjiminnnn.actionfit_test.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/** 제목 입력 칸. 한 줄, 최대 50자. 키보드의 "다음" 키로 내용 칸으로 넘어간다. */
@Composable
internal fun TitleField(
    value: String,
    onValueChange: (String) -> Unit,
    error: FieldError?,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    LimitedTextField(
        value = value,
        onValueChange = onValueChange,
        label = stringResource(Res.string.form_title),
        maxLength = TaskRules.TITLE_MAX_LENGTH,
        error = error,
        enabled = enabled,
        singleLine = true,
        imeAction = ImeAction.Next,
        modifier = modifier,
    )
}

@Preview
@Composable
private fun TitleFieldPreview() {
    AppTheme {
        Surface {
            TitleField(
                value = "디자인 QA",
                onValueChange = {},
                error = null,
                enabled = true,
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
