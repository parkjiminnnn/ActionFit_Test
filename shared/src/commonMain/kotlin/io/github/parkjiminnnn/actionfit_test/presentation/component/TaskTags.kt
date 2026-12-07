package io.github.parkjiminnnn.actionfit_test.presentation.component

import actionfit_test.shared.generated.resources.Res
import actionfit_test.shared.generated.resources.priority_high
import actionfit_test.shared.generated.resources.priority_label
import actionfit_test.shared.generated.resources.priority_low
import actionfit_test.shared.generated.resources.priority_medium
import actionfit_test.shared.generated.resources.status_change_hint
import actionfit_test.shared.generated.resources.status_doing
import actionfit_test.shared.generated.resources.status_done
import actionfit_test.shared.generated.resources.status_todo
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskPriority
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskStatus
import io.github.parkjiminnnn.actionfit_test.presentation.theme.AppTheme
import io.github.parkjiminnnn.actionfit_test.presentation.theme.TagColors
import io.github.parkjiminnnn.actionfit_test.presentation.theme.TaskPalette
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/*
 * 할 일 상태·우선순위의 표시 방법(문구, 색).
 * 도메인 enum에 화면 개념을 넣지 않기 위해 presentation 계층의 확장으로 둔다.
 */

val TaskStatus.labelResource: StringResource
    get() =
        when (this) {
            TaskStatus.TODO -> Res.string.status_todo
            TaskStatus.DOING -> Res.string.status_doing
            TaskStatus.DONE -> Res.string.status_done
        }

val TaskPriority.labelResource: StringResource
    get() =
        when (this) {
            TaskPriority.LOW -> Res.string.priority_low
            TaskPriority.MEDIUM -> Res.string.priority_medium
            TaskPriority.HIGH -> Res.string.priority_high
        }

private val TaskStatus.colors: TagColors
    get() =
        when (this) {
            TaskStatus.TODO -> TaskPalette.todo
            TaskStatus.DOING -> TaskPalette.doing
            TaskStatus.DONE -> TaskPalette.done
        }

private val TaskPriority.colors: TagColors
    get() =
        when (this) {
            TaskPriority.LOW -> TaskPalette.priorityLow
            TaskPriority.MEDIUM -> TaskPalette.priorityMedium
            TaskPriority.HIGH -> TaskPalette.priorityHigh
        }

/**
 * 할 일 상태 칩.
 * [onClick]을 주면 탭할 수 있고, 목록에서 다음 상태로 빠르게 바꾸는 데 쓴다.
 */
@Composable
fun StatusChip(
    status: TaskStatus,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val label = stringResource(status.labelResource)
    val colors = status.colors
    if (onClick == null) {
        Tag(label = label, colors = colors, modifier = modifier)
    } else {
        val hint = stringResource(Res.string.status_change_hint, label, stringResource(status.next().labelResource))
        Surface(
            onClick = onClick,
            shape = TagShape,
            color = colors.container,
            contentColor = colors.content,
            modifier =
                modifier.clearAndSetSemantics {
                    contentDescription = hint
                    role = Role.Button
                    onClick {
                        onClick()
                        true
                    }
                },
        ) {
            TagText(label)
        }
    }
}

/** 우선순위 배지. 탭할 수 없다. */
@Composable
fun PriorityBadge(
    priority: TaskPriority,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(Res.string.priority_label, stringResource(priority.labelResource))
    Tag(
        label = stringResource(priority.labelResource),
        colors = priority.colors,
        modifier = modifier.semantics { contentDescription = description },
    )
}

private val TagShape = RoundedCornerShape(8.dp)

@Composable
private fun Tag(
    label: String,
    colors: TagColors,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = TagShape,
        color = colors.container,
        contentColor = colors.content,
        modifier = modifier,
    ) {
        TagText(label)
    }
}

@Composable
private fun TagText(label: String) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

@Preview
@Composable
private fun TaskTagsPreview() {
    AppTheme {
        Surface {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(16.dp),
            ) {
                TaskStatus.entries.forEach { StatusChip(status = it, onClick = {}) }
                TaskPriority.entries.forEach { PriorityBadge(priority = it) }
            }
        }
    }
}
