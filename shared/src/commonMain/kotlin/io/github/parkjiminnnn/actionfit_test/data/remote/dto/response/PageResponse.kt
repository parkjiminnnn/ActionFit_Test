package io.github.parkjiminnnn.actionfit_test.data.remote.dto.response

import kotlinx.serialization.Serializable

/** 페이지 단위 목록 응답. */
@Serializable
data class PageResponse<T>(
    val items: List<T>,
    val page: Int,
    val limit: Int,
    val total: Int,
    val hasNext: Boolean,
)
