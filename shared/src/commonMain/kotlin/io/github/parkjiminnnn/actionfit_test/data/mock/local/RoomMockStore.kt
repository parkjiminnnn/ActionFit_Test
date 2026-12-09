package io.github.parkjiminnnn.actionfit_test.data.mock.local

import io.github.parkjiminnnn.actionfit_test.data.mock.MockSeedData
import io.github.parkjiminnnn.actionfit_test.data.mock.MockStore
import io.github.parkjiminnnn.actionfit_test.data.mock.MockTaskId
import io.github.parkjiminnnn.actionfit_test.data.mock.MockToken
import io.github.parkjiminnnn.actionfit_test.data.mock.MockUser
import io.github.parkjiminnnn.actionfit_test.domain.model.Task
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.concurrent.Volatile

/**
 * Mock 서버 데이터를 Room DB([MockDatabase])에 저장하는 저장소. 앱을 다시 켜도 데이터가 남는다.
 *
 * 처음 쓸 때 사용자 테이블이 비어 있으면(DB를 처음 만든 경우) 초기 데이터([MockSeedData])를 넣는다.
 * 할 일 테이블로 판단하지 않는 것은, 사용자가 할 일을 모두 지운 뒤 앱을 다시 켜도 초기 데이터가 다시 들어가지 않게 하기 위함이다.
 */
class RoomMockStore(
    private val dao: MockDao,
) : MockStore {
    private val seedLock = Mutex()

    @Volatile
    private var seeded = false

    override suspend fun findUserByEmail(email: String): MockUser? = seededDao().findUserByEmail(email)?.toModel()

    override suspend fun findUser(id: String): MockUser? = seededDao().findUser(id)?.toModel()

    override suspend fun saveToken(token: MockToken) = seededDao().saveToken(token.toEntity())

    override suspend fun findToken(value: String): MockToken? = seededDao().findToken(value)?.toModel()

    override suspend fun deleteToken(value: String) = seededDao().deleteToken(value)

    override suspend fun tasksOf(userId: String): List<Task> = seededDao().tasksOf(userId).map { it.toModel() }

    override suspend fun findTask(
        id: String,
        userId: String,
    ): Task? {
        val number = MockTaskId.numberOf(id) ?: return null
        return seededDao().findTask(number, userId)?.toModel()
    }

    override suspend fun createTask(draft: Task): Task {
        val number = seededDao().insertTask(draft.toEntity(number = 0))
        return draft.copy(id = MockTaskId.of(number))
    }

    override suspend fun updateTask(task: Task) {
        val number = MockTaskId.numberOf(task.id) ?: return
        seededDao().updateTask(task.toEntity(number))
    }

    override suspend fun deleteTask(id: String) {
        val number = MockTaskId.numberOf(id) ?: return
        seededDao().deleteTask(number)
    }

    /** 초기 데이터를 넣었는지 확인한 뒤 DAO를 돌려준다. 확인은 처음 한 번만 한다. */
    private suspend fun seededDao(): MockDao {
        if (!seeded) {
            seedLock.withLock {
                if (!seeded) {
                    if (dao.userCount() == 0) seed()
                    seeded = true
                }
            }
        }
        return dao
    }

    private suspend fun seed() {
        dao.seed(
            users = MockSeedData.users.map { it.toEntity() },
            tasks = MockSeedData.tasks.map { it.toEntity(number = MockTaskId.numberOf(it.id) ?: 0) },
        )
    }
}
