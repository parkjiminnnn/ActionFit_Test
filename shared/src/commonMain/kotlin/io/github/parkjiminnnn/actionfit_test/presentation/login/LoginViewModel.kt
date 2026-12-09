package io.github.parkjiminnnn.actionfit_test.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.parkjiminnnn.actionfit_test.domain.error.DomainError
import io.github.parkjiminnnn.actionfit_test.domain.repository.AuthRepository
import io.github.parkjiminnnn.actionfit_test.presentation.error.toMessageResource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * 로그인 화면의 상태와 동작.
 *
 * 로그인에 성공해도 화면 이동은 하지 않는다. 화면 이동은 로그인 여부([AuthRepository.isLoggedIn])를 보고 한 곳에서 정한다.
 */
class LoginViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    /** 입력을 고치면 이전 실패 문구는 지운다. */
    fun onEmailChange(email: String) = _state.update { it.copy(email = email, error = null) }

    fun onPasswordChange(password: String) = _state.update { it.copy(password = password, error = null) }

    fun login() {
        val current = _state.value
        if (!current.canSubmit) return
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            try {
                authRepository.login(email = current.email.trim(), password = current.password)
                // 성공하면 곧 로그인 화면을 떠나므로, 그 사이 버튼을 다시 누르지 못하게 로딩 상태를 유지한다.
            } catch (e: DomainError) {
                _state.update { it.copy(isLoading = false, error = e.toMessageResource()) }
            }
        }
    }
}
