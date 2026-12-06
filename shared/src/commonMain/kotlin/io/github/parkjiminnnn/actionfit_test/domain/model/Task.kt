package io.github.parkjiminnnn.actionfit_test.domain.model

import kotlinx.datetime.LocalDate
import kotlin.time.Instant

data class Task(
    val id: String,
    val userId: String,
    val title: String,
    /** 내용이 없으면 빈 문자열. null은 사용하지 않는다. */
    val description: String,
    val status: TaskStatus,
    val priority: TaskPriority,
    /** 날짜만 가진다(시각 없음). 마감일이 없으면 null. */
    val dueDate: LocalDate?,
    val createdAt: Instant,
    val updatedAt: Instant,
)

enum class TaskStatus {
    TODO,
    DOING,
    DONE,
    ;

    /** 목록에서 빠르게 상태를 바꿀 때의 순환 순서: TODO → DOING → DONE → TODO */
    fun next(): TaskStatus =
        when (this) {
            TODO -> DOING
            DOING -> DONE
            DONE -> TODO
        }
}

enum class TaskPriority(
    /** 우선순위 정렬 기준. 클수록 높다. */
    val weight: Int,
) {
    LOW(0),
    MEDIUM(1),
    HIGH(2),
}
