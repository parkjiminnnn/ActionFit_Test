package io.github.parkjiminnnn.actionfit_test.presentation.taskdetail

import io.github.parkjiminnnn.actionfit_test.domain.model.Task
import org.jetbrains.compose.resources.StringResource

/** 할 일 상세 화면 상태. 넷 중 하나만 그린다. */
sealed interface TaskDetailUiState {
    /** 할 일을 불러오는 중. */
    data object Loading : TaskDetailUiState

    /** 불러오기 실패. 다시 시도하면 성공할 수 있으므로 재시도 버튼을 보여준다. */
    data class Error(
        val message: StringResource,
    ) : TaskDetailUiState

    /** 삭제되었거나 없는 할 일(404). 다시 시도해도 같은 결과이므로 안내만 보여준다. */
    data object NotFound : TaskDetailUiState

    /** 할 일 상세. */
    data class Loaded(
        val task: Task,
        /** 삭제 요청 중. 수정·삭제를 다시 누르지 못하게 막는다. */
        val isDeleting: Boolean = false,
        /** 삭제 요청 실패 문구. 할 일은 그대로 보여주고 스낵바로 알린 뒤 지운다. */
        val deleteError: StringResource? = null,
    ) : TaskDetailUiState
}
