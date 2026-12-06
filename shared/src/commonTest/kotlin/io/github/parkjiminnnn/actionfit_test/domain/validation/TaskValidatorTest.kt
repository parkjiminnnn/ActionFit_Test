package io.github.parkjiminnnn.actionfit_test.domain.validation

import io.github.parkjiminnnn.actionfit_test.domain.model.TaskDraft
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TaskValidatorTest {
    @Test
    fun 올바른_입력은_에러가_없다() {
        val errors = TaskValidator.validate(TaskDraft(title = "기획서 검토", description = "1차 리뷰"))

        assertTrue(errors.isEmpty())
    }

    @Test
    fun 제목이_비어_있으면_Required() {
        assertEquals(FieldError.Required, TaskValidator.validateTitle(""))
    }

    @Test
    fun 제목이_공백뿐이면_Required() {
        assertEquals(FieldError.Required, TaskValidator.validateTitle("   "))
    }

    @Test
    fun 제목은_50자까지_허용한다() {
        assertNull(TaskValidator.validateTitle("가".repeat(50)))
    }

    @Test
    fun 제목이_51자면_TooLong() {
        assertEquals(FieldError.TooLong(50), TaskValidator.validateTitle("가".repeat(51)))
    }

    @Test
    fun 제목_길이는_앞뒤_공백을_빼고_센다() {
        assertNull(TaskValidator.validateTitle("  " + "가".repeat(50) + "  "))
    }

    @Test
    fun 설명은_비어도_된다() {
        assertNull(TaskValidator.validateDescription(""))
    }

    @Test
    fun 설명은_500자까지_허용한다() {
        assertNull(TaskValidator.validateDescription("a".repeat(500)))
    }

    @Test
    fun 설명이_501자면_TooLong() {
        assertEquals(FieldError.TooLong(500), TaskValidator.validateDescription("a".repeat(501)))
    }

    @Test
    fun 여러_필드가_틀리면_모두_보고한다() {
        val errors = TaskValidator.validate(TaskDraft(title = "", description = "a".repeat(501)))

        assertEquals(
            mapOf(
                TaskField.TITLE to FieldError.Required,
                TaskField.DESCRIPTION to FieldError.TooLong(500),
            ),
            errors,
        )
    }
}
