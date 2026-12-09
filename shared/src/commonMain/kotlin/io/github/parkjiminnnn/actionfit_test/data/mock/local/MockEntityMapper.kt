package io.github.parkjiminnnn.actionfit_test.data.mock.local

import io.github.parkjiminnnn.actionfit_test.data.mock.MockTaskId
import io.github.parkjiminnnn.actionfit_test.data.mock.MockToken
import io.github.parkjiminnnn.actionfit_test.data.mock.MockUser
import io.github.parkjiminnnn.actionfit_test.domain.model.Task
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskPriority
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskStatus
import io.github.parkjiminnnn.actionfit_test.domain.model.UserRole
import kotlinx.datetime.LocalDate
import kotlin.time.Instant

internal fun MockUser.toEntity() = MockUserEntity(id = id, email = email, password = password, name = name, role = role.name)

internal fun MockUserEntity.toModel() = MockUser(id = id, email = email, password = password, name = name, role = UserRole.valueOf(role))

/** [number]가 0이면 Room이 새 번호를 매긴다. */
internal fun Task.toEntity(number: Long) =
    MockTaskEntity(
        number = number,
        userId = userId,
        title = title,
        description = description,
        status = status.name,
        priority = priority.name,
        dueDate = dueDate?.toString(),
        createdAt = createdAt.toString(),
        updatedAt = updatedAt.toString(),
    )

internal fun MockTaskEntity.toModel() =
    Task(
        id = MockTaskId.of(number),
        userId = userId,
        title = title,
        description = description,
        status = TaskStatus.valueOf(status),
        priority = TaskPriority.valueOf(priority),
        dueDate = dueDate?.let(LocalDate::parse),
        createdAt = Instant.parse(createdAt),
        updatedAt = Instant.parse(updatedAt),
    )

internal fun MockToken.toEntity() = MockTokenEntity(token = value, userId = userId, expiresAt = expiresAt.toString())

internal fun MockTokenEntity.toModel() = MockToken(value = token, userId = userId, expiresAt = Instant.parse(expiresAt))
