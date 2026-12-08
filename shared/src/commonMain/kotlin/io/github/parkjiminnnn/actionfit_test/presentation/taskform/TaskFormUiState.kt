package io.github.parkjiminnnn.actionfit_test.presentation.taskform

import io.github.parkjiminnnn.actionfit_test.domain.model.TaskForm
import io.github.parkjiminnnn.actionfit_test.domain.validation.FieldError
import io.github.parkjiminnnn.actionfit_test.domain.validation.TaskField
import org.jetbrains.compose.resources.StringResource

/** 할 일 생성·수정 화면 상태. 한 화면을 생성과 수정에 함께 쓴다. */
data class TaskFormUiState(
    /** 수정이면 true. 상단 바 제목을 "할 일 추가" / "할 일 수정"으로 나눈다. */
    val isEdit: Boolean,
    val content: TaskFormContent,
)

/** 화면 본문. 넷 중 하나만 그린다. 생성은 처음부터 [TaskFormContent.Editing]으로 시작한다. */
sealed interface TaskFormContent {
    /** 수정할 할 일을 불러오는 중. */
    data object Loading : TaskFormContent

    /** 불러오기 실패. 다시 시도하면 성공할 수 있으므로 재시도 버튼을 보여준다. */
    data class Error(
        val message: StringResource,
    ) : TaskFormContent

    /** 수정하려는 할 일이 삭제되었거나 없음(404). 안내만 보여준다. */
    data object NotFound : TaskFormContent

    /** 입력 중. */
    data class Editing(
        /** 입력 칸에 적힌 값. */
        val form: TaskForm,
        /** 규칙을 어긴 칸과 이유. 비어 있으면 에러를 표시하지 않는다. */
        val fieldErrors: Map<TaskField, FieldError> = emptyMap(),
        /** 저장 요청 중. 입력과 저장 버튼을 막는다. */
        val isSaving: Boolean = false,
        /** 저장 요청 실패 문구. 스낵바로 보여준 뒤 지운다. */
        val saveError: StringResource? = null,
    ) : TaskFormContent
}
