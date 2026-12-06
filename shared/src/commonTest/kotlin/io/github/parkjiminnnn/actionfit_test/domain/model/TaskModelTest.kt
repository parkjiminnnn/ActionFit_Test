package io.github.parkjiminnnn.actionfit_test.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class TaskModelTest {
    @Test
    fun 상태는_TODO_DOING_DONE_순서로_순환한다() {
        assertEquals(TaskStatus.DOING, TaskStatus.TODO.next())
        assertEquals(TaskStatus.DONE, TaskStatus.DOING.next())
        assertEquals(TaskStatus.TODO, TaskStatus.DONE.next())
    }

    @Test
    fun 우선순위_가중치는_LOW_MEDIUM_HIGH_순으로_커진다() {
        val sorted = TaskPriority.entries.sortedBy { it.weight }

        assertEquals(listOf(TaskPriority.LOW, TaskPriority.MEDIUM, TaskPriority.HIGH), sorted)
    }

    @Test
    fun 정리된_입력은_앞뒤_공백이_없다() {
        val draft = TaskDraft(title = "  디자인 QA ", description = "\n메인 화면\n")

        val normalized = draft.normalized()

        assertEquals("디자인 QA", normalized.title)
        assertEquals("메인 화면", normalized.description)
    }

    @Test
    fun 조회_조건_기본값은_생성일_내림차순_20개() {
        val query = TaskQuery()

        assertEquals(TaskSort.CREATED_AT, query.sort)
        assertEquals(SortOrder.DESC, query.order)
        assertEquals(1, query.page)
        assertEquals(20, query.limit)
    }

    @Test
    fun 다음_페이지는_조건을_유지하고_페이지만_올린다() {
        val query = TaskQuery(status = TaskStatus.DONE, sort = TaskSort.PRIORITY, page = 2)

        assertEquals(query.copy(page = 3), query.nextPage())
    }

    @Test
    fun 잘못된_페이지나_limit은_거부한다() {
        assertFailsWith<IllegalArgumentException> { TaskQuery(page = 0) }
        assertFailsWith<IllegalArgumentException> { TaskQuery(limit = 0) }
        assertFailsWith<IllegalArgumentException> { TaskQuery(limit = 51) }
    }

    @Test
    fun 세션은_만료_시각부터_만료로_본다() {
        val expiresAt = Instant.parse("2026-12-06T10:00:00Z")
        val session =
            AuthSession(
                "token",
                expiresAt,
                User("u_1", "user1@actionfit.test", "김철수", UserRole.USER),
            )

        assertFalse(session.isExpired(expiresAt - 1.seconds))
        assertTrue(session.isExpired(expiresAt))
    }
}
