package io.github.parkjiminnnn.actionfit_test.presentation.tasklist

import actionfit_test.shared.generated.resources.Res
import actionfit_test.shared.generated.resources.error_network
import actionfit_test.shared.generated.resources.task_list_empty
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.parkjiminnnn.actionfit_test.domain.model.SortOrder
import io.github.parkjiminnnn.actionfit_test.domain.model.Task
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskPriority
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskSort
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskStatus
import io.github.parkjiminnnn.actionfit_test.presentation.component.EmptyContent
import io.github.parkjiminnnn.actionfit_test.presentation.component.ErrorContent
import io.github.parkjiminnnn.actionfit_test.presentation.component.LoadingContent
import io.github.parkjiminnnn.actionfit_test.presentation.theme.AppTheme
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Instant

/**
 * 할 일 목록 화면.
 *
 * 상태와 콜백만 받는다. 데이터 요청과 화면 이동은 호출하는 쪽이 정한다.
 */
@Composable
fun TaskListScreen(
    state: TaskListUiState,
    onStatusFilterSelect: (TaskStatus?) -> Unit,
    onSortSelect: (TaskSort) -> Unit,
    onOrderSelect: (SortOrder) -> Unit,
    onTaskClick: (Task) -> Unit,
    onTaskStatusClick: (Task) -> Unit,
    onRetry: () -> Unit,
    onAddClick: () -> Unit,
    onLogoutClick: () -> Unit,
) {
    Scaffold(
        topBar = { TaskListTopBar(onLogoutClick = onLogoutClick) },
        floatingActionButton = { AddTaskButton(onClick = onAddClick) },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StatusFilterRow(
                    selected = state.filter.status,
                    onSelect = onStatusFilterSelect,
                    modifier = Modifier.weight(1f),
                )
                SortMenu(
                    sort = state.filter.sort,
                    order = state.filter.order,
                    onSortSelect = onSortSelect,
                    onOrderSelect = onOrderSelect,
                )
            }

            when (val content = state.content) {
                TaskListContent.Loading -> LoadingContent()
                is TaskListContent.Error -> ErrorContent(message = stringResource(content.message), onRetry = onRetry)
                TaskListContent.Empty -> EmptyContent(message = stringResource(Res.string.task_list_empty))
                is TaskListContent.Loaded ->
                    LazyColumn(
                        // 마지막 항목이 추가 버튼에 가려지지 않도록 아래 여백을 둔다.
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(content.tasks, key = { it.id }) { task ->
                            TaskItem(
                                task = task,
                                onClick = { onTaskClick(task) },
                                onStatusClick = { onTaskStatusClick(task) },
                            )
                        }
                    }
            }
        }
    }
}

@Preview
@Composable
private fun TaskListScreenPreview() {
    TaskListScreenPreviewOf(
        TaskListUiState(content = TaskListContent.Loaded(tasks = PreviewTasks, loadMore = LoadMoreState.End)),
    )
}

@Preview
@Composable
private fun TaskListScreenLoadingPreview() {
    TaskListScreenPreviewOf(TaskListUiState(content = TaskListContent.Loading))
}

@Preview
@Composable
private fun TaskListScreenErrorPreview() {
    TaskListScreenPreviewOf(TaskListUiState(content = TaskListContent.Error(Res.string.error_network)))
}

@Preview
@Composable
private fun TaskListScreenEmptyPreview() {
    TaskListScreenPreviewOf(
        TaskListUiState(filter = TaskFilter(status = TaskStatus.DONE), content = TaskListContent.Empty),
    )
}

@Composable
private fun TaskListScreenPreviewOf(state: TaskListUiState) {
    AppTheme {
        TaskListScreen(
            state = state,
            onStatusFilterSelect = {},
            onSortSelect = {},
            onOrderSelect = {},
            onTaskClick = {},
            onTaskStatusClick = {},
            onRetry = {},
            onAddClick = {},
            onLogoutClick = {},
        )
    }
}

private val PreviewTasks =
    listOf(
        previewTask("t_1", "과제 README 작성", TaskStatus.DOING, TaskPriority.HIGH, LocalDate(2026, 12, 9)),
        previewTask("t_2", "Release APK 빌드", TaskStatus.TODO, TaskPriority.MEDIUM, LocalDate(2026, 12, 9)),
        previewTask("t_3", "도메인 계층 설계", TaskStatus.DONE, TaskPriority.LOW, null),
    )

private fun previewTask(
    id: String,
    title: String,
    status: TaskStatus,
    priority: TaskPriority,
    dueDate: LocalDate?,
) = Task(
    id = id,
    userId = "u_1",
    title = title,
    description = "",
    status = status,
    priority = priority,
    dueDate = dueDate,
    createdAt = Instant.parse("2026-12-01T09:00:00Z"),
    updatedAt = Instant.parse("2026-12-01T09:00:00Z"),
)
