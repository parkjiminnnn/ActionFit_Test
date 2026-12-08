package io.github.parkjiminnnn.actionfit_test.presentation.taskform

import actionfit_test.shared.generated.resources.Res
import actionfit_test.shared.generated.resources.form_save
import actionfit_test.shared.generated.resources.form_saving
import actionfit_test.shared.generated.resources.title_task_create
import actionfit_test.shared.generated.resources.title_task_edit
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.parkjiminnnn.actionfit_test.presentation.component.BackButton
import io.github.parkjiminnnn.actionfit_test.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/**
 * 생성·수정 화면 상단 바. 뒤로 가기와 저장 버튼을 둔다.
 * 저장 버튼을 위에 두어 키보드가 올라와도 가려지지 않게 한다.
 *
 * @param showSave 입력 중일 때만 저장 버튼을 보여준다.
 * @param isSaving 저장 요청 중에는 버튼 자리에 진행 표시를 보여준다. 뒤로 가기 버튼도 막는다.
 */
@Composable
internal fun TaskFormTopBar(
    isEdit: Boolean,
    showSave: Boolean,
    isSaving: Boolean,
    onBack: () -> Unit,
    onSave: () -> Unit,
) {
    TopAppBar(
        title = { Text(stringResource(if (isEdit) Res.string.title_task_edit else Res.string.title_task_create)) },
        navigationIcon = { BackButton(onClick = onBack, enabled = !isSaving) },
        actions = {
            when {
                !showSave -> Unit
                isSaving -> {
                    val saving = stringResource(Res.string.form_saving)
                    Box(
                        modifier = Modifier.padding(horizontal = 16.dp).semantics { contentDescription = saving },
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                    }
                }
                else ->
                    TextButton(onClick = onSave) {
                        Text(stringResource(Res.string.form_save))
                    }
            }
        },
    )
}

@Preview
@Composable
private fun TaskFormTopBarPreview() {
    AppTheme {
        TaskFormTopBar(isEdit = false, showSave = true, isSaving = false, onBack = {}, onSave = {})
    }
}

@Preview
@Composable
private fun TaskFormTopBarSavingPreview() {
    AppTheme {
        TaskFormTopBar(isEdit = true, showSave = true, isSaving = true, onBack = {}, onSave = {})
    }
}
