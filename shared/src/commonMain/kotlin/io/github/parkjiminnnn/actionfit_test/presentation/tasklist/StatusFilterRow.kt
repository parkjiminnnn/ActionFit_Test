package io.github.parkjiminnnn.actionfit_test.presentation.tasklist

import actionfit_test.shared.generated.resources.Res
import actionfit_test.shared.generated.resources.filter_all
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskStatus
import io.github.parkjiminnnn.actionfit_test.presentation.component.labelResource
import io.github.parkjiminnnn.actionfit_test.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/**
 * 상태 필터. 전체 / 할 일 / 진행 중 / 완료 중 하나를 고른다.
 * [selected]가 null이면 전체.
 */
@Composable
internal fun StatusFilterRow(
    selected: TaskStatus?,
    onSelect: (TaskStatus?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            selected = selected == null,
            onClick = { onSelect(null) },
            label = { Text(stringResource(Res.string.filter_all)) },
        )
        TaskStatus.entries.forEach { status ->
            FilterChip(
                selected = selected == status,
                onClick = { onSelect(status) },
                label = { Text(stringResource(status.labelResource)) },
            )
        }
    }
}

@Preview
@Composable
private fun StatusFilterRowPreview() {
    AppTheme {
        Surface {
            StatusFilterRow(
                selected = null,
                onSelect = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Preview
@Composable
private fun StatusFilterRowSelectedPreview() {
    AppTheme {
        Surface {
            StatusFilterRow(
                selected = TaskStatus.DOING,
                onSelect = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
