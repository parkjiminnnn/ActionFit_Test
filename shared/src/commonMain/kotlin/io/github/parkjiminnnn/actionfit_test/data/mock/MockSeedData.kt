package io.github.parkjiminnnn.actionfit_test.data.mock

import io.github.parkjiminnnn.actionfit_test.domain.model.UserRole

/** 앱을 켤 때 Mock 서버에 채워 넣는 초기 데이터. 과제 부록 B의 더미 데이터를 따른다. */
object MockSeedData {
    val users =
        listOf(
            MockUser(id = "u_0", email = "admin@actionfit.test", password = "admin1234", name = "관리자", role = UserRole.ADMIN),
            MockUser(id = "u_1", email = "user1@actionfit.test", password = "password1", name = "김철수", role = UserRole.USER),
            MockUser(id = "u_2", email = "user2@actionfit.test", password = "password2", name = "이영희", role = UserRole.USER),
        )
}
