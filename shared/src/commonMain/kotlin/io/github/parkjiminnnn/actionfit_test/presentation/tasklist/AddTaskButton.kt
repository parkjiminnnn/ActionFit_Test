package io.github.parkjiminnnn.actionfit_test.presentation.tasklist

import actionfit_test.shared.generated.resources.Res
import actionfit_test.shared.generated.resources.ic_add
import actionfit_test.shared.generated.resources.task_add
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.parkjiminnnn.actionfit_test.presentation.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** 할 일 추가 버튼. 목록 화면 오른쪽 아래에 떠 있다. */
@Composable
internal fun AddTaskButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier,
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_add),
            contentDescription = stringResource(Res.string.task_add),
        )
    }
}

@Preview
@Composable
private fun AddTaskButtonPreview() {
    AppTheme {
        Surface {
            AddTaskButton(onClick = {}, modifier = Modifier.padding(16.dp))
        }
    }
}
