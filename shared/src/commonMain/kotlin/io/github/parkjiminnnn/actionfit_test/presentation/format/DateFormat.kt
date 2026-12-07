package io.github.parkjiminnnn.actionfit_test.presentation.format

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.char
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

private val DateFormat =
    LocalDate.Format {
        year()
        char('.')
        monthNumber()
        char('.')
        day()
    }

private val DateTimeFormat =
    LocalDateTime.Format {
        date(DateFormat)
        char(' ')
        hour()
        char(':')
        minute()
    }

/** 예: 2026.12.10 */
fun LocalDate.toDisplayText(): String = format(DateFormat)

/** 기기 시간대 기준. 예: 2026.12.01 18:00 */
fun Instant.toDisplayText(timeZone: TimeZone = TimeZone.currentSystemDefault()): String =
    toLocalDateTime(timeZone).format(DateTimeFormat)
