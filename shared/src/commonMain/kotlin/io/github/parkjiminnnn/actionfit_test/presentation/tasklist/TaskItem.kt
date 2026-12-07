package io.github.parkjiminnnn.actionfit_test.presentation.tasklist

import actionfit_test.shared.generated.resources.Res
import actionfit_test.shared.generated.resources.due_date_label
import actionfit_test.shared.generated.resources.due_date_none
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.parkjiminnnn.actionfit_test.domain.model.Task
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskPriority
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskStatus
import io.github.parkjiminnnn.actionfit_test.presentation.component.PriorityBadge
import io.github.parkjiminnnn.actionfit_test.presentation.component.StatusChip
import io.github.parkjiminnnn.actionfit_test.presentation.format.toDisplayText
import io.github.parkjiminnnn.actionfit_test.presentation.theme.AppTheme
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Instant

/**
 * 할 일 목록의 항목 하나.
 * 카드를 누르면 [onClick](상세로 이동), 상태 칩을 누르면 [onStatusClick](다음 상태로 변경)을 부른다.
 */
@Composable
internal fun TaskItem(
    task: Task,
    onClick: () -> Unit,
    onStatusClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = task.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StatusChip(status = task.status, onClick = onStatusClick)
                PriorityBadge(priority = task.priority)
                Spacer(Modifier.weight(1f))
                Text(
                    text =
                        task.dueDate?.let {
                            stringResource(
                                Res.string.due_date_label,
                                it.toDisplayText(),
                            )
                        }
                            ?: stringResource(Res.string.due_date_none),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Preview
@Composable
private fun TaskItemPreview() {
    AppTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TaskItem(task = PreviewTask, onClick = {}, onStatusClick = {})
                TaskItem(
                    task =
                        PreviewTask.copy(
                            title = "제목이 아주 길어서 두 줄을 넘어가면 말줄임표로 잘리는지 확인하기 위한 할 일 제목입니다 제목입니다",
                            status = TaskStatus.DONE,
                            priority = TaskPriority.LOW,
                            dueDate = null,
                        ),
                    onClick = {},
                    onStatusClick = {},
                )
            }
        }
    }
}

private val PreviewTask =
    Task(
        id = "t_1",
        userId = "u_1",
        title = "과제 README 작성",
        description = "",
        status = TaskStatus.DOING,
        priority = TaskPriority.HIGH,
        dueDate = LocalDate(2026, 12, 9),
        createdAt = Instant.parse("2026-12-01T09:00:00Z"),
        updatedAt = Instant.parse("2026-12-01T09:00:00Z"),
    )
