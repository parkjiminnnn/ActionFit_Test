package io.github.parkjiminnnn.actionfit_test.presentation.taskdetail

import actionfit_test.shared.generated.resources.Res
import actionfit_test.shared.generated.resources.error_network
import actionfit_test.shared.generated.resources.error_not_found
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.parkjiminnnn.actionfit_test.presentation.component.ErrorContent
import io.github.parkjiminnnn.actionfit_test.presentation.component.LoadingContent
import io.github.parkjiminnnn.actionfit_test.presentation.theme.AppTheme
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationEventHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

/**
 * 할 일 상세 화면.
 *
 * 상태와 콜백만 받는다. 삭제는 확인 다이얼로그에서 "삭제"를 눌러야 [onDeleteConfirm]을 부른다.
 */
@Composable
fun TaskDetailScreen(
    state: TaskDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteConfirm: () -> Unit,
    onDeleteErrorShown: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val currentOnDeleteErrorShown by rememberUpdatedState(onDeleteErrorShown)
    val deleteError = (state as? TaskDetailUiState.Loaded)?.deleteError

    // 스낵바가 사라진 뒤에 지운다. 표시 중에 화면이 회전하면 값이 남아 있으므로 다시 보여준다.
    LaunchedEffect(deleteError) {
        if (deleteError == null) return@LaunchedEffect
        snackbarHostState.showSnackbar(getString(deleteError))
        currentOnDeleteErrorShown()
    }

    // 화면 회전 등으로 화면이 다시 만들어져도 다이얼로그가 닫히지 않도록 저장한다.
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    val loaded = state as? TaskDetailUiState.Loaded
    // 삭제 요청 중에 화면을 떠나면 삭제 결과(성공·실패)를 사용자가 알 수 없으므로 시스템 뒤로 가기도 막는다.
    NavigationEventHandler(state = rememberNavigationEventState(NavigationEventInfo.None), isBackEnabled = loaded?.isDeleting == true)

    Scaffold(
        topBar = {
            TaskDetailTopBar(
                showActions = loaded != null,
                actionsEnabled = loaded?.isDeleting == false,
                backEnabled = loaded?.isDeleting != true,
                onBack = onBack,
                onEditClick = onEditClick,
                onDeleteClick = { showDeleteDialog = true },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        val contentModifier = Modifier.fillMaxSize().padding(padding)
        when (state) {
            TaskDetailUiState.Loading -> LoadingContent(contentModifier)
            is TaskDetailUiState.Error ->
                ErrorContent(message = stringResource(state.message), onRetry = onRetry, modifier = contentModifier)
            TaskDetailUiState.NotFound ->
                ErrorContent(message = stringResource(Res.string.error_not_found), onRetry = null, modifier = contentModifier)
            is TaskDetailUiState.Loaded ->
                Column(modifier = contentModifier) {
                    if (state.isDeleting) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    TaskDetailInfo(
                        task = state.task,
                        modifier = Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
                    )
                }
        }
    }

    // 저장된 값이 남아 있어도 할 일을 불러오지 않았거나 삭제 중이면 띄우지 않는다.
    if (showDeleteDialog && loaded?.isDeleting == false) {
        DeleteConfirmDialog(
            onConfirm = {
                showDeleteDialog = false
                onDeleteConfirm()
            },
            onDismiss = { showDeleteDialog = false },
        )
    }
}

@Preview
@Composable
private fun TaskDetailScreenPreview() {
    TaskDetailScreenPreviewOf(TaskDetailUiState.Loaded(PreviewTask))
}

@Preview
@Composable
private fun TaskDetailScreenLoadingPreview() {
    TaskDetailScreenPreviewOf(TaskDetailUiState.Loading)
}

@Preview
@Composable
private fun TaskDetailScreenErrorPreview() {
    TaskDetailScreenPreviewOf(TaskDetailUiState.Error(Res.string.error_network))
}

@Preview
@Composable
private fun TaskDetailScreenNotFoundPreview() {
    TaskDetailScreenPreviewOf(TaskDetailUiState.NotFound)
}

@Composable
private fun TaskDetailScreenPreviewOf(state: TaskDetailUiState) {
    AppTheme {
        TaskDetailScreen(
            state = state,
            onBack = {},
            onRetry = {},
            onEditClick = {},
            onDeleteConfirm = {},
            onDeleteErrorShown = {},
        )
    }
}
