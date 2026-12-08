package io.github.parkjiminnnn.actionfit_test.presentation.login

import actionfit_test.shared.generated.resources.Res
import actionfit_test.shared.generated.resources.error_invalid_credentials
import io.github.parkjiminnnn.actionfit_test.di.AppContainer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** 앱 내장 Mock 서버와 연결된 컨테이너로 로그인 동작을 확인한다. */
@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {
    private val container = AppContainer.mock()
    private val viewModel = LoginViewModel(container.authRepository)

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun 로그인에_성공하면_로그인_상태가_된다() =
        runTest {
            viewModel.onEmailChange(" user1@actionfit.test ")
            viewModel.onPasswordChange("password1")

            viewModel.login()

            assertTrue(container.authRepository.isLoggedIn.first { it })
            assertNull(viewModel.state.value.error)
        }

    @Test
    fun 로그인에_실패하면_실패_문구를_보여주고_다시_누를_수_있다() =
        runTest {
            viewModel.onEmailChange("user1@actionfit.test")
            viewModel.onPasswordChange("wrong")

            viewModel.login()
            val state = viewModel.state.first { !it.isLoading }

            assertEquals(Res.string.error_invalid_credentials, state.error)
            assertTrue(state.canSubmit)
            assertFalse(container.authRepository.isLoggedIn.first())
        }

    @Test
    fun 입력을_고치면_실패_문구를_지운다() =
        runTest {
            viewModel.onEmailChange("user1@actionfit.test")
            viewModel.onPasswordChange("wrong")
            viewModel.login()
            viewModel.state.first { it.error != null }

            viewModel.onPasswordChange("password1")

            assertNull(viewModel.state.value.error)
        }
}
