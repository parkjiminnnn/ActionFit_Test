package io.github.parkjiminnnn.actionfit_test.domain.repository

import io.github.parkjiminnnn.actionfit_test.domain.model.AuthSession
import io.github.parkjiminnnn.actionfit_test.domain.model.User
import kotlinx.coroutines.flow.Flow

/** 실패 시 [io.github.parkjiminnnn.actionfit_test.domain.error.DomainError]를 던진다. */
interface AuthRepository {
    /** 로그인하고 토큰을 보관한다. 이후 요청에는 이 토큰이 첨부된다. */
    suspend fun login(
        email: String,
        password: String,
    ): AuthSession

    /** 보관한 토큰을 지운다. */
    suspend fun logout()

    /** 현재 토큰의 유저 정보. 토큰이 없거나 만료되면 Unauthorized. */
    suspend fun currentUser(): User

    /**
     * 로그인 여부. 로그인·로그아웃할 때, 그리고 요청 중 토큰 만료(Unauthorized)로 토큰을 지울 때 바뀐다.
     * 화면 이동이 이 값을 보고 로그인 화면으로 보낸다.
     */
    val isLoggedIn: Flow<Boolean>
}
