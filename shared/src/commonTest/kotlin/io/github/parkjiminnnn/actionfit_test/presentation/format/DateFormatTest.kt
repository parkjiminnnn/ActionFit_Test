package io.github.parkjiminnnn.actionfit_test.presentation.format

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class DateFormatTest {
    @Test
    fun 날짜는_월일을_두_자리로_표시한다() {
        assertEquals("2026.01.01", LocalDate(2026, 1, 1).toDisplayText())
        assertEquals("2026.12.01", LocalDate(2026, 12, 1).toDisplayText())
    }

    @Test
    fun 시각은_주어진_시간대로_바꿔_표시한다() {
        val instant = Instant.parse("2026-12-01T09:05:00Z")

        assertEquals("2026.12.01 09:05", instant.toDisplayText(TimeZone.UTC))
        assertEquals("2026.12.01 18:05", instant.toDisplayText(TimeZone.of("Asia/Seoul")))
    }

    @Test
    fun 시간대를_바꾸면_날짜가_넘어갈_수_있다() {
        val instant = Instant.parse("2026-12-01T23:30:00Z")

        assertEquals("2026.12.01 23:30", instant.toDisplayText(TimeZone.UTC))
        assertEquals("2026.12.02 08:30", instant.toDisplayText(TimeZone.of("Asia/Seoul")))
    }
}
