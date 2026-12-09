package io.github.parkjiminnnn.actionfit_test.data.mock

import io.github.parkjiminnnn.actionfit_test.domain.model.Task

/**
 * Mock 서버가 데이터(사용자, 할 일, 발급한 토큰)를 보관하는 곳. 실서버의 DB 역할이다.
 *
 * 필터·정렬·검증 같은 응답 규칙은 Mock API가 정하고, 여기서는 데이터를 읽고 쓰기만 한다.
 */
interface MockStore {
    suspend fun findUserByEmail(email: String): MockUser?

    suspend fun findUser(id: String): MockUser?

    suspend fun saveToken(token: MockToken)

    suspend fun findToken(value: String): MockToken?

    suspend fun deleteToken(value: String)

    /** [userId]의 할 일 전체. 순서는 정하지 않는다. */
    suspend fun tasksOf(userId: String): List<Task>

    /** [userId] 소유의 할 일. 없거나 다른 사람의 할 일이면 null. */
    suspend fun findTask(
        id: String,
        userId: String,
    ): Task?

    /** [draft]의 id는 쓰지 않고 새 id를 붙여 저장한 뒤 돌려준다. 지운 할 일의 id는 다시 쓰지 않는다. */
    suspend fun createTask(draft: Task): Task

    suspend fun updateTask(task: Task)

    suspend fun deleteTask(id: String)
}
