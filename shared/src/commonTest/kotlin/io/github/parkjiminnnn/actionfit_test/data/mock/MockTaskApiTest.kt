package io.github.parkjiminnnn.actionfit_test.data.mock

import io.github.parkjiminnnn.actionfit_test.data.remote.ApiClient
import io.github.parkjiminnnn.actionfit_test.data.remote.dto.request.LoginRequest
import io.github.parkjiminnnn.actionfit_test.data.remote.dto.request.StatusRequest
import io.github.parkjiminnnn.actionfit_test.data.remote.dto.request.TaskRequest
import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.LoginResponse
import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.PageResponse
import io.github.parkjiminnnn.actionfit_test.data.remote.dto.response.TaskResponse
import io.github.parkjiminnnn.actionfit_test.data.remote.mapper.toDomain
import io.github.parkjiminnnn.actionfit_test.data.session.InMemorySessionStorage
import io.github.parkjiminnnn.actionfit_test.domain.error.DomainError
import io.github.parkjiminnnn.actionfit_test.domain.validation.FieldError
import io.github.parkjiminnnn.actionfit_test.domain.validation.TaskField
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.parameter
import io.ktor.client.request.setBody
import io.ktor.client.request.url
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Instant

/** 실제 [ApiClient]로 Mock 서버에 요청해, 앱이 받는 결과를 확인한다. user1(u_1)로 로그인한 상태에서 시작한다. */
class MockTaskApiTest {
    private val now = Instant.parse("2026-12-08T00:00:00Z")
    private val clock =
        object : Clock {
            override fun now(): Instant = now
        }
    private val sessionStorage = InMemorySessionStorage()
    private val api = ApiClient(MockServer.BASE_URL, sessionStorage, MockServer(clock).engine)

    private suspend fun loginAsUser1() {
        val response: LoginResponse =
            api.request {
                method = HttpMethod.Post
                url("auth/login")
                json(LoginRequest("user1@actionfit.test", "password1"))
            }
        sessionStorage.save(response.toDomain(clock.now()))
    }

    private suspend fun list(vararg params: Pair<String, Any>): PageResponse<TaskResponse> =
        api.request {
            url("tasks")
            params.forEach { (key, value) -> parameter(key, value) }
        }

    private suspend fun get(id: String): TaskResponse = api.request { url("tasks/$id") }

    private suspend fun create(request: TaskRequest): TaskResponse =
        api.request {
            method = HttpMethod.Post
            url("tasks")
            json(request)
        }

    private suspend fun patch(
        id: String,
        body: Any,
    ): TaskResponse =
        api.request {
            method = HttpMethod.Patch
            url("tasks/$id")
            json(body)
        }

    private suspend fun delete(id: String) {
        api.requestNoContent {
            method = HttpMethod.Delete
            url("tasks/$id")
        }
    }

    private fun HttpRequestBuilder.json(body: Any) {
        contentType(ContentType.Application.Json)
        setBody(body)
    }

    private val newTask = TaskRequest(title = "새 할 일", description = "설명", status = "todo", priority = "high", dueDate = "2026-12-20")

    // ── 목록 ──

    @Test
    fun 목록은_20개씩_나눠_주고_다음_페이지_여부를_알려준다() =
        runTest {
            loginAsUser1()

            val first = list()
            val second = list("page" to 2)

            assertEquals(20, first.items.size)
            assertEquals(31, first.total)
            assertTrue(first.hasNext)
            assertEquals(11, second.items.size)
            assertEquals(false, second.hasNext)
        }

    @Test
    fun 목록에는_내_할_일만_있다() =
        runTest {
            loginAsUser1()

            val items = list("limit" to 50).items

            assertTrue(items.all { it.userId == "u_1" })
        }

    @Test
    fun 상태로_거를_수_있다() =
        runTest {
            loginAsUser1()

            val items = list("status" to "done", "limit" to 50).items

            assertTrue(items.isNotEmpty())
            assertTrue(items.all { it.status == "done" })
        }

    @Test
    fun 기본_정렬은_최신_생성순() =
        runTest {
            loginAsUser1()

            val createdAts = list("limit" to 50).items.map { Instant.parse(it.createdAt) }

            assertEquals(createdAts.sortedDescending(), createdAts)
        }

    @Test
    fun 우선순위_높은순으로_정렬한다() =
        runTest {
            loginAsUser1()

            val priorities = list("sort" to "priority", "order" to "desc", "limit" to 50).items.map { it.priority }

            assertEquals(priorities.sortedByDescending { listOf("low", "medium", "high").indexOf(it) }, priorities)
        }

