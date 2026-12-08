package io.github.parkjiminnnn.actionfit_test.data.remote.dto.request

import kotlinx.serialization.Serializable

/**
 * POST /tasks, PATCH /tasks/:id(수정 화면) 요청.
 *
 * 수정 시에도 모든 필드를 보낸다. [dueDate]가 null이면 마감일 삭제라는 뜻이므로 JSON에 `null`로 담아 보낸다.
 */
@Serializable
data class TaskRequest(
    val title: String,
    val description: String,
    val status: String,
    val priority: String,
    val dueDate: String?,
)
