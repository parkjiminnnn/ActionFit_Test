package io.github.parkjiminnnn.actionfit_test.presentation.tasklist

import actionfit_test.shared.generated.resources.Res
import actionfit_test.shared.generated.resources.ic_arrow_downward
import actionfit_test.shared.generated.resources.ic_arrow_upward
import actionfit_test.shared.generated.resources.ic_check
import actionfit_test.shared.generated.resources.order_asc
import actionfit_test.shared.generated.resources.order_desc
import actionfit_test.shared.generated.resources.sort_created_at
import actionfit_test.shared.generated.resources.sort_due_date
import actionfit_test.shared.generated.resources.sort_priority
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.parkjiminnnn.actionfit_test.domain.model.SortOrder
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskSort
import io.github.parkjiminnnn.actionfit_test.presentation.theme.AppTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * 정렬 선택. 현재 정렬(예: 생성일순 ↓)을 보여주고, 누르면 정렬 기준과 순서를 고르는 메뉴를 연다.
 */
@Composable
internal fun SortMenu(
    sort: TaskSort,
    order: SortOrder,
    onSortSelect: (TaskSort) -> Unit,
    onOrderSelect: (SortOrder) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        TextButton(onClick = { expanded = true }) {
            Text(stringResource(sort.labelResource))
            Spacer(Modifier.width(4.dp))
            Icon(
                painter = painterResource(order.icon),
                contentDescription = stringResource(order.labelResource),
                modifier = Modifier.size(18.dp),
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            TaskSort.entries.forEach { option ->
                SortMenuItem(
                    label = stringResource(option.labelResource),
                    selected = option == sort,
                    onClick = {
                        onSortSelect(option)
                        expanded = false
                    },
                )
            }
            HorizontalDivider()
            SortOrder.entries.forEach { option ->
                SortMenuItem(
                    label = stringResource(option.labelResource),
                    selected = option == order,
                    onClick = {
                        onOrderSelect(option)
                        expanded = false
                    },
                )
            }
        }
    }
}

/** 메뉴 항목 하나. 선택된 항목에는 체크 표시를 붙인다. */
@Composable
private fun SortMenuItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    DropdownMenuItem(
        text = { Text(label) },
        onClick = onClick,
        trailingIcon = {
            if (selected) {
                Icon(painter = painterResource(Res.drawable.ic_check), contentDescription = null)
            }
        },
        modifier = Modifier.semantics { this.selected = selected },
    )
}

private val TaskSort.labelResource: StringResource
    get() =
        when (this) {
            TaskSort.DUE_DATE -> Res.string.sort_due_date
            TaskSort.PRIORITY -> Res.string.sort_priority
            TaskSort.CREATED_AT -> Res.string.sort_created_at
        }

private val SortOrder.labelResource: StringResource
    get() =
        when (this) {
            SortOrder.ASC -> Res.string.order_asc
            SortOrder.DESC -> Res.string.order_desc
        }

private val SortOrder.icon: DrawableResource
    get() =
        when (this) {
            SortOrder.ASC -> Res.drawable.ic_arrow_upward
            SortOrder.DESC -> Res.drawable.ic_arrow_downward
        }

@Preview
@Composable
private fun SortMenuPreview() {
    AppTheme {
        Surface {
            SortMenu(
                sort = TaskSort.CREATED_AT,
                order = SortOrder.DESC,
                onSortSelect = {},
                onOrderSelect = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Preview
@Composable
private fun SortMenuAscendingPreview() {
    AppTheme {
        Surface {
            SortMenu(
                sort = TaskSort.DUE_DATE,
                order = SortOrder.ASC,
                onSortSelect = {},
                onOrderSelect = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
