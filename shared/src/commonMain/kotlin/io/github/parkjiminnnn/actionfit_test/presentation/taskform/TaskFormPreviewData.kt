package io.github.parkjiminnnn.actionfit_test.presentation.taskform

import io.github.parkjiminnnn.actionfit_test.domain.model.TaskForm
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskPriority
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskStatus
import kotlinx.datetime.LocalDate

/** 생성 화면 Preview용 빈 입력. */
internal val EmptyPreviewForm = TaskForm(title = "")

/** 수정 화면 Preview용 입력. */
internal val PreviewForm =
    TaskForm(
        title = "과제 README 작성",
        description = "필수 항목 8개를 채우고, 빌드 방법과 API 명세를 정리한다.",
        status = TaskStatus.DOING,
        priority = TaskPriority.HIGH,
        dueDate = LocalDate(2026, 12, 9),
    )
