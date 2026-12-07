package io.github.parkjiminnnn.actionfit_test.presentation.error

import actionfit_test.shared.generated.resources.Res
import actionfit_test.shared.generated.resources.error_forbidden
import actionfit_test.shared.generated.resources.error_invalid_credentials
import actionfit_test.shared.generated.resources.error_network
import actionfit_test.shared.generated.resources.error_not_found
import actionfit_test.shared.generated.resources.error_server
import actionfit_test.shared.generated.resources.error_unauthorized
import actionfit_test.shared.generated.resources.error_validation
import io.github.parkjiminnnn.actionfit_test.domain.error.DomainError
import org.jetbrains.compose.resources.StringResource

/**
 * 실패를 사용자에게 보여줄 문구로 바꾼다.
 *
 * 도메인은 화면 문구를 모르므로, 에러 타입 → 문구 대응은 presentation 계층이 정한다.
 * [DomainError]가 아닌 예외(예상하지 못한 버그 등)는 일반 오류 문구로 보여준다.
 */
fun Throwable.toMessageResource(): StringResource =
    when (this) {
        is DomainError.InvalidCredentials -> Res.string.error_invalid_credentials
        is DomainError.Unauthorized -> Res.string.error_unauthorized
        is DomainError.Forbidden -> Res.string.error_forbidden
        is DomainError.NotFound -> Res.string.error_not_found
        is DomainError.Validation -> Res.string.error_validation
        is DomainError.Network -> Res.string.error_network
        is DomainError.Server -> Res.string.error_server
        else -> Res.string.error_server
    }
