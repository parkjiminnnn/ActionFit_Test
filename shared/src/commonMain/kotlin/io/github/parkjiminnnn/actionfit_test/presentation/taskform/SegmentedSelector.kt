package io.github.parkjiminnnn.actionfit_test.presentation.taskform

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.parkjiminnnn.actionfit_test.presentation.theme.AppTheme

/** 이름 아래에 선택지를 한 줄로 나란히 두고 하나만 고르게 한다. 상태·우선순위 선택에 쓴다. */
@Composable
internal fun <T> SegmentedSelector(
    label: String,
    options: List<T>,
    selected: T,
    optionLabel: @Composable (T) -> String,
    onSelect: (T) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            options.forEachIndexed { index, option ->
                SegmentedButton(
                    selected = option == selected,
                    onClick = { onSelect(option) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                    enabled = enabled,
                    label = { Text(optionLabel(option)) },
                )
            }
        }
    }
}

@Preview
@Composable
private fun SegmentedSelectorPreview() {
    AppTheme {
        Surface {
            SegmentedSelector(
                label = "선택",
                options = listOf("하나", "둘", "셋"),
                selected = "둘",
                optionLabel = { it },
                onSelect = {},
                enabled = true,
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
