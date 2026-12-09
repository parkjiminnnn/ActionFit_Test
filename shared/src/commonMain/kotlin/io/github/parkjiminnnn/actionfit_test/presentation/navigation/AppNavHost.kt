package io.github.parkjiminnnn.actionfit_test.presentation.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.parkjiminnnn.actionfit_test.di.AppContainer
import io.github.parkjiminnnn.actionfit_test.presentation.login.LoginScreen
import io.github.parkjiminnnn.actionfit_test.presentation.login.LoginViewModel
import io.github.parkjiminnnn.actionfit_test.presentation.taskdetail.TaskDetailScreen
import io.github.parkjiminnnn.actionfit_test.presentation.taskdetail.TaskDetailViewModel
import io.github.parkjiminnnn.actionfit_test.presentation.taskform.TaskFormScreen
import io.github.parkjiminnnn.actionfit_test.presentation.taskform.TaskFormViewModel
import io.github.parkjiminnnn.actionfit_test.presentation.tasklist.TaskListScreen
import io.github.parkjiminnnn.actionfit_test.presentation.tasklist.TaskListViewModel
import io.github.parkjiminnnn.actionfit_test.domain.usecase.SaveTaskUseCase
import io.github.parkjiminnnn.actionfit_test.domain.usecase.ToggleTaskStatusUseCase
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute

/**
 * 앱 전체 화면 이동.
 *
 * 각 화면은 이동 방법을 모르고 콜백만 받는다. 어디로 이동할지는 이 파일에서만 정한다.
 *
 * 로그인·로그아웃·토큰 만료에 따른 이동은 로그인 여부([io.github.parkjiminnnn.actionfit_test.domain.repository.AuthRepository.isLoggedIn])를 보고 여기서만 정한다.
 * 그래서 로그인 화면은 성공 후 어디로 갈지, 다른 화면은 토큰이 만료됐을 때 어떻게 할지 알 필요가 없다.
 *
 * 첫 화면은 앱을 켤 때 저장된 세션을 불러와 정한다([StartViewModel]). 확인하는 동안은 빈 화면을 보여,
 * 로그인 화면이 잠깐 보였다가 목록으로 넘어가는 깜빡임이 없게 한다.
 */
@Composable
fun AppNavHost(
    container: AppContainer,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    val startViewModel = viewModel { StartViewModel(container.authRepository) }
    val start by startViewModel.destination.collectAsStateWithLifecycle()
    val startDestination =
        when (start) {
            StartDestination.Login -> LoginRoute
            StartDestination.TaskList -> TaskListRoute
            null -> {
                Box(modifier = modifier.fillMaxSize())
                return
            }
        }

    LaunchedEffect(navController) {
        container.authRepository.isLoggedIn.collect { isLoggedIn ->
            // 화면 그래프가 준비되기 전이면 아직 첫 화면에 있다. 첫 화면은 로그인 여부로 정했으므로 할 일이 없다.
            val destination = navController.currentDestination ?: return@collect
            val atLogin = destination.hasRoute<LoginRoute>()
            when {
                isLoggedIn && atLogin -> navController.navigateToTaskListClearingLogin()
                !isLoggedIn && !atLogin -> navController.navigateToLoginClearingAll()
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
    ) {
        composable<LoginRoute> {
            val viewModel = viewModel { LoginViewModel(container.authRepository) }
            val state by viewModel.state.collectAsStateWithLifecycle()
            LoginScreen(
                state = state,
                onEmailChange = viewModel::onEmailChange,
                onPasswordChange = viewModel::onPasswordChange,
                onLoginClick = viewModel::login,
            )
        }

        composable<TaskListRoute> {
            val viewModel =
                viewModel {
                    TaskListViewModel(
                        taskRepository = container.taskRepository,
                        authRepository = container.authRepository,
                        toggleTaskStatus = ToggleTaskStatusUseCase(container.taskRepository),
                    )
                }
            val state by viewModel.state.collectAsStateWithLifecycle()
            TaskListScreen(
                state = state,
                onStatusFilterSelect = viewModel::onStatusFilterSelect,
                onSortSelect = viewModel::onSortSelect,
                onOrderSelect = viewModel::onOrderSelect,
                onTaskClick = { task -> navController.navigate(TaskDetailRoute(taskId = task.id)) },
                onTaskStatusClick = viewModel::onTaskStatusClick,
                onLoadMore = viewModel::loadMore,
                onRetryLoadMore = viewModel::retryLoadMore,
                onRetry = viewModel::retry,
                onAddClick = { navController.navigate(TaskFormRoute()) },
                onLogoutClick = viewModel::logout,
                onMessageShown = viewModel::onMessageShown,
            )
        }

        composable<TaskDetailRoute> { entry ->
            val route = entry.toRoute<TaskDetailRoute>()
            val viewModel = viewModel { TaskDetailViewModel(taskId = route.taskId, taskRepository = container.taskRepository) }
            val state by viewModel.state.collectAsStateWithLifecycle()
            LaunchedEffect(viewModel) { viewModel.deleted.collect { navController.popBackStack() } }
            TaskDetailScreen(
                state = state,
                onBack = navController::navigateUp,
                onRetry = viewModel::retry,
                onEditClick = { navController.navigate(TaskFormRoute(taskId = route.taskId)) },
                onDeleteConfirm = viewModel::delete,
                onDeleteErrorShown = viewModel::onDeleteErrorShown,
            )
        }

        composable<TaskFormRoute> { entry ->
            val route = entry.toRoute<TaskFormRoute>()
            val viewModel =
                viewModel {
                    TaskFormViewModel(
                        taskId = route.taskId,
                        taskRepository = container.taskRepository,
                        saveTask = SaveTaskUseCase(container.taskRepository),
                    )
                }
            val state by viewModel.state.collectAsStateWithLifecycle()
            // 목록·상세는 변경 알림으로 저장 결과를 반영하므로 결과를 넘기지 않고 돌아가기만 한다.
            LaunchedEffect(viewModel) { viewModel.saved.collect { navController.popBackStack() } }
            TaskFormScreen(
                state = state,
                onBack = navController::navigateUp,
                onRetry = viewModel::retry,
                onTitleChange = viewModel::onTitleChange,
                onDescriptionChange = viewModel::onDescriptionChange,
                onStatusSelect = viewModel::onStatusSelect,
                onPrioritySelect = viewModel::onPrioritySelect,
                onDueDateChange = viewModel::onDueDateChange,
                onSave = viewModel::save,
                onSaveErrorShown = viewModel::onSaveErrorShown,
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
