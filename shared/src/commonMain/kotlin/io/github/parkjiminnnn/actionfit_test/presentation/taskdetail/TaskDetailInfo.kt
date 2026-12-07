package io.github.parkjiminnnn.actionfit_test.presentation.taskdetail

import actionfit_test.shared.generated.resources.Res
import actionfit_test.shared.generated.resources.detail_created_at
import actionfit_test.shared.generated.resources.detail_description
import actionfit_test.shared.generated.resources.detail_due_date
import actionfit_test.shared.generated.resources.detail_none
import actionfit_test.shared.generated.resources.detail_updated_at
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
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
 * 할 일의 모든 정보. 제목, 상태, 우선순위, 마감일, 내용, 생성·수정 시각을 보여준다.
 * 상세 화면에서는 상태를 바꾸지 않으므로 상태 칩은 표시용으로만 쓴다.
 */
@Composable
internal fun TaskDetailInfo(
    task: Task,
    modifier: Modifier = Modifier,
) {
    val none = stringResource(Res.string.detail_none)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(text = task.title, style = MaterialTheme.typography.headlineSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatusChip(status = task.status)
            PriorityBadge(priority = task.priority)
        }

        HorizontalDivider()

        InfoRow(
            label = stringResource(Res.string.detail_due_date),
            value = task.dueDate?.toDisplayText() ?: none,
        )
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            InfoLabel(stringResource(Res.string.detail_description))
            Text(
                text = task.description.ifBlank { none },
                style = MaterialTheme.typography.bodyLarge,
            )
        }

        HorizontalDivider()

        InfoRow(label = stringResource(Res.string.detail_created_at), value = task.createdAt.toDisplayText())
        InfoRow(label = stringResource(Res.string.detail_updated_at), value = task.updatedAt.toDisplayText())
    }
}

/** 이름과 값을 한 줄에 보여준다. 스크린 리더가 둘을 한 번에 읽도록 묶는다. */
@Composable
private fun InfoRow(
    label: String,
    value: String,
) {
    Row(modifier = Modifier.semantics(mergeDescendants = true) {}) {
        InfoLabel(label, modifier = Modifier.width(72.dp))
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun InfoLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

@Preview
@Composable
private fun TaskDetailInfoPreview() {
    AppTheme {
        Surface {
            TaskDetailInfo(task = PreviewTask, modifier = Modifier.padding(16.dp))
        }
    }
}

@Preview
@Composable
private fun TaskDetailInfoEmptyFieldsPreview() {
    AppTheme {
        Surface {
            TaskDetailInfo(
                task = PreviewTask.copy(description = "", dueDate = null),
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

private val PreviewTask =
    Task(
        id = "t_1",
        userId = "u_1",
        title = "과제 README 작성",
        description = "필수 항목 8개를 채우고, 빌드 방법과 API 명세를 정리한다.",
        status = TaskStatus.DOING,
        priority = TaskPriority.HIGH,
        dueDate = LocalDate(2026, 12, 9),
        createdAt = Instant.parse("2026-12-01T09:00:00Z"),
        updatedAt = Instant.parse("2026-12-07T05:30:00Z"),
    )
