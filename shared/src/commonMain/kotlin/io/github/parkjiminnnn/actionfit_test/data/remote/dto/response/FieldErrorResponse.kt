package io.github.parkjiminnnn.actionfit_test.data.remote.dto.response

import kotlinx.serialization.Serializable

/**
 * 필드별 검증 실패.
 *
 * 명세는 필드별 메시지만 정하지만, 앱이 문구를 직접 정할 수 있도록 [code]와 [max]를 함께 보낸다.
 */
@Serializable
data class FieldErrorResponse(
    /** companion의 코드 중 하나. */
    val code: String,
    val message: String,
    /** [TOO_LONG]일 때 최대 글자 수. */
    val max: Int? = null,
) {
    /** [code] 값. */
    companion object {
        const val REQUIRED = "REQUIRED"
        const val TOO_LONG = "TOO_LONG"
    }
}
