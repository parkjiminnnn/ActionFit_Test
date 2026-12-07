package io.github.parkjiminnnn.actionfit_test.presentation.taskdetail

import actionfit_test.shared.generated.resources.Res
import actionfit_test.shared.generated.resources.common_cancel
import actionfit_test.shared.generated.resources.delete
import actionfit_test.shared.generated.resources.delete_confirm_message
import actionfit_test.shared.generated.resources.delete_confirm_title
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.parkjiminnnn.actionfit_test.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/**
 * 삭제 확인 다이얼로그.
 * 삭제는 되돌릴 수 없으므로 한 번 더 묻는다. 삭제 버튼은 에러 색으로 구분한다.
 */
@Composable
internal fun DeleteConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.delete_confirm_title)) },
        text = { Text(stringResource(Res.string.delete_confirm_message)) },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) {
                Text(stringResource(Res.string.delete))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Res.string.common_cancel))
            }
        },
    )
}

@Preview
@Composable
private fun DeleteConfirmDialogPreview() {
    AppTheme {
        DeleteConfirmDialog(onConfirm = {}, onDismiss = {})
    }
}
