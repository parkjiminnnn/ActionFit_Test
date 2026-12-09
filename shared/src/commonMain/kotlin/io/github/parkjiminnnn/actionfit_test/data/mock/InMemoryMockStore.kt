package io.github.parkjiminnnn.actionfit_test.data.mock

import io.github.parkjiminnnn.actionfit_test.domain.model.Task

/** 메모리에만 보관하는 Mock 서버 저장소. 초기 데이터([MockSeedData])로 시작하고, 앱 프로세스가 끝나면 사라진다. 테스트에서 쓴다. */
class InMemoryMockStore : MockStore {
    private val users = MockSeedData.users
    private val tokens = mutableMapOf<String, MockToken>()
    private val tasks = MockSeedData.tasks.toMutableList()
    private var nextTaskNumber = tasks.maxOf { MockTaskId.numberOf(it.id) ?: 0 } + 1

    override suspend fun findUserByEmail(email: String): MockUser? = users.firstOrNull { it.email == email }

    override suspend fun findUser(id: String): MockUser? = users.firstOrNull { it.id == id }

    override suspend fun saveToken(token: MockToken) {
        tokens[token.value] = token
    }

    override suspend fun findToken(value: String): MockToken? = tokens[value]

    override suspend fun deleteToken(value: String) {
        tokens.remove(value)
    }

    override suspend fun tasksOf(userId: String): List<Task> = tasks.filter { it.userId == userId }

    override suspend fun findTask(
        id: String,
        userId: String,
    ): Task? = tasks.firstOrNull { it.id == id && it.userId == userId }

    override suspend fun createTask(draft: Task): Task {
        val task = draft.copy(id = MockTaskId.of(nextTaskNumber++))
        tasks += task
        return task
    }

    override suspend fun updateTask(task: Task) {
        val index = tasks.indexOfFirst { it.id == task.id }
        if (index >= 0) tasks[index] = task
    }

    override suspend fun deleteTask(id: String) {
        tasks.removeAll { it.id == id }
    }
}
