package io.github.parkjiminnnn.actionfit_test.presentation.taskform

import actionfit_test.shared.generated.resources.Res
import actionfit_test.shared.generated.resources.form_status
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskStatus
import io.github.parkjiminnnn.actionfit_test.presentation.component.labelResource
import io.github.parkjiminnnn.actionfit_test.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/** 상태 선택. 할 일 / 진행 중 / 완료 중 하나. */
@Composable
internal fun StatusSelector(
    selected: TaskStatus,
    onSelect: (TaskStatus) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    SegmentedSelector(
        label = stringResource(Res.string.form_status),
        options = TaskStatus.entries,
        selected = selected,
        optionLabel = { stringResource(it.labelResource) },
        onSelect = onSelect,
        enabled = enabled,
        modifier = modifier,
    )
}

@Preview
@Composable
private fun StatusSelectorPreview() {
    AppTheme {
        Surface {
            StatusSelector(
                selected = TaskStatus.DOING,
                onSelect = {},
                enabled = true,
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
