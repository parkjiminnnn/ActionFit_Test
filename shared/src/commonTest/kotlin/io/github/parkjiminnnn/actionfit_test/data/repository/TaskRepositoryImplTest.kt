package io.github.parkjiminnnn.actionfit_test.data.repository

import io.github.parkjiminnnn.actionfit_test.data.mock.MockServer
import io.github.parkjiminnnn.actionfit_test.data.remote.ApiClient
import io.github.parkjiminnnn.actionfit_test.data.session.InMemorySessionStorage
import io.github.parkjiminnnn.actionfit_test.domain.error.DomainError
import io.github.parkjiminnnn.actionfit_test.domain.model.SortOrder
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskForm
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskPriority
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskQuery
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskSort
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskStatus
import io.github.parkjiminnnn.actionfit_test.domain.validation.FieldError
import io.github.parkjiminnnn.actionfit_test.domain.validation.TaskField
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskChange
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Instant

/** 실제 Mock 서버에 user1(u_1)로 로그인한 상태에서 Repository를 호출한다. */
class TaskRepositoryImplTest {
    private val now = Instant.parse("2026-12-08T00:00:00Z")
    private val clock =
        object : Clock {
            override fun now(): Instant = now
        }
    private val sessionStorage = InMemorySessionStorage()
    private val api = ApiClient(MockServer.BASE_URL, sessionStorage, MockServer(clock).engine)
    private val auth = AuthRepositoryImpl(api, sessionStorage, clock)
    private val repository = TaskRepositoryImpl(api)

    private val form =
        TaskForm(
            title = "새 할 일",
            description = "설명",
            status = TaskStatus.TODO,
            priority = TaskPriority.HIGH,
            dueDate = LocalDate(2026, 12, 20),
        )

    @Test
    fun 조회_조건을_쿼리로_보내고_도메인_페이지로_받는다() =
        runTest {
            auth.login("user1@actionfit.test", "password1")

            val page =
                repository.getTasks(
                    TaskQuery(status = TaskStatus.DONE, sort = TaskSort.PRIORITY, order = SortOrder.DESC, limit = 50),
                )

            assertTrue(page.items.isNotEmpty())
            assertTrue(page.items.all { it.status == TaskStatus.DONE })
            assertEquals(page.items.sortedByDescending { it.priority.weight }.map { it.priority }, page.items.map { it.priority })
            assertEquals(false, page.hasNext)
        }

    @Test
    fun 다음_페이지를_이어서_받는다() =
        runTest {
            auth.login("user1@actionfit.test", "password1")
            val query = TaskQuery()

            val first = repository.getTasks(query)
            val second = repository.getTasks(query.nextPage())

            assertEquals(31, first.items.size + second.items.size)
            assertEquals(emptySet(), first.items.map { it.id }.toSet() intersect second.items.map { it.id }.toSet())
        }

    @Test
    fun 상세를_도메인으로_받는다() =
        runTest {
            auth.login("user1@actionfit.test", "password1")

            val task = repository.getTask("t_1")

            assertEquals(TaskStatus.DOING, task.status)
            assertEquals(LocalDate(2026, 12, 10), task.dueDate)
        }

    @Test
    fun 생성한_할_일을_돌려준다() =
        runTest {
            auth.login("user1@actionfit.test", "password1")

            val task = repository.createTask(form)

            assertEquals("새 할 일", task.title)
            assertEquals(LocalDate(2026, 12, 20), task.dueDate)
            assertEquals(now, task.createdAt)
        }

    @Test
    fun 수정으로_마감일을_지울_수_있다() =
        runTest {
            auth.login("user1@actionfit.test", "password1")

            val task = repository.updateTask("t_1", TaskForm.from(repository.getTask("t_1")).copy(dueDate = null))

            assertNull(task.dueDate)
            assertEquals("기획서 검토", task.title)
        }

    @Test
    fun 상태만_바꾼다() =
        runTest {
            auth.login("user1@actionfit.test", "password1")

            val task = repository.changeStatus("t_1", TaskStatus.DONE)

            assertEquals(TaskStatus.DONE, task.status)
            assertEquals(LocalDate(2026, 12, 10), task.dueDate)
        }

    @Test
    fun 삭제하면_다시_조회할_수_없다() =
        runTest {
            auth.login("user1@actionfit.test", "password1")

            repository.deleteTask("t_1")

            assertFailsWith<DomainError.NotFound> { repository.getTask("t_1") }
        }

    @Test
    fun 서버_검증_실패는_필드별_Validation() =
        runTest {
            auth.login("user1@actionfit.test", "password1")

            val error = assertFailsWith<DomainError.Validation> { repository.createTask(form.copy(title = " ")) }

            assertEquals(mapOf(TaskField.TITLE to FieldError.Required), error.fields)
        }

    @Test
    fun 앱이_모르는_값을_받으면_Server() =
        runTest {
            val body =
                """
                { "success": true, "data": {
                  "id": "t_1", "userId": "u_1", "title": "제목", "description": "",
                  "status": "archived", "priority": "high", "dueDate": null,
                  "createdAt": "2026-12-01T09:00:00Z", "updatedAt": "2026-12-01T09:00:00Z"
                } }
                """.trimIndent()
            val engine = MockEngine { respond(body, headers = headersOf(HttpHeaders.ContentType, "application/json")) }
            val repository = TaskRepositoryImpl(ApiClient("https://api.test/", sessionStorage, engine))

            assertFailsWith<DomainError.Server> { repository.getTask("t_1") }
        }

    @Test
    fun 바꾸는_요청이_성공하면_바뀐_내용을_알리고_실패하면_알리지_않는다() =
        runTest {
            auth.login("user1@actionfit.test", "password1")
            val changes = mutableListOf<TaskChange>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { repository.changes.collect { changes += it } }

            val created = repository.createTask(form)
            val updated = repository.changeStatus(created.id, TaskStatus.DONE)
            repository.deleteTask(created.id)
            assertFailsWith<DomainError.NotFound> { repository.deleteTask(created.id) }

            assertEquals(
                listOf(TaskChange.Created(created), TaskChange.Updated(updated), TaskChange.Deleted(created.id)),
                changes,
            )
        }
}
