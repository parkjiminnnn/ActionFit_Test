package io.github.parkjiminnnn.actionfit_test.domain.model

/**
 * 할 일이 바뀐 내용. 한 화면에서 바꾼 결과를 다른 화면(목록, 상세)이 다시 요청하지 않고 반영할 때 쓴다.
 */
sealed interface TaskChange {
    data class Created(
        val task: Task,
    ) : TaskChange

    /** 수정 또는 상태 변경. [task]는 바뀐 뒤의 값이다. */
    data class Updated(
        val task: Task,
    ) : TaskChange

    data class Deleted(
        val id: String,
    ) : TaskChange
}
