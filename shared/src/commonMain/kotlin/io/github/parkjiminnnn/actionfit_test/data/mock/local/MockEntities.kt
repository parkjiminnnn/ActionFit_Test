package io.github.parkjiminnnn.actionfit_test.data.mock.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/*
 * Mock 서버 DB의 테이블. enum은 이름으로, 날짜·시각은 ISO 문자열로 저장해 Database Inspector에서 바로 읽을 수 있게 한다.
 */

@Entity(tableName = "users", indices = [Index(value = ["email"], unique = true)])
class MockUserEntity(
    @PrimaryKey val id: String,
    val email: String,
    val password: String,
    val name: String,
    val role: String,
)

/**
 * 할 일. id(`t_<번호>`)의 번호를 기본 키로 두고 Room이 매기게 한다.
 * 자동 증가(AUTOINCREMENT)라서 지운 할 일의 번호를 다시 쓰지 않는다.
 */
@Entity(tableName = "tasks", indices = [Index("userId")])
class MockTaskEntity(
    @PrimaryKey(autoGenerate = true) val number: Long = 0,
    val userId: String,
    val title: String,
    val description: String,
    val status: String,
    val priority: String,
    val dueDate: String?,
    val createdAt: String,
    val updatedAt: String,
)

@Entity(tableName = "tokens")
class MockTokenEntity(
    @PrimaryKey val token: String,
    val userId: String,
    val expiresAt: String,
)
