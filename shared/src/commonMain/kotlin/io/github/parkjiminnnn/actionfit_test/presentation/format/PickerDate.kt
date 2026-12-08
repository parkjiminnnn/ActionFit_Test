package io.github.parkjiminnnn.actionfit_test.presentation.format

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

/*
 * Material3 DatePicker는 날짜를 "UTC 기준 그날 0시"의 밀리초로 주고받는다.
 * 기기 시간대로 바꾸면 한국(UTC+9)에서는 날짜가 하루 어긋날 수 있으므로, 변환은 항상 UTC로 한다.
 */

/** DatePicker에 넘길 값. 예: 2026-12-09 → 2026-12-09T00:00Z의 밀리초 */
fun LocalDate.toPickerMillis(): Long = atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()

/** DatePicker가 돌려준 값을 날짜로. */
fun Long.toPickerDate(): LocalDate = Instant.fromEpochMilliseconds(this).toLocalDateTime(TimeZone.UTC).date
