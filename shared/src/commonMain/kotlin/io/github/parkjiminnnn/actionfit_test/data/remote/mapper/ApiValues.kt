package io.github.parkjiminnnn.actionfit_test.data.remote.mapper

import io.github.parkjiminnnn.actionfit_test.domain.model.SortOrder
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskPriority
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskSort
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskStatus
import io.github.parkjiminnnn.actionfit_test.domain.model.UserRole
import io.github.parkjiminnnn.actionfit_test.domain.validation.TaskField

/*
 * 도메인 enum ↔ API 문자열.
 * 앱(요청 보낼 때, 응답 읽을 때)과 앱 내장 Mock 서버(요청 읽을 때, 응답 보낼 때)가 같은 대응표를 쓴다.
 * 모르는 값은 IllegalArgumentException을 던진다.
 */

val TaskStatus.apiValue: String
    get() =
        when (this) {
            TaskStatus.TODO -> "todo"
            TaskStatus.DOING -> "doing"
            TaskStatus.DONE -> "done"
        }

val TaskPriority.apiValue: String
    get() =
        when (this) {
            TaskPriority.LOW -> "low"
            TaskPriority.MEDIUM -> "medium"
            TaskPriority.HIGH -> "high"
        }

val TaskSort.apiValue: String
    get() =
        when (this) {
            TaskSort.DUE_DATE -> "dueDate"
            TaskSort.PRIORITY -> "priority"
            TaskSort.CREATED_AT -> "createdAt"
        }

val SortOrder.apiValue: String
    get() =
        when (this) {
            SortOrder.ASC -> "asc"
            SortOrder.DESC -> "desc"
        }

val UserRole.apiValue: String
    get() =
        when (this) {
            UserRole.USER -> "user"
            UserRole.ADMIN -> "admin"
        }

val TaskField.apiValue: String
    get() =
        when (this) {
            TaskField.TITLE -> "title"
            TaskField.DESCRIPTION -> "description"
        }

fun String.toTaskStatus(): TaskStatus = TaskStatus.entries.fromApi(this) { it.apiValue }

fun String.toTaskPriority(): TaskPriority = TaskPriority.entries.fromApi(this) { it.apiValue }

fun String.toTaskSort(): TaskSort = TaskSort.entries.fromApi(this) { it.apiValue }

fun String.toSortOrder(): SortOrder = SortOrder.entries.fromApi(this) { it.apiValue }

fun String.toUserRole(): UserRole = UserRole.entries.fromApi(this) { it.apiValue }

/** 모르는 필드 이름이면 null. 서버가 앱이 모르는 필드 에러를 줘도 나머지는 표시할 수 있게 한다. */
fun String.toTaskFieldOrNull(): TaskField? = TaskField.entries.firstOrNull { it.apiValue == this }

private inline fun <T> List<T>.fromApi(
    value: String,
    apiValue: (T) -> String,
): T = firstOrNull { apiValue(it) == value } ?: throw IllegalArgumentException("알 수 없는 API 값: $value")
