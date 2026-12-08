package io.github.parkjiminnnn.actionfit_test.presentation.taskform

import actionfit_test.shared.generated.resources.Res
import actionfit_test.shared.generated.resources.error_network
import actionfit_test.shared.generated.resources.error_not_found
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskPriority
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskStatus
import io.github.parkjiminnnn.actionfit_test.domain.validation.FieldError
import io.github.parkjiminnnn.actionfit_test.domain.validation.TaskField
import io.github.parkjiminnnn.actionfit_test.presentation.component.ErrorContent
import io.github.parkjiminnnn.actionfit_test.presentation.component.LoadingContent
import io.github.parkjiminnnn.actionfit_test.presentation.theme.AppTheme
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationEventHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

/**
 * 할 일 생성·수정 화면. 한 화면을 생성과 수정에 함께 쓴다.
 *
 * 상태와 콜백만 받는다. 저장 실패 문구([TaskFormContent.Editing.saveError])는 스낵바로 보여준 뒤
 * [onSaveErrorShown]으로 지우게 한다.
 */
@Composable
fun TaskFormScreen(
    state: TaskFormUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onStatusSelect: (TaskStatus) -> Unit,
    onPrioritySelect: (TaskPriority) -> Unit,
    onDueDateChange: (LocalDate?) -> Unit,
    onSave: () -> Unit,
    onSaveErrorShown: () -> Unit,
) {
    val editing = state.content as? TaskFormContent.Editing
    // 저장 요청 중에 화면을 떠나면 저장 결과(성공·실패)를 사용자가 알 수 없으므로 시스템 뒤로 가기도 막는다.
    NavigationEventHandler(state = rememberNavigationEventState(NavigationEventInfo.None), isBackEnabled = editing?.isSaving == true)
    val snackbarHostState = remember { SnackbarHostState() }
    val currentOnSaveErrorShown by rememberUpdatedState(onSaveErrorShown)

    // 스낵바가 사라진 뒤에 지운다. 표시 중에 화면이 회전하면 값이 남아 있으므로 다시 보여준다.
    LaunchedEffect(editing?.saveError) {
        val saveError = editing?.saveError ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(getString(saveError))
        currentOnSaveErrorShown()
    }

    Scaffold(
        topBar = {
            TaskFormTopBar(
                isEdit = state.isEdit,
                showSave = editing != null,
                isSaving = editing?.isSaving == true,
                onBack = onBack,
                onSave = onSave,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        val contentModifier = Modifier.fillMaxSize().padding(padding)
        when (val content = state.content) {
            TaskFormContent.Loading -> LoadingContent(contentModifier)
            is TaskFormContent.Error ->
                ErrorContent(message = stringResource(content.message), onRetry = onRetry, modifier = contentModifier)
            TaskFormContent.NotFound ->
                ErrorContent(message = stringResource(Res.string.error_not_found), onRetry = null, modifier = contentModifier)
            is TaskFormContent.Editing -> {
                val enabled = !content.isSaving
                Column(
                    modifier =
                        contentModifier
                            .consumeWindowInsets(padding)
                            .imePadding()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    TitleField(
                        value = content.form.title,
                        onValueChange = onTitleChange,
                        error = content.fieldErrors[TaskField.TITLE],
                        enabled = enabled,
                    )
                    DescriptionField(
                        value = content.form.description,
                        onValueChange = onDescriptionChange,
                        error = content.fieldErrors[TaskField.DESCRIPTION],
                        enabled = enabled,
                    )
                    StatusSelector(selected = content.form.status, onSelect = onStatusSelect, enabled = enabled)
                    PrioritySelector(selected = content.form.priority, onSelect = onPrioritySelect, enabled = enabled)
                    DueDateField(date = content.form.dueDate, onDateChange = onDueDateChange, enabled = enabled)
                }
            }
        }
    }
}

@Preview
@Composable
private fun TaskFormScreenCreatePreview() {
    TaskFormScreenPreviewOf(TaskFormUiState(isEdit = false, content = TaskFormContent.Editing(EmptyPreviewForm)))
}

@Preview
@Composable
private fun TaskFormScreenEditPreview() {
    TaskFormScreenPreviewOf(TaskFormUiState(isEdit = true, content = TaskFormContent.Editing(PreviewForm)))
}

@Preview
@Composable
private fun TaskFormScreenValidationErrorPreview() {
    TaskFormScreenPreviewOf(
        TaskFormUiState(
            isEdit = false,
            content =
                TaskFormContent.Editing(
                    form = EmptyPreviewForm,
                    fieldErrors = mapOf(TaskField.TITLE to FieldError.Required),
                ),
        ),
    )
}

@Preview
@Composable
private fun TaskFormScreenSavingPreview() {
    TaskFormScreenPreviewOf(
        TaskFormUiState(isEdit = true, content = TaskFormContent.Editing(PreviewForm, isSaving = true)),
    )
}

@Preview
@Composable
private fun TaskFormScreenLoadingPreview() {
    TaskFormScreenPreviewOf(TaskFormUiState(isEdit = true, content = TaskFormContent.Loading))
}

@Preview
@Composable
private fun TaskFormScreenErrorPreview() {
    TaskFormScreenPreviewOf(TaskFormUiState(isEdit = true, content = TaskFormContent.Error(Res.string.error_network)))
}

@Composable
private fun TaskFormScreenPreviewOf(state: TaskFormUiState) {
    AppTheme {
        TaskFormScreen(
            state = state,
            onBack = {},
            onRetry = {},
            onTitleChange = {},
            onDescriptionChange = {},
            onStatusSelect = {},
            onPrioritySelect = {},
            onDueDateChange = {},
            onSave = {},
            onSaveErrorShown = {},
        )
    }
}
