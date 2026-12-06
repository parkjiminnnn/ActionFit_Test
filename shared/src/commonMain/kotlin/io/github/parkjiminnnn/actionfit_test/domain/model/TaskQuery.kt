package io.github.parkjiminnnn.actionfit_test.domain.model

/** 할 일 목록 조회 조건. */
data class TaskQuery(
    /** null이면 전체 상태. */
    val status: TaskStatus? = null,
    val sort: TaskSort = TaskSort.CREATED_AT,
    val order: SortOrder = SortOrder.DESC,
    /** 1부터 시작한다. */
    val page: Int = 1,
    val limit: Int = DEFAULT_LIMIT,
) {
    init {
        require(page >= 1) { "page는 1 이상이어야 합니다: $page" }
        require(limit in 1..MAX_LIMIT) { "limit은 1~$MAX_LIMIT 사이여야 합니다: $limit" }
    }

    /** 같은 조건으로 다음 페이지를 요청할 때 사용한다. */
    fun nextPage(): TaskQuery = copy(page = page + 1)

    companion object {
        const val DEFAULT_LIMIT = 20
        const val MAX_LIMIT = 50
    }
}

enum class TaskSort {
    DUE_DATE,
    PRIORITY,
    CREATED_AT,
}

enum class SortOrder {
    ASC,
    DESC,
}
