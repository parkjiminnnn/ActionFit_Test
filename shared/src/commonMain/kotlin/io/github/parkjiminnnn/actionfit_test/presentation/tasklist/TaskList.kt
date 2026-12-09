package io.github.parkjiminnnn.actionfit_test.presentation.tasklist

import actionfit_test.shared.generated.resources.Res
import actionfit_test.shared.generated.resources.error_network
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.parkjiminnnn.actionfit_test.domain.model.Task
import io.github.parkjiminnnn.actionfit_test.presentation.theme.AppTheme

/**
 * 끝에서 이만큼 남았을 때 다음 페이지를 미리 요청한다.
 * 한 화면에 보이는 항목 수(약 5개)만큼 남겨, 응답을 기다리는 동안 스크롤해도 목록 끝에 닿지 않도록 한다.
 */
private const val LOAD_MORE_THRESHOLD = 5

/**
 * 할 일 목록과 무한 스크롤.
 *
 * 목록 끝에 가까워지면 [onLoadMore]를 부른다. 다음 페이지를 기다리는 중([LoadMoreState.HasMore])일 때만 부르므로,
 * 요청 중이거나 실패했거나 마지막 페이지면 다시 부르지 않는다. 실패 후에는 맨 아래 재시도 버튼으로만 다시 요청한다.
 *
 * 맨 위 할 일이 바뀌면(다른 화면에서 추가하는 등) 맨 위로 스크롤한다. 목록은 화면 맨 위에 보이던 항목을 기준으로 자리를 지키므로,
 * 그 위에 할 일이 새로 들어오면 화면 밖에 숨어 보이지 않기 때문이다.
 */
@Composable
internal fun TaskList(
    tasks: List<Task>,
    loadMore: LoadMoreState,
    onTaskClick: (Task) -> Unit,
    onTaskStatusClick: (Task) -> Unit,
    onLoadMore: () -> Unit,
    onRetryLoadMore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    // derivedStateOf는 처음 만든 람다를 계속 쓰므로, 바뀌는 목록 크기는 State로 읽어야 최신 값이 반영된다.
    val lastTaskIndex by rememberUpdatedState(tasks.lastIndex)
    val isNearEnd by remember {
        derivedStateOf {
            val lastVisibleIndex = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: return@derivedStateOf false
            // 맨 아래 푸터는 항목 수에 넣지 않는다. 할 일 기준으로 LOAD_MORE_THRESHOLD개가 남았을 때 요청한다.
            lastVisibleIndex >= lastTaskIndex - LOAD_MORE_THRESHOLD
        }
    }
    val currentOnLoadMore by rememberUpdatedState(onLoadMore)

    // 처음 그릴 때는 기억해 두기만 한다. 상세 화면에서 돌아왔을 때 복원한 스크롤 위치를 지키기 위해서다.
    val firstTaskId = tasks.firstOrNull()?.id
    var shownFirstTaskId by remember { mutableStateOf(firstTaskId) }
    LaunchedEffect(firstTaskId) {
        if (firstTaskId == shownFirstTaskId) return@LaunchedEffect
        shownFirstTaskId = firstTaskId
        listState.scrollToItem(0)
    }

    // 끝에 가까워졌거나, 한 페이지를 받은 뒤에도 여전히 끝 근처면(화면보다 목록이 짧은 경우) 다음 페이지를 요청한다.
    LaunchedEffect(isNearEnd, loadMore) {
        if (isNearEnd && loadMore == LoadMoreState.HasMore) currentOnLoadMore()
    }

    LazyColumn(
        state = listState,
        modifier = modifier,
        // 마지막 항목이 추가 버튼에 가려지지 않도록 아래 여백을 둔다.
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(tasks, key = { it.id }) { task ->
            TaskItem(
                task = task,
                onClick = { onTaskClick(task) },
                onStatusClick = { onTaskStatusClick(task) },
            )
        }
        item(key = "load_more_footer") {
            LoadMoreFooter(state = loadMore, onRetry = onRetryLoadMore)
        }
    }
}

@Preview
@Composable
private fun TaskListLoadingMorePreview() {
    TaskListPreviewOf(LoadMoreState.Loading)
}

@Preview
@Composable
private fun TaskListLoadMoreErrorPreview() {
    TaskListPreviewOf(LoadMoreState.Error(Res.string.error_network))
}

@Composable
private fun TaskListPreviewOf(loadMore: LoadMoreState) {
    AppTheme {
        Surface {
            TaskList(
                tasks = PreviewTasks,
                loadMore = loadMore,
                onTaskClick = {},
                onTaskStatusClick = {},
                onLoadMore = {},
                onRetryLoadMore = {},
            )
        }
    }
}
