package io.github.parkjiminnnn.actionfit_test.data.mock.local

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import io.github.parkjiminnnn.actionfit_test.data.mock.MockToken
import io.github.parkjiminnnn.actionfit_test.domain.model.Task
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskPriority
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskStatus
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

/** Room은 기기(에뮬레이터)에서 동작하므로 기기 테스트로 확인한다. 테스트마다 메모리 DB를 새로 만든다. */
class RoomMockStoreDeviceTest {
    private val database =
        Room
            .inMemoryDatabaseBuilder<MockDatabase>(InstrumentationRegistry.getInstrumentation().targetContext)
            .build()

    /** 같은 DB로 저장소를 새로 만들면 앱을 다시 켠 것과 같다. */
    private fun store() = RoomMockStore(database.mockDao())

    @AfterTest
    fun tearDown() = database.close()

    @Test
    fun 처음_쓸_때_초기_데이터를_넣는다() =
        runTest {
            val store = store()

            assertNotNull(store.findUserByEmail("user1@actionfit.test"))
            assertEquals(31, store.tasksOf("u_1").size)
            assertEquals(6, store.tasksOf("u_2").size)
        }

    @Test
    fun 할_일을_모두_지워도_다시_켜면_초기_데이터를_다시_넣지_않는다() =
        runTest {
            val store = store()
            store.tasksOf("u_1").forEach { store.deleteTask(it.id) }

            val restarted = store()

            assertTrue(restarted.tasksOf("u_1").isEmpty())
            assertNotNull(restarted.findUserByEmail("user1@actionfit.test"))
        }

    @Test
    fun 만든_할_일과_토큰은_다시_켜도_그대로_남는다() =
        runTest {
            val store = store()
            val created = store.createTask(draft())
            val token = MockToken(value = "token-1", userId = "u_1", expiresAt = Instant.parse("2026-12-09T10:00:00.123456789Z"))
            store.saveToken(token)

            val restarted = store()

            assertEquals(created, restarted.findTask(created.id, userId = "u_1"))
            assertEquals(token, restarted.findToken("token-1"))
        }

    @Test
    fun 지운_할_일의_id는_다시_쓰지_않는다() =
        runTest {
            val store = store()
            val first = store.createTask(draft())
            store.deleteTask(first.id)

            val second = store.createTask(draft())

            assertTrue(second.id != first.id, "${first.id}를 지운 뒤 같은 id가 다시 나옴")
        }

    @Test
    fun 다른_사람의_할_일은_찾지_못한다() =
        runTest {
            val store = store()
            val created = store.createTask(draft())

            assertNull(store.findTask(created.id, userId = "u_2"))
        }

    private fun draft() =
        Task(
            id = "",
            userId = "u_1",
            title = "새 할 일",
            description = "",
            status = TaskStatus.TODO,
            priority = TaskPriority.MEDIUM,
            dueDate = null,
            createdAt = Instant.parse("2026-12-09T09:00:00.123456789Z"),
            updatedAt = Instant.parse("2026-12-09T09:00:00.123456789Z"),
        )
}
