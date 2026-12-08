package io.github.parkjiminnnn.actionfit_test.data.remote.dto.response

import kotlinx.serialization.Serializable

/**
 * 모든 API의 공통 응답.
 * 성공: `{ "success": true, "data": ... }`, 실패: `{ "success": false, "error": { ... } }`
 */
@Serializable
data class ApiResponse<T>(
    val success: Boolean,
    val data: T? = null,
    val error: ErrorResponse? = null,
)
