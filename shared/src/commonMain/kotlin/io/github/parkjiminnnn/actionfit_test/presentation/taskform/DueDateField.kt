package io.github.parkjiminnnn.actionfit_test.presentation.taskform

import actionfit_test.shared.generated.resources.Res
import actionfit_test.shared.generated.resources.form_due_date
import actionfit_test.shared.generated.resources.form_due_date_clear
import actionfit_test.shared.generated.resources.form_due_date_none
import actionfit_test.shared.generated.resources.ic_calendar
import actionfit_test.shared.generated.resources.ic_close
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.parkjiminnnn.actionfit_test.presentation.format.toDisplayText
import io.github.parkjiminnnn.actionfit_test.presentation.theme.AppTheme
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * 마감일 칸. 칸을 누르면 달력이 열리고, 오른쪽 ✕ 버튼으로 마감일을 지운다.
 *
 * 입력 칸 모양만 빌려 쓰고 키보드 입력은 받지 않는다.
 * 칸 위에 누를 수 있는 영역을 겹쳐 두고, 스크린 리더에는 "마감일, 2026.12.09" 버튼 하나로 읽히게 한다.
 */
@Composable
internal fun DueDateField(
    date: LocalDate?,
    onDateChange: (LocalDate?) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    // 화면 회전 후에도 달력이 닫히지 않도록 저장한다.
    var showPicker by rememberSaveable { mutableStateOf(false) }
    val label = stringResource(Res.string.form_due_date)
    val valueText = date?.toDisplayText() ?: stringResource(Res.string.form_due_date_none)

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.weight(1f)) {
            OutlinedTextField(
                value = valueText,
                onValueChange = {},
                readOnly = true,
                enabled = enabled,
                label = { Text(label) },
                trailingIcon = { Icon(painterResource(Res.drawable.ic_calendar), contentDescription = null) },
                modifier = Modifier.fillMaxWidth().clearAndSetSemantics {},
            )
            Box(
                modifier =
                    Modifier
                        .matchParentSize()
                        .padding(top = 8.dp)
                        .clip(MaterialTheme.shapes.extraSmall)
                        .clickable(enabled = enabled, role = Role.Button) { showPicker = true }
                        .semantics { contentDescription = "$label, $valueText" },
            )
        }
        if (date != null) {
            IconButton(onClick = { onDateChange(null) }, enabled = enabled) {
                Icon(
                    painter = painterResource(Res.drawable.ic_close),
                    contentDescription = stringResource(Res.string.form_due_date_clear),
                )
            }
        }
    }

    if (showPicker && enabled) {
        DueDatePickerDialog(
            initial = date,
            onConfirm = {
                showPicker = false
                onDateChange(it)
            },
            onDismiss = { showPicker = false },
        )
    }
}

@Preview
@Composable
private fun DueDateFieldPreview() {
    AppTheme {
        Surface {
            DueDateField(
                date = LocalDate(2026, 12, 9),
                onDateChange = {},
                enabled = true,
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Preview
@Composable
private fun DueDateFieldEmptyPreview() {
    AppTheme {
        Surface {
            DueDateField(
                date = null,
                onDateChange = {},
                enabled = true,
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
