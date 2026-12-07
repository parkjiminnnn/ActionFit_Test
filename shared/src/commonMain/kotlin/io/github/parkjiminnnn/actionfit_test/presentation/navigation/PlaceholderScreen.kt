package io.github.parkjiminnnn.actionfit_test.presentation.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.parkjiminnnn.actionfit_test.presentation.component.BackButton

/**
 * 화면 이동 흐름 확인용 임시 화면.
 * 로그인·목록·상세·생성/수정 화면 이슈(#4~#7)에서 실제 화면으로 교체한 뒤 삭제한다.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PlaceholderScreen(
    title: String,
    actions: List<Pair<String, () -> Unit>>,
    onBack: (() -> Unit)? = null,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = { if (onBack != null) BackButton(onClick = onBack) },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            actions.forEach { (label, onClick) ->
                OutlinedButton(onClick = onClick) { Text(label) }
            }
        }
    }
}
