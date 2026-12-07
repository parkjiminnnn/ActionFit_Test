package io.github.parkjiminnnn.actionfit_test.presentation.component

import actionfit_test.shared.generated.resources.Res
import actionfit_test.shared.generated.resources.common_loading
import actionfit_test.shared.generated.resources.common_retry
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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

/*
 * 모든 화면이 공통으로 쓰는 로딩 / 에러 / 빈 상태 화면.
 * 화면마다 따로 만들지 않고 이 컴포넌트를 써서 모양과 동작을 통일한다.
 */

@Composable
fun LoadingContent(modifier: Modifier = Modifier) {
    val description = stringResource(Res.string.common_loading)
    Box(
        modifier = modifier.fillMaxSize().semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

/** [onRetry]가 null이면 재시도 버튼을 숨긴다. */
@Composable
fun ErrorContent(
    message: String,
    onRetry: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    CenteredMessage(
        message = message,
        modifier = modifier,
    ) {
        if (onRetry != null) {
            OutlinedButton(onClick = onRetry) {
                Text(stringResource(Res.string.common_retry))
            }
        }
    }
}

/** [action]에는 "할 일 추가"처럼 빈 상태에서 할 수 있는 다음 행동을 넣는다. */
@Composable
fun EmptyContent(
    message: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    CenteredMessage(
        message = message,
        modifier = modifier,
    ) {
        action?.invoke()
    }
}

@Composable
private fun CenteredMessage(
    message: String,
    modifier: Modifier,
    bottom: @Composable () -> Unit,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        bottom()
    }
}

@Preview
@Composable
private fun LoadingContentPreview() {
    AppTheme { LoadingContent() }
}

@Preview
@Composable
private fun ErrorContentPreview() {
    AppTheme {
        ErrorContent(message = "네트워크에 연결할 수 없습니다. 연결 상태를 확인해 주세요.", onRetry = {})
    }
}

@Preview
@Composable
private fun EmptyContentPreview() {
    AppTheme {
        EmptyContent(message = "아직 할 일이 없습니다.") {
            OutlinedButton(onClick = {}) { Text("할 일 추가") }
        }
    }
}
