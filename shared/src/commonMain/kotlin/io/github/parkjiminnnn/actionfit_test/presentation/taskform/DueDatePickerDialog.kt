package io.github.parkjiminnnn.actionfit_test.presentation.taskform

import actionfit_test.shared.generated.resources.Res
import actionfit_test.shared.generated.resources.common_cancel
import actionfit_test.shared.generated.resources.common_confirm
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.parkjiminnnn.actionfit_test.presentation.format.toPickerDate
import io.github.parkjiminnnn.actionfit_test.presentation.format.toPickerMillis
import io.github.parkjiminnnn.actionfit_test.presentation.theme.AppTheme
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

/**
 * 마감일 달력. [initial]이 있으면 그 날짜를 선택한 채로 연다.
 * 날짜를 고르지 않으면 "확인"을 눌러도 아무것도 바꾸지 않는다.
 */
@Composable
internal fun DueDatePickerDialog(
    initial: LocalDate?,
    onConfirm: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    val state = rememberDatePickerState(initialSelectedDateMillis = initial?.toPickerMillis())

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = { state.selectedDateMillis?.let { onConfirm(it.toPickerDate()) } ?: onDismiss() },
            ) {
                Text(stringResource(Res.string.common_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Res.string.common_cancel))
            }
        },
    ) {
        DatePicker(state = state)
    }
}

@Preview
@Composable
private fun DueDatePickerDialogPreview() {
    AppTheme {
        DueDatePickerDialog(initial = LocalDate(2026, 12, 9), onConfirm = {}, onDismiss = {})
    }
}
