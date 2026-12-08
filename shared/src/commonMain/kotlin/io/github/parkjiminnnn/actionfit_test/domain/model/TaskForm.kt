package io.github.parkjiminnnn.actionfit_test.domain.model

import kotlinx.datetime.LocalDate

/**
 * 할 일 생성·수정 입력.
 *
 * 수정 시에도 모든 필드를 담아 보낸다. 바뀐 필드만 보내면 `dueDate = null`이
 * "변경 안 함"인지 "마감일 삭제"인지 구분할 수 없기 때문이다.
 */
data class TaskForm(
    val title: String,
    val description: String = "",
    val status: TaskStatus = TaskStatus.TODO,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val dueDate: LocalDate? = null,
) {
    /** 저장 전에 텍스트 앞뒤 공백을 제거한 입력. */
    fun normalized(): TaskForm =
        copy(
            title = title.trim(),
            description = description.trim(),
        )

    companion object {
        /**
         * 기존 할 일을 수정 화면의 초기값으로 옮길 때 사용한다.
         * [Task]와 입력 필드를 따로 두므로, 입력 필드를 추가하면 여기에도 함께 추가한다.
         */
        fun from(task: Task): TaskForm =
            TaskForm(
                title = task.title,
                description = task.description,
                status = task.status,
                priority = task.priority,
                dueDate = task.dueDate,
            )
    }
}
