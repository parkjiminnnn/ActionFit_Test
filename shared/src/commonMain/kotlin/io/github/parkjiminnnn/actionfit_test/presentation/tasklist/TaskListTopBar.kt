package io.github.parkjiminnnn.actionfit_test.presentation.tasklist

import actionfit_test.shared.generated.resources.Res
import actionfit_test.shared.generated.resources.ic_more_vert
import actionfit_test.shared.generated.resources.logout
import actionfit_test.shared.generated.resources.menu_more
import actionfit_test.shared.generated.resources.title_task_list
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import io.github.parkjiminnnn.actionfit_test.presentation.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** 목록 화면 상단 바. 오른쪽 더보기(⋮) 메뉴에서 로그아웃한다. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TaskListTopBar(onLogoutClick: () -> Unit) {
    var menuExpanded by remember { mutableStateOf(false) }

    TopAppBar(
        title = { Text(stringResource(Res.string.title_task_list)) },
        actions = {
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_more_vert),
                        contentDescription = stringResource(Res.string.menu_more),
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(Res.string.logout)) },
                        onClick = {
                            menuExpanded = false
                            onLogoutClick()
                        },
                    )
                }
            }
        },
    )
}

@Preview
@Composable
private fun TaskListTopBarPreview() {
    AppTheme {
        TaskListTopBar(onLogoutClick = {})
    }
}
