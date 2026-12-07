package io.github.parkjiminnnn.actionfit_test.presentation.navigation

import actionfit_test.shared.generated.resources.Res
import actionfit_test.shared.generated.resources.title_login
import actionfit_test.shared.generated.resources.title_task_create
import actionfit_test.shared.generated.resources.title_task_detail
import actionfit_test.shared.generated.resources.title_task_edit
import actionfit_test.shared.generated.resources.title_task_list
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import org.jetbrains.compose.resources.stringResource

/**
 * 앱 전체 화면 이동.
 *
 * 각 화면은 이동 방법을 모르고 콜백만 받는다. 어디로 이동할지는 이 파일에서만 정한다.
 * 현재는 [PlaceholderScreen]으로 흐름만 연결해 두었고, 화면별 이슈에서 실제 화면으로 교체한다.
 */
@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = LoginRoute,
        modifier = modifier,
    ) {
        composable<LoginRoute> {
            PlaceholderScreen(
                title = stringResource(Res.string.title_login),
                actions =
                    listOf(
                        "로그인 성공" to { navController.navigateToTaskListClearingLogin() },
                    ),
            )
        }

        composable<TaskListRoute> {
            PlaceholderScreen(
                title = stringResource(Res.string.title_task_list),
                actions =
                    listOf(
                        "할 일 t_1 열기" to { navController.navigate(TaskDetailRoute(taskId = "t_1")) },
                        "할 일 추가" to { navController.navigate(TaskFormRoute()) },
                        "로그아웃" to { navController.navigateToLoginClearingAll() },
                    ),
            )
        }

        composable<TaskDetailRoute> { entry ->
            val route = entry.toRoute<TaskDetailRoute>()
            PlaceholderScreen(
                title = stringResource(Res.string.title_task_detail) + " (${route.taskId})",
                onBack = navController::navigateUp,
                actions =
                    listOf(
                        "수정" to { navController.navigate(TaskFormRoute(taskId = route.taskId)) },
                        "삭제 완료" to { navController.popBackStack() },
                    ),
            )
        }

        composable<TaskFormRoute> { entry ->
            val route = entry.toRoute<TaskFormRoute>()
            val title =
                if (route.taskId == null) {
                    stringResource(Res.string.title_task_create)
                } else {
                    stringResource(Res.string.title_task_edit) + " (${route.taskId})"
                }
            PlaceholderScreen(
                title = title,
                onBack = navController::navigateUp,
                actions = listOf("저장 완료" to { navController.popBackStack() }),
            )
        }
    }
}

/** 로그인 성공: 목록으로 이동하고, 뒤로 가기로 로그인 화면에 돌아오지 않도록 로그인 화면을 스택에서 뺀다. */
private fun NavHostController.navigateToTaskListClearingLogin() {
    navigate(TaskListRoute) {
        popUpTo<LoginRoute> { inclusive = true }
    }
}

/** 로그아웃·토큰 만료: 쌓인 화면을 모두 지우고 로그인 화면만 남긴다. */
private fun NavHostController.navigateToLoginClearingAll() {
    navigate(LoginRoute) {
        popUpTo(graph.id) { inclusive = true }
    }
}
