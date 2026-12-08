package io.github.parkjiminnnn.actionfit_test.data.remote.dto.response

import kotlinx.serialization.Serializable

@Serializable
data class TaskResponse(
    val id: String,
    val userId: String,
    val title: String,
    /** 명세 예시는 빈 문자열이지만, 실서버가 null을 줄 수도 있어 받아 둔다. */
    val description: String? = null,
    /** `todo` / `doing` / `done` */
    val status: String,
    /** `low` / `medium` / `high` */
    val priority: String,
    /** `2026-12-10` 형식. 없으면 null. */
    val dueDate: String? = null,
    /** ISO 8601. 예: `2026-12-01T09:00:00Z` */
    val createdAt: String,
    val updatedAt: String,
)
