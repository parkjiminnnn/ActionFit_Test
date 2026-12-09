package io.github.parkjiminnnn.actionfit_test.presentation.taskdetail

import actionfit_test.shared.generated.resources.Res
import actionfit_test.shared.generated.resources.delete
import actionfit_test.shared.generated.resources.edit
import actionfit_test.shared.generated.resources.ic_delete
import actionfit_test.shared.generated.resources.ic_edit
import actionfit_test.shared.generated.resources.title_task_detail
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.parkjiminnnn.actionfit_test.presentation.component.BackButton
import io.github.parkjiminnnn.actionfit_test.presentation.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * 상세 화면 상단 바. 뒤로 가기와 수정·삭제 버튼을 둔다.
 *
 * @param showActions 할 일을 불러온 뒤에만 수정·삭제 버튼을 보여준다.
 * @param actionsEnabled 삭제 요청 중에는 수정·삭제를 다시 누르지 못하게 막는다.
 * @param backEnabled 삭제 요청 중에만 false. 할 일을 불러오지 못한 상태(로딩·에러·없음)에서도 뒤로 갈 수 있어야 하므로 [actionsEnabled]와 따로 받는다.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TaskDetailTopBar(
    showActions: Boolean,
    actionsEnabled: Boolean,
    backEnabled: Boolean,
    onBack: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    TopAppBar(
        title = { Text(stringResource(Res.string.title_task_detail)) },
        navigationIcon = { BackButton(onClick = onBack, enabled = backEnabled) },
        actions = {
            if (showActions) {
                IconButton(onClick = onEditClick, enabled = actionsEnabled) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_edit),
                        contentDescription = stringResource(Res.string.edit),
                    )
                }
                IconButton(onClick = onDeleteClick, enabled = actionsEnabled) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_delete),
                        contentDescription = stringResource(Res.string.delete),
                    )
                }
            }
        },
    )
}

@Preview
@Composable
private fun TaskDetailTopBarPreview() {
    AppTheme {
        TaskDetailTopBar(
            showActions = true,
            actionsEnabled = true,
            backEnabled = true,
            onBack = {},
            onEditClick = {},
            onDeleteClick = {},
        )
    }
}
