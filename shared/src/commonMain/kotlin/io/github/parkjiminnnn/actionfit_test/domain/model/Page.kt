package io.github.parkjiminnnn.actionfit_test.domain.model

/** 페이지 단위 조회 결과. */
data class Page<T>(
    val items: List<T>,
    val page: Int,
    val total: Int,
    /** 다음 페이지 존재 여부. 무한 스크롤에서 추가 요청 여부를 판단한다. */
    val hasNext: Boolean,
)
