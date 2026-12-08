package io.github.parkjiminnnn.actionfit_test.presentation.format

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class PickerDateTest {
    @Test
    fun 날짜는_UTC_0시의_밀리초로_바꾼다() {
        val millis = LocalDate(2026, 12, 9).toPickerMillis()

        assertEquals(Instant.parse("2026-12-09T00:00:00Z").toEpochMilliseconds(), millis)
    }

    @Test
    fun 밀리초는_UTC_기준_날짜로_바꾼다() {
        val millis = Instant.parse("2026-12-09T00:00:00Z").toEpochMilliseconds()

        assertEquals(LocalDate(2026, 12, 9), millis.toPickerDate())
    }

    @Test
    fun 날짜를_밀리초로_바꿨다가_되돌리면_같은_날짜다() {
        val dates = listOf(LocalDate(2026, 1, 1), LocalDate(2026, 12, 31), LocalDate(2028, 2, 29))

        dates.forEach { assertEquals(it, it.toPickerMillis().toPickerDate()) }
    }
}
