package io.github.parkjiminnnn.actionfit_test.presentation.navigation

import kotlinx.serialization.Serializable

/**
 * 화면 경로. Navigation Compose가 직렬화해서 인자를 전달하므로
 * 문자열 경로("detail/{id}")를 직접 조립하지 않고 타입으로 이동한다.
 */
@Serializable
data object LoginRoute

@Serializable
data object TaskListRoute

@Serializable
data class TaskDetailRoute(
    val taskId: String,
)

/** [taskId]가 null이면 생성, 있으면 수정. */
@Serializable
data class TaskFormRoute(
    val taskId: String? = null,
)
