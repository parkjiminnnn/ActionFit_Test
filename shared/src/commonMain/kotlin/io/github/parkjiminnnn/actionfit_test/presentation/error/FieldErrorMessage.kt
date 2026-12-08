package io.github.parkjiminnnn.actionfit_test.presentation.error

import actionfit_test.shared.generated.resources.Res
import actionfit_test.shared.generated.resources.field_error_required
import actionfit_test.shared.generated.resources.field_error_too_long
import androidx.compose.runtime.Composable
import io.github.parkjiminnnn.actionfit_test.domain.validation.FieldError
import org.jetbrains.compose.resources.stringResource

/** 입력 칸 아래에 보여줄 검증 에러 문구. */
@Composable
fun FieldError.toMessage(): String =
    when (this) {
        FieldError.Required -> stringResource(Res.string.field_error_required)
        is FieldError.TooLong -> stringResource(Res.string.field_error_too_long, max)
    }