    @Test
    fun 마감일순_정렬에서_마감일_없는_할_일은_맨_뒤() =
        runTest {
            loginAsUser1()

            for (order in listOf("asc", "desc")) {
                val dueDates = list("sort" to "dueDate", "order" to order, "limit" to 50).items.map { it.dueDate }
                val withDate = dueDates.filterNotNull()

                assertEquals(withDate + List(dueDates.size - withDate.size) { null }, dueDates)
                assertEquals(if (order == "asc") withDate.sorted() else withDate.sortedDescending(), withDate)
            }
        }

    @Test
    fun limit이_최대값을_넘으면_50으로_맞춘다() =
        runTest {
            loginAsUser1()

            assertEquals(50, list("limit" to 100).limit)
        }

    @Test
    fun 조회_조건_값이_틀리면_Validation() =
        runTest {
            loginAsUser1()

            assertFailsWith<DomainError.Validation> { list("status" to "archived") }
            assertFailsWith<DomainError.Validation> { list("page" to 0) }
        }

    @Test
    fun 로그인하지_않으면_Unauthorized() =
        runTest {
            assertFailsWith<DomainError.Unauthorized> { list() }
        }

    // ── 상세 ──

    @Test
    fun 상세를_조회한다() =
        runTest {
            loginAsUser1()

            val task = get("t_1")

            assertEquals("기획서 검토", task.title)
            assertEquals("2026-12-10", task.dueDate)
        }

    @Test
    fun 다른_사람의_할_일이나_없는_할_일은_NotFound() =
        runTest {
            loginAsUser1()

            assertFailsWith<DomainError.NotFound> { get("t_4") }
            assertFailsWith<DomainError.NotFound> { get("t_999") }
        }

    // ── 생성 ──

    @Test
    fun 생성하면_새_id와_생성_시각을_붙여_돌려준다() =
        runTest {
            loginAsUser1()

            val created = create(newTask)

            assertEquals("t_38", created.id)
            assertEquals("u_1", created.userId)
            assertEquals(now.toString(), created.createdAt)
            assertEquals(32, list().total)
            assertEquals(created.id, list().items.first().id)
        }

    @Test
    fun 생성할_때_앞뒤_공백을_지워_저장한다() =
        runTest {
            loginAsUser1()

            val created = create(newTask.copy(title = "  새 할 일  "))

            assertEquals("새 할 일", created.title)
        }

    @Test
    fun 제목이_비어_있으면_필드별_Validation() =
        runTest {
            loginAsUser1()

            val error = assertFailsWith<DomainError.Validation> { create(newTask.copy(title = "   ")) }

            assertEquals(mapOf(TaskField.TITLE to FieldError.Required), error.fields)
        }

    @Test
    fun 설명이_500자를_넘으면_필드별_Validation() =
        runTest {
            loginAsUser1()

            val error = assertFailsWith<DomainError.Validation> { create(newTask.copy(description = "가".repeat(501))) }

            assertEquals(mapOf(TaskField.DESCRIPTION to FieldError.TooLong(500)), error.fields)
        }

    // ── 수정 ──

    @Test
    fun 전체_필드를_보내면_모두_바꾸고_마감일을_지울_수_있다() =
        runTest {
            loginAsUser1()

            val updated = patch("t_1", TaskRequest(title = "수정", description = "", status = "done", priority = "low", dueDate = null))

            assertEquals("수정", updated.title)
            assertEquals("done", updated.status)
            assertNull(updated.dueDate)
            assertEquals(now.toString(), updated.updatedAt)
            assertEquals("2026-12-01T09:00:00Z", updated.createdAt)
        }

    @Test
    fun 상태만_보내면_상태만_바꾼다() =
        runTest {
            loginAsUser1()

            val updated = patch("t_1", StatusRequest(status = "done"))

            assertEquals("done", updated.status)
            assertEquals("기획서 검토", updated.title)
            assertEquals("2026-12-10", updated.dueDate)
        }

    @Test
    fun 수정도_검증한다() =
        runTest {
            loginAsUser1()

            assertFailsWith<DomainError.Validation> { patch("t_1", newTask.copy(title = "")) }
        }

    @Test
    fun 다른_사람의_할_일은_수정할_수_없다() =
        runTest {
            loginAsUser1()

            assertFailsWith<DomainError.NotFound> { patch("t_4", StatusRequest(status = "done")) }
        }

    // ── 삭제 ──

    @Test
    fun 삭제하면_다시_조회할_수_없다() =
        runTest {
            loginAsUser1()

            delete("t_1")

            assertFailsWith<DomainError.NotFound> { get("t_1") }
            assertEquals(30, list().total)
        }

    @Test
    fun 다른_사람의_할_일이나_이미_삭제한_할_일은_NotFound() =
        runTest {
            loginAsUser1()
            delete("t_1")

            assertFailsWith<DomainError.NotFound> { delete("t_1") }
            assertFailsWith<DomainError.NotFound> { delete("t_4") }
        }
}
