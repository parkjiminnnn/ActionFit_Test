package io.github.parkjiminnnn.actionfit_test.data.remote.dto.request

import kotlinx.serialization.Serializable

/** PATCH /tasks/:id(목록의 빠른 상태 변경) 요청. 상태만 보낸다. */
@Serializable
data class StatusRequest(
    val status: String,
)
