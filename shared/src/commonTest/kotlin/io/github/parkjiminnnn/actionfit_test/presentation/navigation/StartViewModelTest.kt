package io.github.parkjiminnnn.actionfit_test.presentation.navigation

import io.github.parkjiminnnn.actionfit_test.data.session.InMemorySessionStorage
import io.github.parkjiminnnn.actionfit_test.di.AppContainer
import io.github.parkjiminnnn.actionfit_test.domain.model.AuthSession
import io.github.parkjiminnnn.actionfit_test.domain.model.User
import io.github.parkjiminnnn.actionfit_test.domain.model.UserRole
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class StartViewModelTest {
    private val sessionStorage = InMemorySessionStorage()
    private val container = AppContainer.mock(sessionStorage)

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun 유효한_세션이_저장돼_있으면_목록_화면에서_시작한다() =
        runTest {
            sessionStorage.save(session(expiresAt = Clock.System.now() + 1.hours))

            assertEquals(StartDestination.TaskList, startDestination())
        }

    @Test
    fun 저장된_세션이_없으면_로그인_화면에서_시작한다() =
        runTest {
            assertEquals(StartDestination.Login, startDestination())
        }

    @Test
    fun 저장된_세션이_만료됐으면_로그인_화면에서_시작한다() =
        runTest {
            sessionStorage.save(session(expiresAt = Clock.System.now() - 1.hours))

            assertEquals(StartDestination.Login, startDestination())
        }

    private suspend fun startDestination(): StartDestination =
        StartViewModel(container.authRepository).destination.filterNotNull().first()

    private fun session(expiresAt: Instant) =
        AuthSession(
            accessToken = "token",
            expiresAt = expiresAt,
            user = User(id = "u_1", email = "user1@actionfit.test", name = "김철수", role = UserRole.USER),
        )
}
