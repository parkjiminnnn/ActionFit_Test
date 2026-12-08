package io.github.parkjiminnnn.actionfit_test.presentation.taskform

import actionfit_test.shared.generated.resources.Res
import actionfit_test.shared.generated.resources.form_description
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.parkjiminnnn.actionfit_test.domain.validation.FieldError
import io.github.parkjiminnnn.actionfit_test.domain.validation.TaskRules
import io.github.parkjiminnnn.actionfit_test.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/** 내용 입력 칸. 여러 줄, 최대 500자. 비워 둘 수 있다. */
@Composable
internal fun DescriptionField(
    value: String,
    onValueChange: (String) -> Unit,
    error: FieldError?,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    LimitedTextField(
        value = value,
        onValueChange = onValueChange,
        label = stringResource(Res.string.form_description),
        maxLength = TaskRules.DESCRIPTION_MAX_LENGTH,
        error = error,
        enabled = enabled,
        minLines = 4,
        modifier = modifier,
    )
}

@Preview
@Composable
private fun DescriptionFieldPreview() {
    AppTheme {
        Surface {
            DescriptionField(
                value = "필수 항목 8개를 채우고, 빌드 방법과 API 명세를 정리한다.",
                onValueChange = {},
                error = null,
                enabled = true,
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
