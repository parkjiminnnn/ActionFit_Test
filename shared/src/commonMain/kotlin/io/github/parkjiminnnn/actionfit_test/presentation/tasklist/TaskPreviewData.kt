package io.github.parkjiminnnn.actionfit_test.presentation.tasklist

import io.github.parkjiminnnn.actionfit_test.domain.model.Task
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskPriority
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskStatus
import kotlinx.datetime.LocalDate
import kotlin.time.Instant

/** 목록 화면 Preview에서 함께 쓰는 가짜 할 일. */
internal val PreviewTasks =
    listOf(
        previewTask("t_1", "과제 README 작성", TaskStatus.DOING, TaskPriority.HIGH, LocalDate(2026, 12, 9)),
        previewTask("t_2", "Release APK 빌드", TaskStatus.TODO, TaskPriority.MEDIUM, LocalDate(2026, 12, 9)),
        previewTask("t_3", "도메인 계층 설계", TaskStatus.DONE, TaskPriority.LOW, null),
    )

private fun previewTask(
    id: String,
    title: String,
    status: TaskStatus,
    priority: TaskPriority,
    dueDate: LocalDate?,
) = Task(
    id = id,
    userId = "u_1",
    title = title,
    description = "",
    status = status,
    priority = priority,
    dueDate = dueDate,
    createdAt = Instant.parse("2026-12-01T09:00:00Z"),
    updatedAt = Instant.parse("2026-12-01T09:00:00Z"),
)
