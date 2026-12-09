package io.github.parkjiminnnn.actionfit_test.data.repository

import io.github.parkjiminnnn.actionfit_test.data.remote.ApiClient
import io.github.parkjiminnnn.actionfit_test.data.remote.dto.request.LoginRequest
import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.LoginResponse
import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.UserResponse
import io.github.parkjiminnnn.actionfit_test.data.remote.jsonBody
import io.github.parkjiminnnn.actionfit_test.data.remote.mapper.toDomain
import io.github.parkjiminnnn.actionfit_test.data.session.SessionStorage
import io.github.parkjiminnnn.actionfit_test.domain.model.AuthSession
import io.github.parkjiminnnn.actionfit_test.domain.model.User
import io.github.parkjiminnnn.actionfit_test.domain.repository.AuthRepository
import io.ktor.client.request.url
import io.ktor.http.HttpMethod
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlin.time.Clock

/**
 * @param clock 토큰 만료 시각(받은 시각 + `expiresIn`)을 계산할 현재 시각.
 */
class AuthRepositoryImpl(
    private val api: ApiClient,
    private val sessionStorage: SessionStorage,
    private val clock: Clock = Clock.System,
) : AuthRepository {
    override suspend fun login(
        email: String,
        password: String,
    ): AuthSession {
        val session =
            api.request({ response: LoginResponse -> response.toDomain(clock.now()) }) {
                method = HttpMethod.Post
                url("auth/login")
                jsonBody(LoginRequest(email = email, password = password))
            }
        sessionStorage.save(session)
        return session
    }

    /** 만료 확인은 저장해 둔 만료 시각으로만 한다. 서버가 그 전에 토큰을 거부하면 요청 중 401로 다시 로그아웃된다. */
    override suspend fun restoreSession(): Boolean {
        val session = sessionStorage.restore() ?: return false
        if (session.isExpired(clock.now())) {
            sessionStorage.clear()
            return false
        }
        return true
    }

    /** 명세에 로그아웃 API가 없으므로, 앱이 보관한 토큰만 지운다. */
    override suspend fun logout() {
        sessionStorage.clear()
    }

    override suspend fun currentUser(): User = api.request(UserResponse::toDomain) { url("auth/me") }

    override val isLoggedIn: Flow<Boolean> = sessionStorage.session.map { it != null }.distinctUntilChanged()
}
