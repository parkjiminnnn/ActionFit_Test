package io.github.parkjiminnnn.actionfit_test.presentation.tasklist

import actionfit_test.shared.generated.resources.Res
import actionfit_test.shared.generated.resources.error_network
import actionfit_test.shared.generated.resources.task_list_empty
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.parkjiminnnn.actionfit_test.domain.model.SortOrder
import io.github.parkjiminnnn.actionfit_test.domain.model.Task
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskSort
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskStatus
import io.github.parkjiminnnn.actionfit_test.presentation.component.EmptyContent
import io.github.parkjiminnnn.actionfit_test.presentation.component.ErrorContent
import io.github.parkjiminnnn.actionfit_test.presentation.component.LoadingContent
import io.github.parkjiminnnn.actionfit_test.presentation.theme.AppTheme
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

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
    onLoadMore: () -> Unit,
    onRetryLoadMore: () -> Unit,
    onRetry: () -> Unit,
    onAddClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onMessageShown: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val currentOnMessageShown by rememberUpdatedState(onMessageShown)

    // 스낵바가 사라진 뒤에 지운다. 표시 중에 화면이 회전하면 값이 남아 있으므로 다시 보여준다.
    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(getString(message))
        currentOnMessageShown()
    }

    Scaffold(
        topBar = { TaskListTopBar(onLogoutClick = onLogoutClick) },
        floatingActionButton = { AddTaskButton(onClick = onAddClick) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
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
                    TaskList(
                        tasks = content.tasks,
                        loadMore = content.loadMore,
                        onTaskClick = onTaskClick,
                        onTaskStatusClick = onTaskStatusClick,
                        onLoadMore = onLoadMore,
                        onRetryLoadMore = onRetryLoadMore,
                    )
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
            onLoadMore = {},
            onRetryLoadMore = {},
            onRetry = {},
            onAddClick = {},
            onLogoutClick = {},
            onMessageShown = {},
        )
    }
}
