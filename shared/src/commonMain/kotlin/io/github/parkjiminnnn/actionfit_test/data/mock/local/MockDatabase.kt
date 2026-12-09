package io.github.parkjiminnnn.actionfit_test.data.mock.local

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor

/**
 * 앱 내장 Mock 서버의 DB. 실서버라면 서버 쪽에 있을 데이터(사용자, 할 일, 발급한 토큰)를 저장한다.
 *
 * 앱(클라이언트)의 DB([io.github.parkjiminnnn.actionfit_test.data.local.AppDatabase])와 나눠 두고, Mock 모드에서만 만든다.
 */
@Database(entities = [MockUserEntity::class, MockTaskEntity::class, MockTokenEntity::class], version = 1)
@ConstructedBy(MockDatabaseConstructor::class)
abstract class MockDatabase : RoomDatabase() {
    abstract fun mockDao(): MockDao

    companion object {
        const val NAME = "mock_server.db"
    }
}

/** Room이 컴파일할 때 플랫폼별 구현을 만들어 채운다. */
@Suppress("KotlinNoActualForExpect")
expect object MockDatabaseConstructor : RoomDatabaseConstructor<MockDatabase> {
    override fun initialize(): MockDatabase
}
