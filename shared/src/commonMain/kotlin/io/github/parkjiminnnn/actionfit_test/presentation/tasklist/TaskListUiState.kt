package io.github.parkjiminnnn.actionfit_test.presentation.tasklist

import io.github.parkjiminnnn.actionfit_test.domain.model.SortOrder
import io.github.parkjiminnnn.actionfit_test.domain.model.Task
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskSort
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskStatus
import org.jetbrains.compose.resources.StringResource

/** 할 일 목록 화면 상태. */
data class TaskListUiState(
    val filter: TaskFilter = TaskFilter(),
    val content: TaskListContent = TaskListContent.Loading,
    /** 목록은 그대로 두고 잠깐 알릴 실패 문구(빠른 상태 변경 실패 등). 스낵바로 보여준 뒤 지운다. */
    val message: StringResource? = null,
)

/** 사용자가 고른 조회 조건. 본문이 로딩·에러여도 유지된다. */
data class TaskFilter(
    /** null이면 전체. */
    val status: TaskStatus? = null,
    val sort: TaskSort = TaskSort.CREATED_AT,
    val order: SortOrder = SortOrder.DESC,
)

/** 화면 본문. 넷 중 하나만 그린다. */
sealed interface TaskListContent {
    /** 첫 페이지 로딩. */
    data object Loading : TaskListContent

    /** 첫 페이지 실패. 화면 전체를 에러와 재시도 버튼으로 보여준다. */
    data class Error(
        val message: StringResource,
    ) : TaskListContent

    /** 조건에 맞는 할 일이 없음. */
    data object Empty : TaskListContent

    /** 할 일 목록. [tasks]는 비어 있지 않다. */
    data class Loaded(
        val tasks: List<Task>,
        val loadMore: LoadMoreState,
    ) : TaskListContent
}

/** 목록 맨 아래(다음 페이지) 상태. */
sealed interface LoadMoreState {
    /** 다음 페이지가 있고, 목록 끝에 닿으면 요청한다. */
    data object HasMore : LoadMoreState

    data object Loading : LoadMoreState

    /** 다음 페이지 실패. 목록은 유지하고 맨 아래에 재시도 버튼을 보여준다. */
    data class Error(
        val message: StringResource,
    ) : LoadMoreState

    /** 마지막 페이지까지 받음. */
    data object End : LoadMoreState
}
