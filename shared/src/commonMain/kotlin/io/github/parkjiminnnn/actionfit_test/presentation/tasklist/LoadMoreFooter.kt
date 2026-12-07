package io.github.parkjiminnnn.actionfit_test.presentation.tasklist

import actionfit_test.shared.generated.resources.Res
import actionfit_test.shared.generated.resources.common_loading
import actionfit_test.shared.generated.resources.common_retry
import actionfit_test.shared.generated.resources.error_network
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.parkjiminnnn.actionfit_test.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/**
 * 목록 맨 아래. 다음 페이지를 불러오는 중이면 진행 표시, 실패하면 문구와 재시도 버튼을 보여준다.
 * 다음 페이지를 기다리는 중([LoadMoreState.HasMore])이거나 끝([LoadMoreState.End])이면 아무것도 그리지 않는다.
 */
@Composable
internal fun LoadMoreFooter(
    state: LoadMoreState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (state) {
        LoadMoreState.HasMore, LoadMoreState.End -> Unit
        LoadMoreState.Loading -> {
            val loading = stringResource(Res.string.common_loading)
            Column(
                modifier = modifier.fillMaxWidth().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(32.dp).semantics { contentDescription = loading },
                )
            }
        }
        is LoadMoreState.Error ->
            Column(
                modifier = modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(state.message),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                OutlinedButton(onClick = onRetry) {
                    Text(stringResource(Res.string.common_retry))
                }
            }
    }
}

@Preview
@Composable
private fun LoadMoreFooterLoadingPreview() {
    AppTheme {
        Surface {
            LoadMoreFooter(state = LoadMoreState.Loading, onRetry = {})
        }
    }
}

@Preview
@Composable
private fun LoadMoreFooterErrorPreview() {
    AppTheme {
        Surface {
            LoadMoreFooter(state = LoadMoreState.Error(Res.string.error_network), onRetry = {})
        }
    }
}
