package io.github.parkjiminnnn.actionfit_test.presentation.taskdetail

import io.github.parkjiminnnn.actionfit_test.domain.model.Task
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskPriority
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskStatus
import kotlinx.datetime.LocalDate
import kotlin.time.Instant

/** 상세 화면 Preview에서 함께 쓰는 가짜 할 일. */
internal val PreviewTask =
    Task(
        id = "t_1",
        userId = "u_1",
        title = "과제 README 작성",
        description = "필수 항목 8개를 채우고, 빌드 방법과 API 명세를 정리한다.",
        status = TaskStatus.DOING,
        priority = TaskPriority.HIGH,
        dueDate = LocalDate(2026, 12, 9),
        createdAt = Instant.parse("2026-12-01T09:00:00Z"),
        updatedAt = Instant.parse("2026-12-07T05:30:00Z"),
    )
