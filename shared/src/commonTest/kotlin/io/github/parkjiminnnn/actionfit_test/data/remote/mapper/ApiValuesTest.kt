package io.github.parkjiminnnn.actionfit_test.data.remote.mapper

import io.github.parkjiminnnn.actionfit_test.domain.model.SortOrder
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskPriority
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskSort
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskStatus
import io.github.parkjiminnnn.actionfit_test.domain.model.UserRole
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** 보낸 값을 다시 읽으면 같은 값이 나와야 앱과 Mock 서버가 어긋나지 않는다. */
class ApiValuesTest {
    @Test
    fun 상태는_왕복_변환된다() {
        TaskStatus.entries.forEach { assertEquals(it, it.apiValue.toTaskStatus()) }
    }

    @Test
    fun 우선순위는_왕복_변환된다() {
        TaskPriority.entries.forEach { assertEquals(it, it.apiValue.toTaskPriority()) }
    }

    @Test
    fun 정렬_기준은_왕복_변환된다() {
        TaskSort.entries.forEach { assertEquals(it, it.apiValue.toTaskSort()) }
    }

    @Test
    fun 정렬_방향은_왕복_변환된다() {
        SortOrder.entries.forEach { assertEquals(it, it.apiValue.toSortOrder()) }
    }

    @Test
    fun 역할은_왕복_변환된다() {
        UserRole.entries.forEach { assertEquals(it, it.apiValue.toUserRole()) }
    }

    @Test
    fun 명세의_문자열과_일치한다() {
        assertEquals("dueDate", TaskSort.DUE_DATE.apiValue)
        assertEquals("createdAt", TaskSort.CREATED_AT.apiValue)
        assertEquals("todo", TaskStatus.TODO.apiValue)
    }

    @Test
    fun 대소문자가_다르면_예외() {
        assertFailsWith<IllegalArgumentException> { "TODO".toTaskStatus() }
    }
}
