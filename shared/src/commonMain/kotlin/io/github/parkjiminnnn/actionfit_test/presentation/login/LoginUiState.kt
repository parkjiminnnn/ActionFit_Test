package io.github.parkjiminnnn.actionfit_test.presentation.login

import org.jetbrains.compose.resources.StringResource

/**
 * 로그인 화면 상태.
 *
 * [error]는 화면에 보여줄 실패 문구다. 예외를 문구로 바꾸는 일은 `toMessageResource()`가 맡는다.
 */
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: StringResource? = null,
) {
    /** 로그인 버튼을 누를 수 있는지. 요청 중에는 중복 요청을 막는다. */
    val canSubmit: Boolean
        get() = email.isNotBlank() && password.isNotEmpty() && !isLoading
}
