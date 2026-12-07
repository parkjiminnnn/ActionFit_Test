package io.github.parkjiminnnn.actionfit_test.presentation.component

import actionfit_test.shared.generated.resources.Res
import actionfit_test.shared.generated.resources.common_back
import actionfit_test.shared.generated.resources.ic_arrow_back
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** 상단 바의 뒤로 가기 버튼. */
@Composable
fun BackButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            painter = painterResource(Res.drawable.ic_arrow_back),
            contentDescription = stringResource(Res.string.common_back),
        )
    }
}

@Preview
@Composable
private fun BackButtonPreview() {
    BackButton{}
}
