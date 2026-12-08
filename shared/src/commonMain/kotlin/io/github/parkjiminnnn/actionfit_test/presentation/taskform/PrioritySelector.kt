package io.github.parkjiminnnn.actionfit_test.presentation.taskform

import actionfit_test.shared.generated.resources.Res
import actionfit_test.shared.generated.resources.form_priority
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskPriority
import io.github.parkjiminnnn.actionfit_test.presentation.component.labelResource
import io.github.parkjiminnnn.actionfit_test.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/** 우선순위 선택. 낮음 / 보통 / 높음 중 하나. */
@Composable
internal fun PrioritySelector(
    selected: TaskPriority,
    onSelect: (TaskPriority) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    SegmentedSelector(
        label = stringResource(Res.string.form_priority),
        options = TaskPriority.entries,
        selected = selected,
        optionLabel = { stringResource(it.labelResource) },
        onSelect = onSelect,
        enabled = enabled,
        modifier = modifier,
    )
}

@Preview
@Composable
private fun PrioritySelectorPreview() {
    AppTheme {
        Surface {
            PrioritySelector(
                selected = TaskPriority.MEDIUM,
                onSelect = {},
                enabled = true,
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
