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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.parkjiminnnn.actionfit_test.presentation.component.ErrorContent
import io.github.parkjiminnnn.actionfit_test.presentation.component.LoadingContent
import io.github.parkjiminnnn.actionfit_test.presentation.theme.AppTheme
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
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    val loaded = state as? TaskDetailUiState.Loaded

    Scaffold(
        topBar = {
            TaskDetailTopBar(
                showActions = loaded != null,
                actionsEnabled = loaded?.isDeleting == false,
                onBack = onBack,
                onEditClick = onEditClick,
                onDeleteClick = { showDeleteDialog = true },
            )
        },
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

    if (showDeleteDialog) {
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
        )
    }
}
