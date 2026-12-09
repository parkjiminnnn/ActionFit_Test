package io.github.parkjiminnnn.actionfit_test.presentation.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.parkjiminnnn.actionfit_test.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** 앱을 켰을 때 처음 보여줄 화면. */
enum class StartDestination {
    Login,
    TaskList,
}

/**
 * 앱을 켤 때 저장된 세션을 한 번 불러와 첫 화면을 정한다.
 *
 * 화면 회전 등으로 화면이 다시 만들어져도 ViewModel은 남으므로 세션을 다시 읽지 않는다.
 */
class StartViewModel(
    authRepository: AuthRepository,
) : ViewModel() {
    private val _destination = MutableStateFlow<StartDestination?>(null)

    /** 첫 화면. 세션을 확인하는 동안은 null. */
    val destination: StateFlow<StartDestination?> = _destination.asStateFlow()

    init {
        viewModelScope.launch {
            val loggedIn = authRepository.restoreSession()
            _destination.value = if (loggedIn) StartDestination.TaskList else StartDestination.Login
        }
    }
}
